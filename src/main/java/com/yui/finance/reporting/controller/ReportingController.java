package com.yui.finance.reporting.controller;

import com.yui.finance.reporting.dto.AccountMovementResponse;
import com.yui.finance.reporting.dto.TransactionReportResponse;
import com.yui.finance.reporting.service.ReportingService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import com.yui.finance.reporting.dto.TransactionPeriodReportResponse;

@RestController
@RequestMapping("/api/reports")
public class ReportingController {

    private final ReportingService reportingService;

    public ReportingController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @GetMapping("/summary")
    public TransactionReportResponse getTransactionSummary(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fromDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime toDate) {

        return reportingService.getTransactionSummary(fromDate, toDate);
    }

    @GetMapping("/accounts/{accountId}/movements")
    public List<AccountMovementResponse> getAccountMovements(
            @PathVariable Long accountId,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fromDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime toDate) {

        return reportingService.getAccountMovements(
                accountId, fromDate, toDate
        );
    }

    @GetMapping("/period")
    public List<TransactionPeriodReportResponse> getPeriodReport(
            @RequestParam String period,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fromDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime toDate) {

        return reportingService.getPeriodReport(
                period, fromDate, toDate
        );
    }

}
