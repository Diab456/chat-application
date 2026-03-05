package com.chatapp.chat_application.infrastructure.config.cache;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.stream.Collectors;

import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

@Component("customKeyGenerator")
public class CacheKeyGenerator implements KeyGenerator {
    
    @Override
    @NonNull
    public Object generate(@NonNull Object target, @NonNull Method method, @NonNull Object... params) {
        return target.getClass().getSimpleName() + "_"
                + method.getName() + "_"
                + Arrays.stream(params)
                .map(param -> param == null ? "null" : param.toString())
                .collect(Collectors.joining("_"));
    }
}