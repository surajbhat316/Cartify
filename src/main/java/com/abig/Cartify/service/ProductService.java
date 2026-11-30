package com.abig.Cartify.service;

import com.abig.Cartify.dto.common.PagedResponse;
import com.abig.Cartify.dto.product.CreateProductRequest;
import com.abig.Cartify.dto.product.ProductResponse;
import com.abig.Cartify.dto.product.UpdateProductRequest;
import com.abig.Cartify.exception.ProductNotFoundException;
import com.abig.Cartify.model.Product;
import com.abig.Cartify.repository.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    public final ProductRepository productRepository;

    @Autowired
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public PagedResponse<ProductResponse> getAllProducts(String search, Pageable pageable) {
        Page<ProductResponse> response = null;

        if(search != null && !search.isBlank()){
            String trimmed = search.trim();
            Page<Product> pagedProduct = this.productRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(search, search, pageable);
            response = pagedProduct.map(ProductResponse::from);
        }
        else{
            response = this.productRepository.findAll(pageable)
                    .map(ProductResponse::from);
        }
        return PagedResponse.from(response);
    }

    public ProductResponse createProduct(@Valid CreateProductRequest request) {
        Product savedProduct = this.productRepository.save(request.toEntity());
        return ProductResponse.from(savedProduct);
    }

    public ProductResponse getProduct(int productId) throws ProductNotFoundException {
        Product product = this.productRepository.findById(productId).orElseThrow(() -> {
            return new ProductNotFoundException("Product with id " + productId + " not found");
        });
        return ProductResponse.from(product);
    }

    public ProductResponse patchProduct(int productId, @Valid UpdateProductRequest product) throws ProductNotFoundException {
        Product p = this.productRepository.findById(productId).orElseThrow(() -> new ProductNotFoundException("Product with " + productId + " not found"));
        if(product.name() != null){
            p.setName(product.name());
        }

        if(product.description() != null){
            p.setDescription(product.description());
        }

        if(product.price() != null){
            p.setPrice(product.price());
        }

        if(product.quantity() != null){
            p.setQuantity(product.quantity());
        }

        this.productRepository.save(p);
        return ProductResponse.from(p);
    }

    public void deleteProduct(int productId) {
        this.productRepository.deleteById(productId);
    }


}
