package com.campus.social.repository;

import com.campus.social.entity.DiscussionPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DiscussionRepository extends JpaRepository<DiscussionPost, Long> {

    Page<DiscussionPost> findBy版块ID(Long 版块ID, Pageable pageable);

    Page<DiscussionPost> findBy版块IDAnd标题Containing(Long 版块ID, String 标题, Pageable pageable);

    Page<DiscussionPost> findBy标题Containing(String 标题, Pageable pageable);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE DiscussionPost d SET d.浏览数 = d.浏览数 + 1 WHERE d.id = :id")
    int increment浏览数(@Param("id") Long id);
}
