package com.example.finance.config;

import com.example.finance.entity.FinancialRecord;
import com.example.finance.entity.RecordType;
import com.example.finance.entity.Role;
import com.example.finance.entity.User;
import com.example.finance.entity.UserStatus;
import com.example.finance.repository.FinancialRecordRepository;
import com.example.finance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final FinancialRecordRepository recordRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Automated Data Seeder: Runs on application startup.
     * Checks if the DB is empty and inserts 250 dummy financial records for
     * testing.
     * This ensures the dashboard exhibits data immediately for reviewers.
     */
    @Override
    public void run(String... args) throws Exception {
        if (recordRepository.count() == 0) {
            System.out.println("Seeding initial database entries...");

            // Create or fetch an admin user
            User admin = userRepository.findByEmail("admin@example.com").orElse(null);

            if (admin == null) {
                admin = User.builder()
                        .name("System Admin")
                        .email("admin@example.com")
                        .password(passwordEncoder.encode("admin123"))
                        .role(Role.ADMIN)
                        .status(UserStatus.ACTIVE)
                        .build();
                admin = userRepository.save(admin);
            }

            final User savedAdmin = admin;

            // Seed 250 dummy financial records for the admin
            List<FinancialRecord> dummyRecords = new ArrayList<>();
            Random random = new Random();

            String[] incomeCategories = { "Salary", "Bonus", "Freelance", "Investments", "Rent Income" };
            String[] expenseCategories = { "Groceries", "Rent", "Utilities", "Travel", "Entertainment", "Dining",
                    "Healthcare" };

            // Generate records across the past 12 months
            LocalDate today = LocalDate.now();

            for (int i = 0; i < 250; i++) {
                boolean isIncome = random.nextInt(100) < 30; // 30% income, 70% expenses
                RecordType type = isIncome ? RecordType.INCOME : RecordType.EXPENSE;

                String category = isIncome
                        ? incomeCategories[random.nextInt(incomeCategories.length)]
                        : expenseCategories[random.nextInt(expenseCategories.length)];

                // Random amount between 10 and 5000
                double amount = 10 + (4990 * random.nextDouble());
                amount = Math.round(amount * 100.0) / 100.0;

                // Random date in the last 365 days
                LocalDate randomDate = today.minusDays(random.nextInt(365));

                FinancialRecord record = FinancialRecord.builder()
                        .amount(amount)
                        .type(type)
                        .category(category)
                        .date(randomDate)
                        .notes("Dummy auto-generated record #" + i)
                        .user(savedAdmin)
                        .deleted(false)
                        .build();

                dummyRecords.add(record);
            }

            recordRepository.saveAll(dummyRecords);
            System.out.println("Successfully inserted 250 dummy records!");
        }
    }
}
