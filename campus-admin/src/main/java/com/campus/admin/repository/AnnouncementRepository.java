package com.campus.admin.repository;

import com.campus.admin.entity.Announcement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    @Query("SELECT a FROM Announcement a ORDER BY a.是否置顶 DESC, a.创建时间 DESC")
    Page<Announcement> findByOrderBy是否置顶Desc创建时间Desc(Pageable pageable);
}
