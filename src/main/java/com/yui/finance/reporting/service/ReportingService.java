package com.yui.finance.reporting.service;

import com.yui.finance.reporting.dto.AccountMovementResponse;
import com.yui.finance.reporting.dto.TransactionReportResponse;
import com.yui.finance.reporting.repository.ReportingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import com.yui.finance.reporting.dto.TransactionPeriodReportResponse;
import java.math.BigDecimal;
import java.util.Map;
import java.util.ArrayList;

@Service
public class ReportingService {

    private final ReportingRepository reportingRepository;

    public ReportingService(ReportingRepository reportingRepository) {
        this.reportingRepository = reportingRepository;
    }

    @Transactional(readOnly = true)
    public TransactionReportResponse getTransactionSummary(
            LocalDateTime fromDate,
            LocalDateTime toDate) {

        if (fromDate == null || toDate == null) {
            throw new IllegalArgumentException(
                    "Start date and end date are required"
            );
        }

        validateDateRange(fromDate, toDate);

        return new TransactionReportResponse(
                reportingRepository.getTotalDeposits(fromDate, toDate),
                reportingRepository.getTotalWithdrawals(fromDate, toDate),
                reportingRepository.getTotalTransfers(fromDate, toDate),
                reportingRepository.getTotalInflow(fromDate, toDate),
                reportingRepository.getTotalOutflow(fromDate, toDate),
                reportingRepository.countTransactionsByStatus(
                        "SUCCESS", fromDate, toDate),
                reportingRepository.countTransactionsByStatus(
                        "FAILED", fromDate, toDate)
        );
    }

    @Transactional(readOnly = true)
    public List<AccountMovementResponse> getAccountMovements(
            Long accountId,
            LocalDateTime fromDate,
            LocalDateTime toDate) {

        if (fromDate == null || toDate == null) {
            throw new IllegalArgumentException(
                    "Start date and end date are required"
            );
        }

        validateDateRange(fromDate, toDate);

        return reportingRepository.getAccountMovements(
                accountId, fromDate, toDate
        );
    }

    private void validateDateRange(
            LocalDateTime fromDate,
            LocalDateTime toDate) {

        if (fromDate != null && toDate != null
                && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date"
            );
        }
    }

    @Transactional(readOnly = true)
    public List<TransactionPeriodReportResponse> getPeriodReport(
            String period,
            LocalDateTime fromDate,
            LocalDateTime toDate) {

        if (fromDate == null || toDate == null) {
            throw new IllegalArgumentException(
                    "Start date and end date are required"
            );
        }

        validateDateRange(fromDate, toDate);

        if (!List.of("DAILY", "WEEKLY", "MONTHLY").contains(period)) {
            throw new IllegalArgumentException(
                    "Period must be DAILY, WEEKLY or MONTHLY"
            );
        }

        List<Map<String, Object>> rows =
                reportingRepository.getPeriodReport(period, fromDate, toDate);

        List<TransactionPeriodReportResponse> result = new ArrayList<>();

        for (Map<String, Object> row : rows) {
            result.add(new TransactionPeriodReportResponse(
                    (String) row.get("period"),
                    (BigDecimal) row.get("deposits"),
                    (BigDecimal) row.get("withdrawals"),
                    (BigDecimal) row.get("transfers"),
                    ((Number) row.get("transaction_count")).longValue()
            ));
        }

        return result;
    }

}
