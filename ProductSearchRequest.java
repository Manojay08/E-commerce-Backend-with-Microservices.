package com.ecommerce.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductSearchRequest {
    private String query;
    private String category;
    private Set<String> tags;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    
    @Builder.Default
    private int page = 0;
    
    @Builder.Default
    private int size = 20;
    
    private String sortBy; // price, rating, createdDate
    
    @Builder.Default
    private String sortOrder = "desc"; // asc or desc
}
