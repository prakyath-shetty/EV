package com.voltway.auth;
import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Entity @Table(name="user_accounts")
public class UserAccount {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @Column(nullable=false,unique=true) private String email;
    @Column(name="password_hash",nullable=false) private String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private AccountRole role;
    @Column(nullable=false) private boolean enabled=true;
    @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
    @Column(name="updated_at",nullable=false) private Instant updatedAt=Instant.now();
    protected UserAccount(){}
    public UserAccount(String email,String passwordHash,AccountRole role){this.email=email.toLowerCase().trim();this.passwordHash=passwordHash;this.role=role;}
    public UUID getId(){return id;} public String getEmail(){return email;} public String getPasswordHash(){return passwordHash;} public AccountRole getRole(){return role;} public boolean isEnabled(){return enabled;}
}
