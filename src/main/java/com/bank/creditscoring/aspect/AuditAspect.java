package com.bank.creditscoring.aspect;

import com.bank.creditscoring.model.CreditApplication;
import com.bank.creditscoring.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Optional;

@Aspect
@Component
public class AuditAspect {

    private static final Logger log = LoggerFactory.getLogger(AuditAspect.class);

    private final AuditLogService auditLogService;

    public AuditAspect(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @Pointcut("execution(* com.bank.creditscoring.repository.CreditApplicationRepository.save(..))")
    public void repositorySave() {}

    @Pointcut("execution(* com.bank.creditscoring.repository.CreditApplicationRepository.find*(..))")
    public void repositoryFind() {}

    @Pointcut("execution(* com.bank.creditscoring.repository.CreditApplicationRepository.delete*(..))")
    public void repositoryDelete() {}

    @Around("repositorySave()")
    public Object auditSave(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        boolean isNew = false;
        String entityId = null;

        if (args.length > 0 && args[0] instanceof CreditApplication app) {
            isNew = (app.getId() == null);
            entityId = app.getId() != null ? app.getId().toString() : null;
        }

        Object result = joinPoint.proceed();

        try {
            String resultEntityId = entityId;
            if (result instanceof CreditApplication savedApp) {
                resultEntityId = savedApp.getId() != null ? savedApp.getId().toString() : null;
            }

            String operationType = isNew ? "CREATE" : "UPDATE";
            String userId = getCurrentUserId();
            String ipAddress = getCurrentIpAddress();
            String requestData = summarizeArgs(args);

            auditLogService.logAccess(operationType, "CreditApplication", resultEntityId,
                    userId, ipAddress, requestData, null, "SUCCESS");
        } catch (Exception e) {
            log.warn("Failed to create audit log for save operation", e);
        }

        return result;
    }

    @Around("repositoryFind()")
    public Object auditFind(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();

        try {
            String methodName = joinPoint.getSignature().getName();
            String userId = getCurrentUserId();
            String ipAddress = getCurrentIpAddress();
            String entityId = extractEntityIdFromArgs(joinPoint.getArgs());

            auditLogService.logAccess("READ", "CreditApplication", entityId,
                    userId, ipAddress, methodName, null, "SUCCESS");
        } catch (Exception e) {
            log.warn("Failed to create audit log for read operation", e);
        }

        return result;
    }

    @Around("repositoryDelete()")
    public Object auditDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        String entityId = extractEntityIdFromArgs(joinPoint.getArgs());

        Object result = joinPoint.proceed();

        try {
            String userId = getCurrentUserId();
            String ipAddress = getCurrentIpAddress();

            auditLogService.logAccess("DELETE", "CreditApplication", entityId,
                    userId, ipAddress, null, null, "SUCCESS");
        } catch (Exception e) {
            log.warn("Failed to create audit log for delete operation", e);
        }

        return result;
    }

    private String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return "anonymous";
    }

    private String getCurrentIpAddress() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String forwarded = request.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.isEmpty()) {
                return forwarded.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        }
        return "unknown";
    }

    private String extractEntityIdFromArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return null;
        }
        Object first = args[0];
        if (first instanceof Long id) {
            return id.toString();
        }
        if (first instanceof Optional<?> opt && opt.isPresent()) {
            Object val = opt.get();
            if (val instanceof Long id) {
                return id.toString();
            }
        }
        if (first instanceof String s) {
            return s;
        }
        return null;
    }

    private String summarizeArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return null;
        }
        Object first = args[0];
        if (first instanceof CreditApplication app) {
            return String.format("applicantId=%s, applicantName=%s, requestedAmount=%s",
                    app.getApplicantId(), app.getApplicantName(), app.getRequestedAmount());
        }
        return first.getClass().getSimpleName();
    }
}
