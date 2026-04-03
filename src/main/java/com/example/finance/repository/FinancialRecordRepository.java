package com.example.finance.repository;

import com.example.finance.entity.FinancialRecord;
import com.example.finance.entity.RecordType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {

        /**
         * Master query for filtering financial records.
         * Handles optional filters like userId (for data ownership), type, category,
         * keyword, and date range.
         * Implementation uses JPQL with COALESCE/NULL checks for maximum flexibility.
         */
        @Query("SELECT r FROM FinancialRecord r WHERE r.deleted = false " +
                        "AND (:userId IS NULL OR r.user.id = :userId) " +
                        "AND (:type IS NULL OR r.type = :type) " +
                        "AND (:category IS NULL OR LOWER(r.category) LIKE LOWER(CONCAT('%', :category, '%'))) " +
                        "AND (:keyword IS NULL OR LOWER(r.notes) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(r.category) LIKE LOWER(CONCAT('%', :keyword, '%'))) "
                        +
                        "AND (cast(:startDate as date) IS NULL OR r.date >= :startDate) " +
                        "AND (cast(:endDate as date) IS NULL OR r.date <= :endDate)")
        Page<FinancialRecord> findWithFilters(
                        @Param("userId") Long userId,
                        @Param("type") RecordType type,
                        @Param("category") String category,
                        @Param("keyword") String keyword,
                        @Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate,
                        Pageable pageable);

        @Query("SELECT SUM(f.amount) FROM FinancialRecord f WHERE f.deleted = false AND f.type = :type AND (:userId IS NULL OR f.user.id = :userId)")
        Double getTotalByType(@Param("type") RecordType type, @Param("userId") Long userId);

        @Query("SELECT f.category, SUM(f.amount) FROM FinancialRecord f WHERE f.deleted = false AND f.type = :type AND (:userId IS NULL OR f.user.id = :userId) GROUP BY f.category")
        List<Object[]> getCategoryWiseTotal(@Param("type") RecordType type, @Param("userId") Long userId);

        @Query("SELECT MONTH(f.date) as month, SUM(f.amount) as total FROM FinancialRecord f WHERE f.deleted = false AND YEAR(f.date) = :year AND f.type = :type AND (:userId IS NULL OR f.user.id = :userId) GROUP BY MONTH(f.date)")
        List<Object[]> getMonthlySummary(@Param("year") int year, @Param("type") RecordType type,
                        @Param("userId") Long userId);

        @Query("SELECT f FROM FinancialRecord f WHERE f.deleted = false AND (:userId IS NULL OR f.user.id = :userId) ORDER BY f.date DESC LIMIT 5")
        List<FinancialRecord> findTop5ByDeletedFalseAndUserIdOrderByDateDesc(@Param("userId") Long userId);
}
