package com.example.ChatBotAIVectorStored.service;

import com.example.ChatBotAIVectorStored.entity.Product;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class ProductItemProcessor implements ItemProcessor<Product, Product> {

    @Override
    public Product process(Product item) throws Exception {
        return item;
    }
}
