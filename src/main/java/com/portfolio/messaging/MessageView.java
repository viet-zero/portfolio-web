package com.portfolio.messaging;

import java.time.LocalDateTime;
import java.util.List;

public record MessageView(Long id,Long senderId,String senderName,String body,String messageType,
                          LocalDateTime createdAt,List<AttachmentView> attachments) { }
