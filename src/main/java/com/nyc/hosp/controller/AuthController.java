package com.nyc.hosp.controller;

import com.nyc.hosp.domain.Hospuser;
import com.nyc.hosp.repos.HospuserRepository;
import com.nyc.hosp.security.MyUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.OffsetDateTime;

@Controller
public class AuthController {

    private final HospuserRepository hospuserRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthController(HospuserRepository hospuserRepository, BCryptPasswordEncoder passwordEncoder) {
        this.hospuserRepository = hospuserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/changepassword")
    public String changePasswordForm() {
        return "changepassword";
    }

    @PostMapping("/changepassword")
    public String changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        MyUser myUser = (MyUser) auth.getPrincipal();
        Hospuser user = myUser.getHospuser();

        if (!passwordEncoder.matches(oldPassword, user.getUserpassword())) {
            model.addAttribute("error", "Current password is incorrect.");
            return "changepassword";
        }

        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "New passwords do not match.");
            return "changepassword";
        }

        if (!newPassword.matches("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$")) {
            model.addAttribute("error", "Password must be at least 8 characters with uppercase, lowercase, digit, and special character.");
            return "changepassword";
        }

        user.setUserpassword(passwordEncoder.encode(newPassword));
        user.setLastchangepassword(OffsetDateTime.now());
        hospuserRepository.save(user);

        MyUser updatedUser = new MyUser(user);
        UsernamePasswordAuthenticationToken newAuth =
                new UsernamePasswordAuthenticationToken(updatedUser, null, updatedUser.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(newAuth);

        model.addAttribute("success", "Password changed successfully.");
        return "changepassword";
    }

    @GetMapping("/403")
    public String accessDenied() {
        return "error/403";
    }
}
