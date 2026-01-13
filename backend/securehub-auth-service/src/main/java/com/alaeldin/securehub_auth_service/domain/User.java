package com.alaeldin.securehub_auth_service.domain;

import com.alaeldin.securehub_auth_service.constant.Role;
import com.alaeldin.securehub_auth_service.constant.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity(name = "users")
@Schema(hidden = true)
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "id", length = 36)
    private UUID id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false, unique = true)
    private String email;
    @Column(nullable = false)
    private String password;
    @Column(nullable = false)
    private String role;
    @Enumerated(EnumType.STRING)
    private Status status;
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdDate;

    @PrePersist
    protected void onCreate() {
        this.createdDate = LocalDateTime.now();
    }

    public Role getRole()
    {
        return Role.fromDbValue(this.role);
    }

    public void setRole(Role role)
    {
        this.role = role.getdbValue();
    }

    public void setRole(String roleString)
    {
        if (roleString == null || roleString.isBlank()) {
            this.role = Role.USER.getdbValue(); // Default to USER
        } else {
            // Try to parse as enum first, then use fromDbValue for flexible parsing
            try {
                Role roleEnum = Role.valueOf(roleString.toUpperCase());
                this.role = roleEnum.getdbValue();
            } catch (IllegalArgumentException e) {
                // If valueOf fails, try fromDbValue which has better error handling
                Role roleEnum = Role.fromDbValue(roleString);
                this.role = roleEnum.getdbValue();
            }
        }
    }

    // UserDetails interface implementation
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + this.role));
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return this.email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return this.status == Status.ACTIVE;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return this.status == Status.ACTIVE;
    }
}
