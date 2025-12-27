package com.studentm.aspect;

import com.studentm.model.ApiStatistics;
import com.studentm.repository.ApiStatisticsRepository;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Aspect
@Component
public class ApiStatisticsAspect {

    @Autowired
    private ApiStatisticsRepository apiStatisticsRepository;

    @Pointcut("@annotation(org.springframework.web.bind.annotation.GetMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.PutMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.DeleteMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.RequestMapping)")
    public void apiPointcut() {}

    @Around("apiPointcut()")
    public Object aroundApiCall(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        boolean success = true;
        String errorMessage = null;

        try {
            result = joinPoint.proceed();
        } catch (Exception e) {
            success = false;
            errorMessage = e.getMessage();
            throw e;
        } finally {
            long executionTime = System.currentTimeMillis() - startTime;
            saveApiStatistics(joinPoint, executionTime, success, errorMessage);
        }

        return result;
    }

    private void saveApiStatistics(ProceedingJoinPoint joinPoint, long executionTime,
                                   boolean success, String errorMessage) {
        try {
            HttpServletRequest request = ((ServletRequestAttributes)
                    RequestContextHolder.getRequestAttributes()).getRequest();

            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication != null ? authentication.getName() : "anonymous";

            ApiStatistics statistics = new ApiStatistics();
            statistics.setApiName(method.getName());
            statistics.setMethodName(method.getDeclaringClass().getName() + "." + method.getName());
            statistics.setRequestUrl(request.getRequestURI());
            statistics.setHttpMethod(request.getMethod());
            statistics.setInvokeTime(LocalDateTime.now());
            statistics.setExecutionTime(executionTime);
            statistics.setUsername(username);
            statistics.setIp(getClientIp(request));
            statistics.setSuccess(success);
            statistics.setErrorMessage(errorMessage);

            apiStatisticsRepository.save(statistics);

        } catch (Exception e) {
            // 记录API统计不应影响正常业务
            e.printStackTrace();
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
