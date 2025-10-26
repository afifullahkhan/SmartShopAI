package com.example.ChatBotAIVectorStored.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@Entity
@Table(name = "product")
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @Column(nullable = false, unique = true)
    private String asin;

    @Column(name = "title", columnDefinition = "TEXT")
    private String title;

    @Column(name = "img_url", columnDefinition = "TEXT")
    private String imgUrl;

    @Column(name = "product_url", columnDefinition = "TEXT")
    private String productURL;

    private Double  stars;
    private Double reviews;
    private Double  price;
    private Boolean embeddingProcessed;
}