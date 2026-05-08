package com.nyc.hosp.security;

import com.nyc.hosp.domain.Hospuser;
import com.nyc.hosp.repos.HospuserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.OffsetDateTime;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private static final Logger logger = LoggerFactory.getLogger(CustomAuthenticationSuccessHandler.class);
    private static final int PASSWORD_EXPIRY_DAYS = 60;

    private final LoginAttemptService loginAttemptService;
    private final HospuserRepository hospuserRepository;

    public CustomAuthenticationSuccessHandler(LoginAttemptService loginAttemptService,
                                             HospuserRepository hospuserRepository) {
        this.loginAttemptService = loginAttemptService;
        this.hospuserRepository = hospuserRepository;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        MyUser myUser = (MyUser) authentication.getPrincipal();
        Hospuser user = myUser.getHospuser();

        logger.info("Successful login for user: {}", user.getUsername());

        loginAttemptService.loginSucceeded(user.getUsername());

        user.setLastlogondatetime(OffsetDateTime.now());
        hospuserRepository.save(user);

        if (isPasswordExpired(user)) {
            logger.info("Password expired for user: {}, redirecting to change password", user.getUsername());
            response.sendRedirect("/changepassword");
        } else {
            response.sendRedirect("/");
        }
    }

    private boolean isPasswordExpired(Hospuser user) {
        if (user.getLastchangepassword() == null) {
            return true;
        }
        return user.getLastchangepassword().isBefore(OffsetDateTime.now().minusDays(PASSWORD_EXPIRY_DAYS));
    }
}
