package com.rs2.service.transactionledger;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

@SpringBootApplication(scanBasePackages = "com.rs2.service")
public class TransactionLedgerServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TransactionLedgerServiceApplication.class, args);
    }
}
