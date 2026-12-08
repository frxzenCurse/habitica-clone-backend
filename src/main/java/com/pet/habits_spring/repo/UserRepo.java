package com.pet.habits_spring.repo;

import com.pet.habits_spring.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface UserRepo extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Boolean existsByUsername(String username);
    @Modifying
    @Query("UPDATE User u SET u.lastCron = :now WHERE u.id = :userId AND u.lastCron = :expectedLastCron")
    Integer tryAcquireCronLock(@Param("userId") Long userId,
                           @Param("expectedLastCron") Instant expectedLastCron,
                           @Param("now") Instant now);
}
