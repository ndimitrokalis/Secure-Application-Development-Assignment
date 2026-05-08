package com.nyc.hosp.security;

import com.nyc.hosp.domain.Hospuser;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class MyUser implements UserDetails, CredentialsContainer {

    private final Hospuser hospuser;

    public MyUser(Hospuser hospuser) {
        this.hospuser = hospuser;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(hospuser.getRole().getRolename()));
    }

    @Override
    public String getPassword() {
        return hospuser.getUserpassword();
    }

    @Override
    public String getUsername() {
        return hospuser.getUsername();
    }

    @Override
    public boolean isAccountNonLocked() {
        return !hospuser.isLocked();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public void eraseCredentials() {
        // Keep credentials available for password change and session operations
    }

    public Hospuser getHospuser() {
        return hospuser;
    }
}
