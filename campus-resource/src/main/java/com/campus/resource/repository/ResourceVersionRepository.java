package com.campus.resource.repository;

import com.campus.resource.entity.ResourceVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResourceVersionRepository extends JpaRepository<ResourceVersion, Long> {

    List<ResourceVersion> findBy资源IDOrderBy创建时间Desc(Long 资源ID);

    long countBy资源ID(Long 资源ID);
}
