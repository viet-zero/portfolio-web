package com.portfolio.messaging;

import java.time.LocalDateTime;
import java.util.List;

public record AttachmentView(Long id,String name,String mimeType,long sizeBytes,String downloadUrl) { }
