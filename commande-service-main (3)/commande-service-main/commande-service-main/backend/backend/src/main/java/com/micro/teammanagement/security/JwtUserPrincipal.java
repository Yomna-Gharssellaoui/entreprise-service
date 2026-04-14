package com.micro.teammanagement.security;

import com.micro.teammanagement.common.enums.Role;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class JwtUserPrincipal implements UserDetails {

    private final UUID userId;
    private final String rawSubject;
    private final String tenantId;
    private final Role role;
    private final String email;
    private final List<String> permissions;

    public JwtUserPrincipal(UUID userId, String rawSubject, String tenantId, Role role, String email, List<String> permissions) {
        this.userId = userId;
        this.rawSubject = rawSubject;
        this.tenantId = tenantId;
        this.role = role;
        this.email = email;
        this.permissions = permissions == null ? List.of() : List.copyOf(permissions);
    }

    public UUID getUserId() {
        return userId;
    }

    public String getRawSubject() {
        return rawSubject;
    }

    public String getTenantId() {
        return tenantId;
    }

    public Role getRole() {
        return role;
    }

    public String getEmail() {
        return email;
    }

    public List<String> getPermissions() {
        return permissions;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return email != null ? email : userId.toString();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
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
}
