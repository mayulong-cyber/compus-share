package com.campus.social.repository;

import com.campus.social.entity.PrivateMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrivateMessageRepository extends JpaRepository<PrivateMessage, Long> {

    @Query("SELECT m FROM PrivateMessage m WHERE (m.发送者ID = :用户A AND m.接收者ID = :用户B) OR (m.发送者ID = :用户B AND m.接收者ID = :用户A) ORDER BY m.创建时间 ASC")
    Page<PrivateMessage> findConversation(@Param("用户A") Long 用户A, @Param("用户B") Long 用户B, Pageable pageable);

    @Query("SELECT m FROM PrivateMessage m WHERE m.发送者ID = :用户ID OR m.接收者ID = :用户ID ORDER BY m.创建时间 DESC")
    List<PrivateMessage> findAllBy用户ID(@Param("用户ID") Long 用户ID);

    long countBy接收者IDAnd是否已读False(Long 接收者ID);

    @Modifying
    @Query("UPDATE PrivateMessage m SET m.是否已读 = true WHERE m.接收者ID = :接收者ID AND m.发送者ID = :发送者ID AND m.是否已读 = false")
    int markAsRead(@Param("接收者ID") Long 接收者ID, @Param("发送者ID") Long 发送者ID);
}
