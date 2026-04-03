package com.example.finance.service.impl;

import com.example.finance.dto.RecordRequest;
import com.example.finance.dto.RecordResponse;
import com.example.finance.entity.FinancialRecord;
import com.example.finance.entity.RecordType;
import com.example.finance.entity.Role;
import com.example.finance.entity.User;
import com.example.finance.exception.ResourceNotFoundException;
import com.example.finance.exception.BadRequestException;
import com.example.finance.repository.FinancialRecordRepository;
import com.example.finance.repository.UserRepository;
import com.example.finance.service.FinancialRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class FinancialRecordServiceImpl implements FinancialRecordService {

    private final FinancialRecordRepository recordRepository;
    private final UserRepository userRepository;

    @Override
    public RecordResponse createRecord(RecordRequest request, String userEmail) {
        User user = getUserByEmail(userEmail);

        FinancialRecord record = FinancialRecord.builder()
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory())
                .date(request.getDate())
                .notes(request.getNotes())
                .user(user)
                .deleted(false)
                .build();

        return mapToResponse(recordRepository.save(record));
    }

    /**
     * Retrieves records based on user role.
     * Logic: Admin sees all records, others see only their OWN records (Data
     * Ownership).
     */
    @Override
    public Page<RecordResponse> getAllRecords(String userEmail, RecordType type, String category, String keyword,
            LocalDate startDate, LocalDate endDate, Pageable pageable) {
        User user = getUserByEmail(userEmail);

        // Data Ownership Constraint: Filter by userId unless the user is an ADMIN
        Long userIdFilter = (user.getRole() == Role.ADMIN) ? null : user.getId();

        Page<FinancialRecord> records = recordRepository.findWithFilters(
                userIdFilter, type, category, keyword, startDate, endDate, pageable);

        return records.map(this::mapToResponse);
    }

    @Override
    public RecordResponse getRecordById(Long id, String userEmail) {
        FinancialRecord record = getRecordAndVerifyAccess(id, userEmail);
        return mapToResponse(record);
    }

    @Override
    public RecordResponse updateRecord(Long id, RecordRequest request, String userEmail) {
        FinancialRecord record = getRecordAndVerifyAccess(id, userEmail);

        User user = getUserByEmail(userEmail);
        if (user.getRole() != Role.ADMIN && !record.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You don't have permission to update this record");
        }

        record.setAmount(request.getAmount());
        record.setType(request.getType());
        record.setCategory(request.getCategory());
        record.setDate(request.getDate());
        record.setNotes(request.getNotes());

        return mapToResponse(recordRepository.save(record));
    }

    @Override
    public void deleteRecord(Long id, String userEmail) {
        // True hard delete for DELETE endpoint
        FinancialRecord record = getRecordAndVerifyAccess(id, userEmail);

        User user = getUserByEmail(userEmail);
        if (user.getRole() != Role.ADMIN && !record.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You don't have permission to delete this record");
        }

        recordRepository.delete(record);
    }

    /**
     * Soft delete: Only marks the record as deleted without removing from DB.
     * Ensures historical data is preserved as per banking standards.
     */
    @Override
    public void softDeleteRecord(Long id, String userEmail) {
        FinancialRecord record = getRecordAndVerifyAccess(id, userEmail);

        User user = getUserByEmail(userEmail);
        // Authorization: Only Owner or Admin can delete
        if (user.getRole() != Role.ADMIN && !record.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You don't have permission to soft-delete this record");
        }

        record.setDeleted(true);
        recordRepository.save(record);
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private FinancialRecord getRecordAndVerifyAccess(Long id, String userEmail) {
        return recordRepository.findById(id)
                .filter(r -> !r.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Record not found with id: " + id));
    }

    private RecordResponse mapToResponse(FinancialRecord record) {
        return RecordResponse.builder()
                .id(record.getId())
                .amount(record.getAmount())
                .type(record.getType())
                .category(record.getCategory())
                .date(record.getDate())
                .notes(record.getNotes())
                .userId(record.getUser().getId())
                .build();
    }
}
