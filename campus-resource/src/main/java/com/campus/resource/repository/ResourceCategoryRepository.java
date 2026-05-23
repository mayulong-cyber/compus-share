package com.campus.resource.repository;

import com.campus.resource.entity.ResourceCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResourceCategoryRepository extends JpaRepository<ResourceCategory, Long> {

    List<ResourceCategory> findAllByOrderBy排序序号Asc();

    List<ResourceCategory> findBy父级ID(Long 父级ID);
}
