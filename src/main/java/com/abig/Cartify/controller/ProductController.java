package com.abig.Cartify.controller;

import com.abig.Cartify.dto.common.PagedResponse;
import com.abig.Cartify.dto.product.CreateProductRequest;
import com.abig.Cartify.dto.product.ProductResponse;
import com.abig.Cartify.dto.product.UpdateProductRequest;
import com.abig.Cartify.exception.ProductNotFoundException;
import com.abig.Cartify.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public PagedResponse<ProductResponse> getAllProducts(
            @RequestParam(required = false) String search,
            @PageableDefault(page = 0, size = 10, sort = "productId", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        return this.productService.getAllProducts(search,pageable);
    }

    @PostMapping
    public ProductResponse createProduct(@Valid @RequestBody CreateProductRequest request){
        return productService.createProduct(request);
    }

    @GetMapping("/{productId}")
    public ProductResponse getProduct(@PathVariable("productId") int productId) throws ProductNotFoundException {
        return this.productService.getProduct(productId);
    }

    @PatchMapping("{productId}")
    public ProductResponse patchProduct(@PathVariable("productId") int productId, @Valid @RequestBody  UpdateProductRequest product) throws ProductNotFoundException {
        return this.productService.patchProduct(productId, product);
    }

    @DeleteMapping("/{productId}")
    public void deleteProduct(@PathVariable("productId") int productId) throws ProductNotFoundException {
        ProductResponse ps = this.productService.getProduct(productId);
        this.productService.deleteProduct(productId);
    }

}
