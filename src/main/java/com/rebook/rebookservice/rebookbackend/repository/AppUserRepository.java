package com.rebook.rebookservice.rebookbackend.repository;

import com.rebook.rebookservice.rebookbackend.domain.entity.AppUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUserId(String userId);

    Optional<AppUser> findByEmail(String email);

    boolean existsByUserId(String userId);

    boolean existsByEmail(String email);
}
