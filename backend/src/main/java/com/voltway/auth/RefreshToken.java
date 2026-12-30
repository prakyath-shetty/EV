package com.voltway.auth;
import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
@Entity @Table(name="refresh_tokens")
public class RefreshToken {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id") private UserAccount user;
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name="token_hash",nullable=false,unique=true,length=64) private String tokenHash;
    @Column(name="expires_at",nullable=false) private Instant expiresAt;
    @Column(name="revoked_at") private Instant revokedAt;
    @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
    protected RefreshToken(){}
    public RefreshToken(UserAccount user,String hash,Instant expires){this.user=user;tokenHash=hash;expiresAt=expires;}
    public UserAccount getUser(){return user;} public boolean isUsable(Instant now){return revokedAt==null&&expiresAt.isAfter(now);} public void revoke(){revokedAt=Instant.now();}
}
