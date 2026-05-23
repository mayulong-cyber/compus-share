package com.campus.user.repository;

import com.campus.user.entity.PointsLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PointsLogRepository extends JpaRepository<PointsLog, Long> {

    @Query("SELECT p FROM PointsLog p WHERE p.用户ID = :用户ID ORDER BY p.创建时间 DESC")
    Page<PointsLog> findBy用户IDOrderBy创建时间Desc(@Param("用户ID") Long 用户ID, Pageable pageable);

    long countBy用户IDAnd原因(Long 用户ID, String 原因);
}
