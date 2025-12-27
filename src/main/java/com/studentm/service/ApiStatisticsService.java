package com.studentm.service;

import com.studentm.repository.ApiStatisticsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ApiStatisticsService {

    @Autowired
    private ApiStatisticsRepository apiStatisticsRepository;

    @Autowired
    private StudentService studentService;

    public Page<Map<String, Object>> getApiStatistics(String apiName, String username,
                                                      LocalDateTime startTime, LocalDateTime endTime,
                                                      Pageable pageable) {
        if (apiName != null) {
            return apiStatisticsRepository.findByApiName(apiName, pageable)
                    .map(this::convertToMap);
        } else if (username != null) {
            return apiStatisticsRepository.findByUsername(username, pageable)
                    .map(this::convertToMap);
        } else if (startTime != null && endTime != null) {
            return apiStatisticsRepository.findByTimeRange(startTime, endTime, pageable)
                    .map(this::convertToMap);
        } else {
            return apiStatisticsRepository.findAll(pageable)
                    .map(this::convertToMap);
        }
    }

    public Page<Object[]> getApiCallCounts(Pageable pageable) {
        return apiStatisticsRepository.findApiCounts(pageable);
    }

    public Map<String, Object> getDashboardStatistics() {
        Map<String, Object> dashboard = new HashMap<>();

        // 获取总API调用次数
        long totalApiCalls = apiStatisticsRepository.count();
        dashboard.put("totalApiCalls", totalApiCalls);

        // 获取今日API调用次数
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfDay = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        long todayApiCalls = apiStatisticsRepository
                .findByTimeRange(startOfDay, endOfDay, Pageable.unpaged())
                .getTotalElements();
        dashboard.put("todayApiCalls", todayApiCalls);

        // 获取成功率
        long successfulCalls = apiStatisticsRepository.findAll()
                .stream()
                .filter(stat -> Boolean.TRUE.equals(stat.getSuccess()))
                .count();
        double successRate = totalApiCalls > 0 ? (double) successfulCalls / totalApiCalls * 100 : 0;
        dashboard.put("successRate", Math.round(successRate * 100) / 100.0);

        // 获取平均响应时间
        double avgResponseTime = apiStatisticsRepository.findAll()
                .stream()
                .mapToLong(stat -> stat.getExecutionTime())
                .average()
                .orElse(0);
        dashboard.put("avgResponseTime", Math.round(avgResponseTime * 100) / 100.0);

        // 获取最活跃的API
        List<Object[]> topApis = apiStatisticsRepository.findApiCounts(Pageable.ofSize(5)).getContent();
        dashboard.put("topApis", topApis);

        return dashboard;
    }

    private Map<String, Object> convertToMap(com.studentm.model.ApiStatistics stat) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", stat.getId());
        map.put("apiName", stat.getApiName());
        map.put("methodName", stat.getMethodName());
        map.put("requestUrl", stat.getRequestUrl());
        map.put("httpMethod", stat.getHttpMethod());
        map.put("invokeTime", stat.getInvokeTime());
        map.put("executionTime", stat.getExecutionTime());
        map.put("username", stat.getUsername());
        map.put("ip", stat.getIp());
        map.put("success", stat.getSuccess());
        map.put("errorMessage", stat.getErrorMessage());
        return map;
    }
}
