package com.watad.service;

import com.watad.dto.ProductRequest;
import com.watad.dto.ProductResponse;
import com.watad.model.Product;
import com.watad.repository.ProductRepository;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Data
@Slf4j
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    public void createProduct(ProductRequest productRequest){

        Product product =  Product
                .builder()
                .name(productRequest.getName())
                .description(productRequest.getDescription())
                .price(productRequest.getPrice())
                .build();
        productRepository.save(product);
        log.info("Product {} is Saved",product.getId());
    }

    public List<ProductResponse> getAllProducts() {
           List<Product> products =  productRepository.findAll();
           return  products.stream().map(this::mapToProductResponse).collect(Collectors.toList());
    }

    private ProductResponse mapToProductResponse(Product product) {
       return ProductResponse
                .builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .build();

    }
}
