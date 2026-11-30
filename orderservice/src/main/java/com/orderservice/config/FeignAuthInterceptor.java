package com.orderservice.config;



import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class FeignAuthInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null) {
            // Current user ka username aur role nikaalo
            String username = auth.getName();
            String role = auth.getAuthorities().iterator().next().getAuthority();

            // Menu Service ko headers bhej do
            template.header("X-Auth-User", username);
            template.header("X-Auth-Role", role);
        }
    }
}
