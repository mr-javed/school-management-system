package com.school.backend.features.library.service.impl;

import com.school.backend.common.exception.BusinessRuleException;
import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.library.dto.LibraryDtos.BookRequest;
import com.school.backend.features.library.dto.LibraryDtos.IssueRequest;
import com.school.backend.features.library.dto.LibraryDtos.ReturnRequest;
import com.school.backend.features.library.entity.Book;
import com.school.backend.features.library.entity.BookIssueRecord;
import com.school.backend.features.library.repository.BookIssueRepository;
import com.school.backend.features.library.repository.BookRepository;
import com.school.backend.features.library.service.LibraryService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LibraryServiceImpl implements LibraryService {

    private final BookRepository bookRepository;
    private final BookIssueRepository issueRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Book> listBooks(String query) {
        if (query != null && !query.isBlank()) {
            return bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(
                    query.trim(), query.trim());
        }
        return bookRepository.findAll();
    }

    @Override
    @Transactional
    public Book createBook(BookRequest req) {
        int copies = req.getTotalCopies() != null && req.getTotalCopies() > 0 ? req.getTotalCopies() : 1;
        return bookRepository.save(Book.builder()
                .title(req.getTitle().trim())
                .author(req.getAuthor().trim())
                .isbn(req.getIsbn())
                .publisher(req.getPublisher())
                .category(req.getCategory())
                .rackNumber(req.getRackNumber())
                .totalCopies(copies)
                .availableCopies(copies)
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookIssueRecord> listIssues(boolean activeOnly) {
        return activeOnly
                ? issueRepository.findByReturnedFalseOrderByDueDateAsc()
                : issueRepository.findAllByOrderByIdDesc();
    }

    @Override
    @Transactional
    public BookIssueRecord issueBook(IssueRequest req) {
        Book book = bookRepository
                .findById(req.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + req.getBookId()));
        int available = book.getAvailableCopies() != null ? book.getAvailableCopies() : 0;
        if (available <= 0) {
            throw new BusinessRuleException("No available copies for book: " + book.getTitle());
        }
        book.setAvailableCopies(available - 1);
        bookRepository.save(book);

        LocalDate due = req.getDueDate() != null ? req.getDueDate() : LocalDate.now().plusDays(14);
        return issueRepository.save(BookIssueRecord.builder()
                .bookId(book.getId())
                .bookTitle(book.getTitle())
                .borrowerType(req.getBorrowerType().trim().toUpperCase())
                .borrowerId(req.getBorrowerId())
                .borrowerName(req.getBorrowerName())
                .issueDate(LocalDate.now())
                .dueDate(due)
                .returned(false)
                .build());
    }

    @Override
    @Transactional
    public BookIssueRecord returnBook(Long issueId, ReturnRequest req) {
        BookIssueRecord record = issueRepository
                .findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue record not found: " + issueId));
        if (!record.isReturned()) {
            record.setReturned(true);
            LocalDate today = LocalDate.now();
            record.setReturnDate(today);
            if (req != null && req.getFineAmount() != null) {
                record.setFineAmount(req.getFineAmount());
            } else if (record.getDueDate() != null && today.isAfter(record.getDueDate())) {
                long overdueDays = ChronoUnit.DAYS.between(record.getDueDate(), today);
                record.setFineAmount(BigDecimal.valueOf(overdueDays * 5L));
            }
            issueRepository.save(record);

            bookRepository.findById(record.getBookId()).ifPresent(book -> {
                int total = book.getTotalCopies() != null ? book.getTotalCopies() : 1;
                int available = book.getAvailableCopies() != null ? book.getAvailableCopies() : 0;
                book.setAvailableCopies(Math.min(total, available + 1));
                bookRepository.save(book);
            });
        }
        return record;
    }
}