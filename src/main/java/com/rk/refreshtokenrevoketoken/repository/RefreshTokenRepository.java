package com.rk.refreshtokenrevoketoken.repository;

import com.rk.refreshtokenrevoketoken.entity.RefreshToken;
import com.rk.refreshtokenrevoketoken.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    @Modifying
    void deleteByUser(User user);
}
