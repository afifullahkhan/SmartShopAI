package com.example.ChatBotAIVectorStored.repository;

import com.example.ChatBotAIVectorStored.entity.Product;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Component;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Set;

@Component
public interface ProductRespository extends JpaRepository<Product,String> {

    @Query("SELECT p.asin FROM Product p")
    Set<String> findAsin();

    @Query("SELECT p FROM Product p WHERE p.embeddingProcessed = false")
    Page<Product> findUnprocessed(Pageable pageable);

}
