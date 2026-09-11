package com.fincore.loans.scheduler;

import com.fincore.loans.constants.AutoDebitOutcome;
import com.fincore.loans.service.IAutoDebitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Runs automatic EMI deduction once per day.
 *
 * <p>Deliberately thin: it owns the schedule and the batch loop, and nothing else.
 * The collection policy lives in {@link IAutoDebitService}, which is what keeps this
 * testable without a clock.
 *
 * <p>Each installment is processed in its own transaction, so a failure on one does
 * not abort the batch. Because {@code processInstallment} is called through the
 * injected proxy rather than as a self-invocation, its {@code @Transactional}
 * boundary actually applies.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class EmiAutoDebitScheduler {

    private final IAutoDebitService autoDebitService;

    @Scheduled(cron = "${fincore.loans.auto-debit.cron:0 0 2 * * *}",
               zone = "${fincore.loans.auto-debit.zone:Asia/Kolkata}")
    public void runDailyAutoDebit() {

        LocalDate businessDate = LocalDate.now();
        long startedAt = System.currentTimeMillis();

        log.info("Auto-debit job started for business date {}", businessDate);

        List<Long> dueInstallmentIds =
                autoDebitService.findDueInstallmentIds(businessDate);

        if (dueInstallmentIds.isEmpty()) {
            log.info("Auto-debit job finished: no installments due on {}", businessDate);
            return;
        }

        log.info("Auto-debit job found {} due installment(s)", dueInstallmentIds.size());

        Map<AutoDebitOutcome, Integer> tally = new EnumMap<>(AutoDebitOutcome.class);

        for (Long installmentId : dueInstallmentIds) {

            AutoDebitOutcome outcome;

            try {
                outcome = autoDebitService.processInstallment(installmentId);
            } catch (Exception ex) {
                // One installment must not abort the batch. Its own transaction has
                // already rolled back, so no money moved and no state changed.
                outcome = AutoDebitOutcome.FAILED;
                log.error(
                        "Auto-debit errored for installment {}: {}",
                        installmentId, ex.getMessage(), ex
                );
            }

            tally.merge(outcome, 1, Integer::sum);
        }

        log.info(
                "Auto-debit job finished for {} in {} ms: {} processed, outcomes {}",
                businessDate,
                System.currentTimeMillis() - startedAt,
                dueInstallmentIds.size(),
                tally
        );
    }
}
