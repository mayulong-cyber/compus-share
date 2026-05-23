package com.campus.social.repository;

import com.campus.social.entity.Follow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FollowRepository extends JpaRepository<Follow, Long> {

    Optional<Follow> findBy关注者IDAnd被关注者ID(Long 关注者ID, Long 被关注者ID);

    boolean existsBy关注者IDAnd被关注者ID(Long 关注者ID, Long 被关注者ID);

    Page<Follow> findBy关注者ID(Long 关注者ID, Pageable pageable);

    Page<Follow> findBy被关注者ID(Long 被关注者ID, Pageable pageable);

    long countBy关注者ID(Long 关注者ID);

    long countBy被关注者ID(Long 被关注者ID);

    void deleteBy关注者IDAnd被关注者ID(Long 关注者ID, Long 被关注者ID);
}
