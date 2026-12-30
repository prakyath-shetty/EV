package com.voltway.auth;
import jakarta.persistence.LockModeType;import org.springframework.data.jpa.repository.*;import org.springframework.data.repository.query.Param;import java.util.*;
public interface RefreshTokenRepository extends JpaRepository<RefreshToken,UUID>{@Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select t from RefreshToken t join fetch t.user where t.tokenHash=:hash") Optional<RefreshToken> findForUpdate(@Param("hash") String hash);}
