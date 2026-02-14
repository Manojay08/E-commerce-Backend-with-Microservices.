package com.ecommerce.product.service;

import com.ecommerce.product.dto.ProductSearchRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.exception.ProductNotFoundException;
import com.ecommerce.product.model.Product;
import com.ecommerce.product.model.ProductDocument;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.product.repository.ProductSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductSearchRepository productSearchRepository;

    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(ProductSearchRequest request) {
        log.info("Searching products with request: {}", request);
        
        Pageable pageable = PageRequest.of(
            request.getPage(), 
            request.getSize(),
            getSortFromRequest(request)
        );

        // Use Elasticsearch for faceted search
        if (hasSearchCriteria(request)) {
            return searchWithElasticsearch(request, pageable);
        }

        // Fall back to database query
        Page<Product> products = productRepository.findByActiveTrue(pageable);
        return products.map(this::toProductResponse);
    }

    private Page<ProductResponse> searchWithElasticsearch(ProductSearchRequest request, Pageable pageable) {
        // Build Elasticsearch query with filters
        Page<ProductDocument> documents = productSearchRepository.searchProducts(
            request.getQuery(),
            request.getCategory(),
            request.getTags(),
            request.getMinPrice(),
            request.getMaxPrice(),
            pageable
        );

        return documents.map(this::toProductResponseFromDocument);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));
        return toProductResponse(product);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductBySku(String sku) {
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with SKU: " + sku));
        return toProductResponse(product);
    }

    @Transactional
    public ProductResponse createProduct(Product product) {
        log.info("Creating new product: {}", product.getName());
        
        Product savedProduct = productRepository.save(product);
        
        // Index in Elasticsearch
        ProductDocument document = ProductDocument.fromProduct(savedProduct);
        productSearchRepository.save(document);
        
        return toProductResponse(savedProduct);
    }

    @Transactional
    public ProductResponse updateProduct(Long id, Product productUpdate) {
        log.info("Updating product with id: {}", id);
        
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));

        // Update fields
        existingProduct.setName(productUpdate.getName());
        existingProduct.setDescription(productUpdate.getDescription());
        existingProduct.setPrice(productUpdate.getPrice());
        existingProduct.setStockQuantity(productUpdate.getStockQuantity());
        existingProduct.setCategory(productUpdate.getCategory());
        existingProduct.setTags(productUpdate.getTags());
        existingProduct.setImageUrls(productUpdate.getImageUrls());

        Product savedProduct = productRepository.save(existingProduct);

        // Update Elasticsearch index
        ProductDocument document = ProductDocument.fromProduct(savedProduct);
        productSearchRepository.save(document);

        return toProductResponse(savedProduct);
    }

    @Transactional
    public void deleteProduct(Long id) {
        log.info("Deleting product with id: {}", id);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));

        product.setActive(false);
        productRepository.save(product);

        // Update Elasticsearch
        ProductDocument document = ProductDocument.fromProduct(product);
        productSearchRepository.save(document);
    }

    @Transactional
    public void updateStock(Long id, int quantity) {
        log.info("Updating stock for product {}: quantity {}", id, quantity);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));

        product.setStockQuantity(quantity);
        productRepository.save(product);

        // Update Elasticsearch
        ProductDocument document = ProductDocument.fromProduct(product);
        productSearchRepository.save(document);
    }

    @Transactional
    public void decreaseStock(Long id, int quantity) {
        log.info("Decreasing stock for product {}: quantity {}", id, quantity);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));

        product.decreaseStock(quantity);
        productRepository.save(product);

        // Update Elasticsearch
        ProductDocument document = ProductDocument.fromProduct(product);
        productSearchRepository.save(document);
    }

    private boolean hasSearchCriteria(ProductSearchRequest request) {
        return request.getQuery() != null 
            || request.getCategory() != null 
            || request.getTags() != null 
            || request.getMinPrice() != null 
            || request.getMaxPrice() != null;
    }

    private Sort getSortFromRequest(ProductSearchRequest request) {
        if (request.getSortBy() == null) {
            return Sort.by(Sort.Direction.DESC, "createdDate");
        }

        Sort.Direction direction = "asc".equalsIgnoreCase(request.getSortOrder()) 
            ? Sort.Direction.ASC 
            : Sort.Direction.DESC;

        return Sort.by(direction, request.getSortBy());
    }

    private ProductResponse toProductResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .sku(product.getSku())
                .description(product.getDescription())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .category(product.getCategory())
                .tags(product.getTags())
                .imageUrls(product.getImageUrls())
                .rating(product.getRating())
                .reviewCount(product.getReviewCount())
                .inStock(product.isInStock())
                .build();
    }

    private ProductResponse toProductResponseFromDocument(ProductDocument document) {
        return ProductResponse.builder()
                .id(Long.parseLong(document.getId()))
                .name(document.getName())
                .sku(document.getSku())
                .description(document.getDescription())
                .price(document.getPrice())
                .stockQuantity(document.getStockQuantity())
                .category(document.getCategory())
                .tags(document.getTags())
                .rating(document.getRating())
                .reviewCount(document.getReviewCount())
                .inStock(document.getStockQuantity() > 0)
                .build();
    }
}
