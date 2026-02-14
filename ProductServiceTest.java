package com.ecommerce.product.service;

import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.dto.ProductSearchRequest;
import com.ecommerce.product.exception.ProductNotFoundException;
import com.ecommerce.product.model.Product;
import com.ecommerce.product.model.ProductDocument;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.product.repository.ProductSearchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductSearchRepository productSearchRepository;

    @InjectMocks
    private ProductService productService;

    private Product testProduct;
    private ProductDocument testDocument;

    @BeforeEach
    void setUp() {
        testProduct = Product.builder()
                .id(1L)
                .name("Test Product")
                .sku("TEST-001")
                .description("Test product description")
                .price(new BigDecimal("29.99"))
                .stockQuantity(100)
                .category("Electronics")
                .tags(Set.of("test", "sample"))
                .imageUrls(new HashSet<>())
                .rating(new BigDecimal("4.5"))
                .reviewCount(10)
                .active(true)
                .build();

        testDocument = ProductDocument.fromProduct(testProduct);
    }

    @Test
    void testGetProductById_Success() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        // Act
        ProductResponse result = productService.getProductById(1L);

        // Assert
        assertNotNull(result);
        assertEquals("Test Product", result.getName());
        assertEquals("TEST-001", result.getSku());
        assertEquals(new BigDecimal("29.99"), result.getPrice());
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void testGetProductById_NotFound() {
        // Arrange
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ProductNotFoundException.class, () -> {
            productService.getProductById(999L);
        });
        verify(productRepository, times(1)).findById(999L);
    }

    @Test
    void testCreateProduct_Success() {
        // Arrange
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(productSearchRepository.save(any(ProductDocument.class))).thenReturn(testDocument);

        // Act
        ProductResponse result = productService.createProduct(testProduct);

        // Assert
        assertNotNull(result);
        assertEquals("Test Product", result.getName());
        verify(productRepository, times(1)).save(any(Product.class));
        verify(productSearchRepository, times(1)).save(any(ProductDocument.class));
    }

    @Test
    void testSearchProducts_WithQuery() {
        // Arrange
        ProductSearchRequest request = ProductSearchRequest.builder()
                .query("test")
                .page(0)
                .size(10)
                .build();

        Page<ProductDocument> mockPage = new PageImpl<>(List.of(testDocument));
        when(productSearchRepository.searchProducts(
                anyString(), any(), any(), any(), any(), any(PageRequest.class)))
                .thenReturn(mockPage);

        // Act
        Page<ProductResponse> result = productService.searchProducts(request);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("Test Product", result.getContent().get(0).getName());
    }

    @Test
    void testUpdateStock_Success() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(productSearchRepository.save(any(ProductDocument.class))).thenReturn(testDocument);

        // Act
        productService.updateStock(1L, 50);

        // Assert
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
        verify(productSearchRepository, times(1)).save(any(ProductDocument.class));
    }

    @Test
    void testDecreaseStock_Success() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(productSearchRepository.save(any(ProductDocument.class))).thenReturn(testDocument);

        // Act
        productService.decreaseStock(1L, 10);

        // Assert
        assertEquals(90, testProduct.getStockQuantity());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testDecreaseStock_InsufficientStock() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            productService.decreaseStock(1L, 150); // More than available
        });
    }

    @Test
    void testDeleteProduct_Success() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(productSearchRepository.save(any(ProductDocument.class))).thenReturn(testDocument);

        // Act
        productService.deleteProduct(1L);

        // Assert
        assertFalse(testProduct.getActive());
        verify(productRepository, times(1)).save(testProduct);
        verify(productSearchRepository, times(1)).save(any(ProductDocument.class));
    }
}
