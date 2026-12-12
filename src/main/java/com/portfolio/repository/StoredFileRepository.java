package com.portfolio.repository;

import com.portfolio.entity.StoredFile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoredFileRepository extends JpaRepository<StoredFile,Long> { }
