package com.campus.user.repository;

import com.campus.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findBy学号或工号(String 学号或工号);

    boolean existsBy学号或工号(String 学号或工号);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE User u SET u.积分 = u.积分 + :delta WHERE u.id = :userId")
    int increment积分(@Param("userId") Long userId, @Param("delta") int delta);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE User u SET u.等级 = :level WHERE u.id = :userId")
    int update等级(@Param("userId") Long userId, @Param("level") int level);
}
