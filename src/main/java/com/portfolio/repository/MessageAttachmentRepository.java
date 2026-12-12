package com.portfolio.repository;

import com.portfolio.entity.MessageAttachment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MessageAttachmentRepository extends JpaRepository<MessageAttachment,Long> {
    List<MessageAttachment> findByMessage_Id(Long messageId);
    @Query("select count(a) from MessageAttachment a where a.file.id=:fileId and a.message.conversation.order.id=:orderId and (a.message.conversation.order.buyer.id=:userId or a.message.conversation.order.seller.id=:userId)")
    long countAuthorizedDownloads(@Param("fileId") Long fileId,@Param("orderId") Long orderId,@Param("userId") Long userId);
}
