package com.nyc.hosp.security;

import com.nyc.hosp.domain.Hospuser;
import com.nyc.hosp.repos.HospuserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.stereotype.Component;

@Component
public class LoginFailureListener {

    private static final Logger logger = LoggerFactory.getLogger(LoginFailureListener.class);

    private final LoginAttemptService loginAttemptService;
    private final HospuserRepository hospuserRepository;

    public LoginFailureListener(LoginAttemptService loginAttemptService,
                                HospuserRepository hospuserRepository) {
        this.loginAttemptService = loginAttemptService;
        this.hospuserRepository = hospuserRepository;
    }

    @EventListener
    public void onAuthenticationFailure(AuthenticationFailureBadCredentialsEvent event) {
        String username = (String) event.getAuthentication().getPrincipal();
        logger.warn("Failed login attempt for user: {}", username);

        loginAttemptService.loginFailed(username);

        if (loginAttemptService.isBlocked(username)) {
            Hospuser user = hospuserRepository.findByUsername(username);
            if (user != null && !user.isLocked()) {
                user.setLocked(true);
                hospuserRepository.save(user);
                logger.warn("Account locked for user: {} after {} failed attempts", username, loginAttemptService.getAttempts(username));
            }
        }
    }
}
