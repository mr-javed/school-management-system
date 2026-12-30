package com.school.backend.features.library.service;

import com.school.backend.features.library.dto.LibraryDtos.BookRequest;
import com.school.backend.features.library.dto.LibraryDtos.IssueRequest;
import com.school.backend.features.library.dto.LibraryDtos.ReturnRequest;
import com.school.backend.features.library.entity.Book;
import com.school.backend.features.library.entity.BookIssueRecord;
import java.util.List;

public interface LibraryService {

    List<Book> listBooks(String query);

    Book createBook(BookRequest req);

    List<BookIssueRecord> listIssues(boolean activeOnly);

    BookIssueRecord issueBook(IssueRequest req);

    BookIssueRecord returnBook(Long issueId, ReturnRequest req);
}