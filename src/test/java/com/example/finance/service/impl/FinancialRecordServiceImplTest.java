package com.example.finance.service.impl;

import com.example.finance.dto.RecordRequest;
import com.example.finance.dto.RecordResponse;
import com.example.finance.entity.FinancialRecord;
import com.example.finance.entity.RecordType;
import com.example.finance.entity.Role;
import com.example.finance.entity.User;
import com.example.finance.exception.BadRequestException;
import com.example.finance.exception.ResourceNotFoundException;
import com.example.finance.repository.FinancialRecordRepository;
import com.example.finance.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FinancialRecordServiceImplTest {

    @Mock
    private FinancialRecordRepository recordRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FinancialRecordServiceImpl recordService;

    private User sampleUser;
    private FinancialRecord sampleRecord;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder()
                .id(1L)
                .email("user@example.com")
                .role(Role.VIEWER)
                .build();

        sampleRecord = FinancialRecord.builder()
                .id(100L)
                .amount(500.0)
                .type(RecordType.INCOME)
                .category("Salary")
                .date(LocalDate.now())
                .user(sampleUser)
                .deleted(false)
                .build();
    }

    @Test
    void createRecord_ShouldSaveAndReturnRecord() {
        RecordRequest request = new RecordRequest();
        request.setAmount(100.0);
        request.setType(RecordType.EXPENSE);
        request.setCategory("Food");
        request.setDate(LocalDate.now());

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(sampleUser));

        FinancialRecord savedRecord = FinancialRecord.builder()
                .id(101L)
                .amount(100.0)
                .type(RecordType.EXPENSE)
                .category("Food")
                .user(sampleUser)
                .build();

        when(recordRepository.save(any(FinancialRecord.class))).thenReturn(savedRecord);

        RecordResponse result = recordService.createRecord(request, "user@example.com");

        assertNotNull(result);
        assertEquals(100.0, result.getAmount());
        assertEquals(RecordType.EXPENSE, result.getType());
    }

    @Test
    void getRecordById_ValidIdAndOwnerAccess_ShouldReturnRecord() {
        when(recordRepository.findById(100L)).thenReturn(Optional.of(sampleRecord));

        RecordResponse result = recordService.getRecordById(100L, "user@example.com");

        assertNotNull(result);
        assertEquals(100L, result.getId());
    }

    @Test
    void softDeleteRecord_AsOwner_ShouldSetDeletedFlag() {
        when(recordRepository.findById(100L)).thenReturn(Optional.of(sampleRecord));
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(sampleUser));

        recordService.softDeleteRecord(100L, "user@example.com");

        assertTrue(sampleRecord.isDeleted());
        verify(recordRepository, times(1)).save(sampleRecord);
    }

    @Test
    void updateRecord_AsOtherViewerUser_ShouldThrowBadRequestException() {
        User otherUser = User.builder().id(2L).email("other@example.com").role(Role.VIEWER).build();

        when(recordRepository.findById(100L)).thenReturn(Optional.of(sampleRecord));
        when(userRepository.findByEmail("other@example.com")).thenReturn(Optional.of(otherUser));

        RecordRequest request = new RecordRequest();
        request.setAmount(200.0);

        assertThrows(BadRequestException.class, () -> recordService.updateRecord(100L, request, "other@example.com"));
        verify(recordRepository, never()).save(any(FinancialRecord.class));
    }
}
