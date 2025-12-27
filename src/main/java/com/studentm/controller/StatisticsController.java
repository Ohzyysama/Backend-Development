package com.studentm.controller;

import com.studentm.service.ApiStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private ApiStatisticsService apiStatisticsService;

    @GetMapping("/api-calls")
    @PreAuthorize("hasAuthority('STATISTICS_READ')")
    public ResponseEntity<Page<Map<String, Object>>> getApiStatistics(
            @RequestParam(required = false) String apiName,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @PageableDefault(size = 20, sort = "invokeTime", direction = Sort.Direction.DESC) Pageable pageable) {

        LocalDateTime start = startTime != null ?
                LocalDateTime.parse(startTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null;
        LocalDateTime end = endTime != null ?
                LocalDateTime.parse(endTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null;

        Page<Map<String, Object>> statistics = apiStatisticsService
                .getApiStatistics(apiName, username, start, end, pageable);

        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/api-counts")
    @PreAuthorize("hasAuthority('STATISTICS_READ')")
    public ResponseEntity<Page<Object[]>> getApiCallCounts(
            @PageableDefault(size = 10) Pageable pageable) {

        Page<Object[]> counts = apiStatisticsService.getApiCallCounts(pageable);
        return ResponseEntity.ok(counts);
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAuthority('STATISTICS_READ')")
    public ResponseEntity<Map<String, Object>> getDashboardStatistics() {
        Map<String, Object> dashboard = apiStatisticsService.getDashboardStatistics();
        return ResponseEntity.ok(dashboard);
    }
}
