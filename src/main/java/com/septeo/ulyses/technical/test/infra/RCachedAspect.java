package com.septeo.ulyses.technical.test.infra;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

@Aspect
@Component
public class RCachedAspect {

    @Around("@annotation(RCached)")
    public Object cacheMethod(ProceedingJoinPoint pjp, RCached cached) throws Throwable {
        String cacheKey = buildCacheKey(pjp, cached.value());
        long ttlMillis = cached.ttlMinutes() * 60 * 1000;

        MethodSignature signature = (MethodSignature) pjp.getSignature();
        Method method = signature.getMethod();
        Class<?> returnType = method.getReturnType();

        return RCache.getOrCompute(cacheKey, ttlMillis, () -> {
            try {
                Object result = pjp.proceed();
                return Optional.ofNullable(result);
            } catch (Throwable t) {
                throw new RuntimeException(t);
            }
        }).orElse(null);
    }

    @Around("@annotation(REvict)")
    public Object evictCache(ProceedingJoinPoint pjp, REvict evict) throws Throwable {
        String evictValue = evict.value();
        String baseCacheKey = parseCacheKey(evictValue);

        RCache.evict(baseCacheKey);

        String[] parts = evictValue.split("\\.");
        if (parts.length > 1 && parts[1].contains("[")) {
            Object[] methodArgs = pjp.getArgs();
            if (methodArgs != null && methodArgs.length > 0) {
                for (Object arg : methodArgs) {
                    if (arg != null) {
                        String dynamicKey = baseCacheKey + ".[" + arg + "]";
                        RCache.evict(dynamicKey);
                    }
                }
            }
        }

        return pjp.proceed();
    }

    private String buildCacheKey(ProceedingJoinPoint pjp, String annotationValue) {
        String className = pjp.getTarget().getClass().getSimpleName();
        String methodName = pjp.getSignature().getName();

        if (annotationValue != null && !annotationValue.isEmpty()) {
            if (annotationValue.contains(".")) {
                String[] parts = annotationValue.split("\\.");
                className = parts[0];
                methodName = parts[1];
            } else {
                methodName = annotationValue;
            }
        }

        Object[] args = pjp.getArgs();
        if (args != null && args.length > 0) {
            String argsString = Arrays.stream(args)
                    .map(arg -> arg != null ? arg.toString() : "null")
                    .collect(Collectors.joining(","));
            return className + "." + methodName + ".[" + argsString + "]";
        }

        return className + "." + methodName;
    }

    private String parseCacheKey(String evictValue) {
        if (evictValue == null || evictValue.isEmpty()) {
            return "";
        }

        if (evictValue.contains(".")) {
            String[] parts = evictValue.split("\\.");
            if (parts.length > 1 && parts[1].contains("[")) {
                return parts[0] + "." + parts[1].split("\\[")[0];
            }
            return evictValue;
        }

        return evictValue;
    }
}
