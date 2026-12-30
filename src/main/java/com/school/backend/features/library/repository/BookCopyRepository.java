package com.school.backend.features.library.repository;

import com.school.backend.features.library.entity.BookCopy;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {
    List<BookCopy> findByBookId(Long bookId);
}