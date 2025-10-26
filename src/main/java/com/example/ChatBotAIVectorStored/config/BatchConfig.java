package com.example.ChatBotAIVectorStored.config;

import com.example.ChatBotAIVectorStored.entity.Product;
import com.example.ChatBotAIVectorStored.service.ProductItemProcessor;
import org.springframework.batch.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.LineMapper;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;

import javax.sql.DataSource;

@Configuration
public class BatchConfig {
    @Autowired
    private DataSource dataSoruce;

    public FlatFileItemReader<Product> reader(String filePath) {
        FlatFileItemReader<Product> reader = new FlatFileItemReader<>();
        reader.setResource(new FileSystemResource(filePath));
        reader.setLinesToSkip(1);
        reader.setLineMapper(getLineMapper());
        return reader;
    }

    private LineMapper<Product> getLineMapper() {
        DefaultLineMapper<Product> lineMapper = new DefaultLineMapper<>();
        DelimitedLineTokenizer lineTokenizer = new DelimitedLineTokenizer();
        lineTokenizer.setNames(new String[]{"asin", "title", "imgUrl", "productURL", "stars", "reviews", "price"});
        lineTokenizer.setIncludedFields(new int[]{0, 1, 2, 3, 4, 5, 6});
        BeanWrapperFieldSetMapper fieldSetMapper = new BeanWrapperFieldSetMapper();
        fieldSetMapper.setTargetType(Product.class);
        lineMapper.setLineTokenizer(lineTokenizer);
        lineMapper.setFieldSetMapper(fieldSetMapper);
        return lineMapper;
    }

    @Bean
    public ProductItemProcessor processor() {
        return new ProductItemProcessor();
    }

    @Bean
    public JdbcBatchItemWriter<Product> writer() {
        JdbcBatchItemWriter<Product> writer = new JdbcBatchItemWriter<>();
        writer.setDataSource(this.dataSoruce);
        writer.setSql("INSERT INTO product (asin, title, img_url, product_url, stars, reviews, price) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)");
        writer.setItemPreparedStatementSetter((product, ps) -> {
            ps.setString(1, product.getAsin());
            ps.setString(2, product.getTitle());
            ps.setString(3, product.getImgUrl());
            ps.setString(4, product.getProductURL());
            ps.setDouble(5, product.getStars());
            ps.setDouble(6, product.getReviews());
            ps.setDouble(7, product.getPrice());
        });
        return writer;
    }
}
