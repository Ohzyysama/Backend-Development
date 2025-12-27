package com.studentm.model;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "api_statistics")
@Data
public class ApiStatistics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "api_name")
    private String apiName;

    @Column(name = "method_name")
    private String methodName;

    @Column(name = "request_url")
    private String requestUrl;

    @Column(name = "http_method")
    private String httpMethod;

    @Column(name = "invoke_time")
    private LocalDateTime invokeTime;

    @Column(name = "execution_time")
    private Long executionTime;  // 执行时间，单位毫秒

    @Column(name = "user_id")
    private Long userId;

    private String username;

    private String ip;

    private Boolean success;

    private String errorMessage;
}
