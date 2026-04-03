package com.example.finance.dto;

import com.example.finance.entity.RecordType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * Data Transfer Object for creating or updating a financial record.
 * Includes Bean Validation constraints for data integrity.
 */
@Data
public class RecordRequest {

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be strictly positive")
    private Double amount;

    // INCOME or EXPENSE
    @NotNull(message = "Record type is required (INCOME or EXPENSE)")
    private RecordType type;

    // Example categories: Salary, Groceries, Rent, Freelance
    @NotBlank(message = "Category is required")
    private String category;

    // Format: YYYY-MM-DD
    @NotNull(message = "Date is required")
    private LocalDate date;

    // Optional field for additional transaction context
    private String notes;
}
