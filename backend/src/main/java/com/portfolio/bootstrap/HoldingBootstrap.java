package com.portfolio.bootstrap;

import com.portfolio.repository.HoldingRepository;
import com.portfolio.service.HoldingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class HoldingBootstrap implements CommandLineRunner {

    private final HoldingRepository holdingRepository;
    private final HoldingService holdingService;

    @Override
    public void run(String... args) {
        if (holdingRepository.count() == 0) {
            log.info("Holding table is empty, rebuilding from transactions...");
            holdingService.rebuildAll();
            log.info("Holdings rebuilt: {}", holdingRepository.count());
        }
    }
}
