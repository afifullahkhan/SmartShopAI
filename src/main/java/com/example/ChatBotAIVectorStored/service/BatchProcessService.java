package com.example.ChatBotAIVectorStored.service;

import com.example.ChatBotAIVectorStored.config.BatchConfig;
import com.example.ChatBotAIVectorStored.dto.BatchResult;
import com.example.ChatBotAIVectorStored.entity.Product;
import com.example.ChatBotAIVectorStored.repository.ProductRespository;
import jakarta.annotation.PostConstruct;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class BatchProcessService {
    @Autowired
    private BatchConfig batchConfig;
    @Autowired
    private ProductItemProcessor processor;
    @Autowired
    private JdbcBatchItemWriter<Product> writer;
    @Autowired
    private ProductRespository productRespository;
    private Set<String> mapOFProductID = new HashSet<>();

//    @PostConstruct
//    public void loadExistingProductIds() {
//        mapOFProductID = new HashSet<>(productRespository.findAsin());
//    }

    public BatchResult processBatch(String filePath, int batchSize) {
        int totalProcessed = 0;
        FlatFileItemReader reader = null;
        try {
            reader = batchConfig.reader(filePath);
            reader.open(new ExecutionContext());
            List<Product> chunkProducts = new ArrayList<>();
            Product product;
            while ((product = (Product) reader.read()) != null) {
                Product processedProduct = processor.process(product);
                if(!mapOFProductID.contains(processedProduct.getAsin())){
                    chunkProducts.add(processedProduct);
                }
                if (chunkProducts.size() >= batchSize) {
                    Chunk<Product> chunk = new Chunk<>(chunkProducts);
                    writer.write(chunk);
                    totalProcessed += chunkProducts.size();
                    chunkProducts.clear();
                }
            }
            if (!chunkProducts.isEmpty()) {
                Chunk<Product> chunk = new Chunk<>(chunkProducts);
                writer.write(chunk);
                totalProcessed += chunkProducts.size();
            }
            return new BatchResult(
                    true,
                    "Successfully processed " + totalProcessed + " products.",
                    totalProcessed
            );
        } catch (Exception ex) {
            ex.printStackTrace();
            return new BatchResult(
                    false,
                    "Error: " + ex.getMessage(),
                    totalProcessed
            );
        } finally {
            if (reader != null) {
                reader.close();
            }
        }
    }
}
