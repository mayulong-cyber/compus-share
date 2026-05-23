package com.campus.resource.repository;

import com.campus.resource.entity.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public interface ResourceRepository extends JpaRepository<Resource, Long> {

    Page<Resource> findBy状态(String 状态, Pageable pageable);

    Page<Resource> findBy状态And标题Containing(String 状态, String 标题, Pageable pageable);

    Page<Resource> findBy状态And分类ID(String 状态, Long 分类ID, Pageable pageable);

    Page<Resource> findBy状态And标题ContainingAnd分类ID(String 状态, String 标题, Long 分类ID, Pageable pageable);

    long countBy上传者IDAnd状态(Long 上传者ID, String 状态);

    @Query("SELECT COALESCE(SUM(r.下载数), 0) FROM Resource r WHERE r.上传者ID = :上传者ID AND r.状态 = :状态")
    long sumDownloadsBy上传者IDAnd状态(@Param("上传者ID") Long 上传者ID, @Param("状态") String 状态);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Resource r SET r.下载数 = r.下载数 + 1 WHERE r.id = :id")
    int increment下载数(@Param("id") Long id);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Resource r SET r.浏览数 = r.浏览数 + 1 WHERE r.id = :id")
    int increment浏览数(@Param("id") Long id);

    Page<Resource> findBy状态OrderBy创建时间Desc(String 状态, Pageable pageable);

    @Query("SELECT DISTINCT r.标题 FROM Resource r WHERE r.标题 LIKE CONCAT(:前缀,'%') AND r.状态 = :状态")
    List<String> findDistinct标题By前缀And状态(@Param("前缀") String 前缀, @Param("状态") String 状态, Pageable pageable);
}
