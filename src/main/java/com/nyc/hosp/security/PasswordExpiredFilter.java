package com.nyc.hosp.security;

import com.nyc.hosp.domain.Hospuser;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.OffsetDateTime;

@Component
public class PasswordExpiredFilter extends OncePerRequestFilter {

    private static final int PASSWORD_EXPIRY_DAYS = 60;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.getPrincipal() instanceof MyUser myUser) {
            Hospuser user = myUser.getHospuser();
            if (isPasswordExpired(user)) {
                String path = request.getRequestURI();
                if (!path.equals("/changepassword") && !path.equals("/logout")
                        && !path.startsWith("/css") && !path.startsWith("/js")
                        && !path.startsWith("/webjars") && !path.startsWith("/images")) {
                    response.sendRedirect("/changepassword");
                    return;
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean isPasswordExpired(Hospuser user) {
        if (user.getLastchangepassword() == null) {
            return true;
        }
        return user.getLastchangepassword().isBefore(OffsetDateTime.now().minusDays(PASSWORD_EXPIRY_DAYS));
    }
}
