package com.smartgrocery.config;

import com.smartgrocery.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataMigrationRunner implements ApplicationRunner {

    private final ProductRepository productRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        // Fix existing products that have NULL category (migration when category column was first added)
        int fixed = productRepository.fixNullCategories();
        if (fixed > 0) {
            log.info("DataMigration: Fixed {} product(s) with NULL category → set to OTHER.", fixed);
            log.info("Go to Admin → Manage Products to assign the correct category (Fruits, Dairy, etc.) to each product.");
        }
    }
}
