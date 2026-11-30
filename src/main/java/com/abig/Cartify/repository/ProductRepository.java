package com.abig.Cartify.repository;

import com.abig.Cartify.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {
    Page<Product> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase (String name, String description, Pageable pageable);
}
