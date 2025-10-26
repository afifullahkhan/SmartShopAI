package com.example.ChatBotAIVectorStored.service;

import com.example.ChatBotAIVectorStored.entity.Product;
import com.example.ChatBotAIVectorStored.repository.ProductRespository;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class VectorSyncService {

    private final ProductRespository productRespository;
    private final VectorStore vectorStore;

    @Autowired
    public VectorSyncService(ProductRespository productRespository,
                             VectorStore vectorStore) {
        this.productRespository = productRespository;
        this.vectorStore = vectorStore;
    }

    public int syncVectorStore() {
        int pageNumber = 0;  // Start from 0, not 1
        int pageSize = 100;  // Reduced for stability
        Page<Product> batch;
        int totalProcessed = 0;

        do {
            Pageable pageable = PageRequest.of(pageNumber, pageSize);
            batch = productRespository.findUnprocessed(pageable);

            if (!batch.isEmpty()) {
                System.out.println("Processing batch " + (pageNumber + 1) +
                        " (" + batch.getContent().size() + " products)");

                // Convert all products to documents
                List<Document> documents = batch.getContent().stream()
                        .map(product -> {
                            try {
                                Document doc = createDocument(product);
                                product.setEmbeddingProcessed(true);
                                return doc;
                            } catch (Exception e) {
                                System.err.println("Failed for product " +
                                        product.getAsin() + ": " + e.getMessage());
                                return null;
                            }
                        })
                        .filter(doc -> doc != null)
                        .collect(Collectors.toList());

                // Add all documents to vector store at once
                if (!documents.isEmpty()) {
                    vectorStore.add(documents);
                    totalProcessed += documents.size();
                }

                // Save processed flag
                productRespository.saveAll(batch.getContent());
            }

            pageNumber++;
        } while (batch.hasNext());

        System.out.println("✅ Total processed: " + totalProcessed);
        return totalProcessed;
    }

    private Document createDocument(Product product) {
        // Build content
        String content = buildProductContent(product);

        // Create metadata
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("asin", product.getAsin());
        metadata.put("title", product.getTitle());
        metadata.put("price", product.getPrice());
        metadata.put("stars", product.getStars());
        metadata.put("reviews", product.getReviews());
        metadata.put("imgUrl", product.getImgUrl());
        metadata.put("productURL", product.getProductURL());
        String uuid = UUID.nameUUIDFromBytes(
                product.getAsin().getBytes()
        ).toString();
        // Create document (Spring AI will auto-generate embedding)
        return new Document(uuid, content, metadata);
    }

    private String buildProductContent(Product product) {
        StringBuilder content = new StringBuilder();

        content.append("Product: ").append(product.getTitle());

        if (product.getPrice() != null) {
            content.append(" | Price: $").append(product.getPrice());
        }

        if (product.getStars() != null) {
            content.append(" | Rating: ").append(product.getStars()).append(" stars");
        }

        if (product.getReviews() != null) {
            content.append(" | ").append(product.getReviews()).append(" reviews");
        }

        return content.toString();
    }
}