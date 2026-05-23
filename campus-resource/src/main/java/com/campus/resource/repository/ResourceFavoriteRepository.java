package com.campus.resource.repository;

import com.campus.resource.entity.ResourceFavorite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ResourceFavoriteRepository extends JpaRepository<ResourceFavorite, Long> {

    boolean existsBy用户IDAnd资源ID(Long 用户ID, Long 资源ID);

    Page<ResourceFavorite> findBy用户IDOrderBy创建时间Desc(Long 用户ID, Pageable pageable);

    void deleteBy用户IDAnd资源ID(Long 用户ID, Long 资源ID);

    long countBy资源ID(Long 资源ID);

    long countBy用户ID(Long 用户ID);
}
