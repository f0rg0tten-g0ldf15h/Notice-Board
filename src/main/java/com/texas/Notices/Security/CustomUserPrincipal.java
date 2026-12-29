package com.texas.Notices.Security;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.texas.Notices.Entities.Role;
import com.texas.Notices.Entities.Users;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public record CustomUserPrincipal(
        Long id,
        String name,
        String email,
        @JsonIgnore String password,
        Role role,
        Long departmentId,
        String departmentName
) implements UserDetails {

    public static CustomUserPrincipal from(Users user) {
        return new CustomUserPrincipal(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPassword() != null ? user.getPassword() : "",
                user.getRole(),
                user.getDepartment().getId(),
                user.getDepartment().getName()
        );
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }
}
