package com.example.ChatBotAIVectorStored.controller;

import com.example.ChatBotAIVectorStored.dto.BatchResult;
import com.example.ChatBotAIVectorStored.service.BatchProcessService;
import com.example.ChatBotAIVectorStored.service.VectorSyncService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/import")
public class ImportController {
    @Autowired
    private BatchProcessService batchProcessService;

    @Autowired
    private VectorSyncService vectorSyncService;

    @PostMapping
    public ResponseEntity<BatchResult> importData() {
        BatchResult response = batchProcessService.processBatch("src/main/resources/data/dummy_data.csv" , 100000);
        return new ResponseEntity<BatchResult>(response, HttpStatus.OK);
    }

    @PostMapping("/sync")
    public ResponseEntity<Map<String,Object>> syncVectorStored() {
        int count = vectorSyncService.syncVectorStore();
        return ResponseEntity.ok(Map.of(
                "success", true,
                "synced", count,
                "message", "Successfully synced " + count + " products"
        ));
    }

}
