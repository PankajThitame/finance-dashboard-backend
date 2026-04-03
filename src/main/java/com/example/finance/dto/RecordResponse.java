package com.example.finance.dto;

import com.example.finance.entity.RecordType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

/**
 * Data Transfer Object for returning a financial record.
 */
@Data
@Builder
public class RecordResponse {
    private Long id;
    private Double amount;
    private RecordType type;
    private String category;
    private LocalDate date;
    private String notes;
    private Long userId;
}
