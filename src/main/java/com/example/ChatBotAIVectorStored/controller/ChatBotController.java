package com.example.ChatBotAIVectorStored.controller;

import com.example.ChatBotAIVectorStored.entity.Product;
import com.example.ChatBotAIVectorStored.helper.ProductHelper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/apv1")
public class ChatBotController {
    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final ProductHelper productHelper;

    public ChatBotController(ChatClient.Builder chatClientBuilder, VectorStore vectorStore, ProductHelper productHelper) {
        this.chatClient = chatClientBuilder.build();
        this.vectorStore = vectorStore;
        this.productHelper = productHelper;
    }
    
    @GetMapping("/chat")
    public ResponseEntity<String> getChatResponse(@RequestBody String query) {
        SearchRequest request = SearchRequest.builder()
                .query(query)                     // your search string
                .topK(3)                         // number of results
                .similarityThreshold(0.2)         // semantic similarity threshold
                .build();

        List<Document> documents = vectorStore.similaritySearch(request);

        if(documents.isEmpty()) {
            return ResponseEntity.ok("No products match your filters.");
        }

        List<Product> productList = productHelper.extractProductInfo(documents);

        String context = productList.stream()
                .map(p -> {
                    return String.format("%s - $%.2f (%.1f⭐)",
                            p.getTitle(), p.getPrice(), p.getStars());
                })
                .collect(Collectors.joining("\n"));


        String aiResponse = chatClient.prompt()
                .system("You are a helpful shopping assistant.")
                .user("User asked: " + query + "\nProducts:\n" + context +
                        "\nRecommend top 3 options briefly.")
                .call()
                .content();
        return new ResponseEntity<>(aiResponse, HttpStatus.ACCEPTED);
    }
}

