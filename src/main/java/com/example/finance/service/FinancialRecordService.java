package com.example.finance.service;

import com.example.finance.dto.RecordRequest;
import com.example.finance.dto.RecordResponse;
import com.example.finance.entity.RecordType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface FinancialRecordService {
    RecordResponse createRecord(RecordRequest request, String userEmail);

    Page<RecordResponse> getAllRecords(String userEmail, RecordType type, String category, String keyword,
            LocalDate startDate, LocalDate endDate, Pageable pageable);

    RecordResponse getRecordById(Long id, String userEmail);

    RecordResponse updateRecord(Long id, RecordRequest request, String userEmail);

    void deleteRecord(Long id, String userEmail);

    void softDeleteRecord(Long id, String userEmail);
}
