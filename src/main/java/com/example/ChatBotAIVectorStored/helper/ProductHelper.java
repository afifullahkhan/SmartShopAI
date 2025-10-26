package com.example.ChatBotAIVectorStored.helper;

import com.example.ChatBotAIVectorStored.entity.Product;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class ProductHelper {
    public List<Product> extractProductInfo(List<Document> documents) {
        List<Product> productList = new ArrayList<>();

        for (Document document : documents) {
            Map<String, Object> meta = document.getMetadata();

            Product product = new Product();
            product.setAsin((String) meta.get("asin"));
            product.setTitle((String) meta.get("title"));
            product.setPrice((Double) meta.get("price"));
            product.setStars((Double) meta.get("stars"));
            product.setReviews((Double) meta.get("reviews"));
            product.setImgUrl((String) meta.get("imgUrl"));
            product.setProductURL((String) meta.get("productURL"));

            productList.add(product);
        }

        return productList;
    }

}
