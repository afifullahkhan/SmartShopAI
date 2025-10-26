package com.example.ChatBotAIVectorStored.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class BatchResult {
    private boolean success;
    private String message;
    private int recordsProcessed;
}
