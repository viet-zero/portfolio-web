package com.portfolio.messaging;

import com.portfolio.entity.StoredFile;
import java.nio.file.Path;

public record FileDownload(StoredFile file,Path path) { }
