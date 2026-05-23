package com.campus.social.repository;

import com.campus.social.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    @Query("SELECT c FROM Comment c WHERE c.资源ID = :资源ID AND c.父级ID IS NULL ORDER BY c.创建时间 ASC")
    Page<Comment> findTopLevelBy资源ID(@Param("资源ID") Long 资源ID, Pageable pageable);

    List<Comment> findBy父级IDIn(List<Long> 父级IDs);

    long countBy资源ID(Long 资源ID);
}
