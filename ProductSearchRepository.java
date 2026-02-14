package com.ecommerce.product.repository;

import com.ecommerce.product.model.ProductDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Set;

@Repository
public interface ProductSearchRepository extends ElasticsearchRepository<ProductDocument, String> {

    @Query("""
        {
          "bool": {
            "must": [
              {
                "multi_match": {
                  "query": "?0",
                  "fields": ["name^2", "description", "tags"],
                  "type": "best_fields",
                  "fuzziness": "AUTO"
                }
              }
            ],
            "filter": [
              { "term": { "active": true } }
            ]
          }
        }
        """)
    Page<ProductDocument> findByNameOrDescriptionOrTags(String query, Pageable pageable);

    default Page<ProductDocument> searchProducts(
            String query,
            String category,
            Set<String> tags,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable) {
        
        // This is a simplified version - in real implementation, 
        // you'd build a complex bool query with all filters
        if (query != null && !query.isEmpty()) {
            return findByNameOrDescriptionOrTags(query, pageable);
        }
        
        return findAll(pageable);
    }
}
