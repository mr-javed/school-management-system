package com.school.backend.features.library.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.library.dto.LibraryDtos.BookRequest;
import com.school.backend.features.library.dto.LibraryDtos.IssueRequest;
import com.school.backend.features.library.dto.LibraryDtos.ReturnRequest;
import com.school.backend.features.library.entity.Book;
import com.school.backend.features.library.entity.BookIssueRecord;
import com.school.backend.features.library.service.LibraryService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/library")
@RequiredArgsConstructor
public class LibraryController {

    private final LibraryService libraryService;

    @GetMapping("/books")
    public ApiResponse<List<Book>> listBooks(@RequestParam(required = false) String q) {
        return ApiResponse.ok(libraryService.listBooks(q));
    }

    @PostMapping("/books")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<Book> createBook(@Valid @RequestBody BookRequest request) {
        return ApiResponse.ok("Book added", libraryService.createBook(request));
    }

    @GetMapping("/issues")
    public ApiResponse<List<BookIssueRecord>> listIssues(
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        return ApiResponse.ok(libraryService.listIssues(activeOnly));
    }

    @PostMapping("/issues")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<BookIssueRecord> issueBook(@Valid @RequestBody IssueRequest request) {
        return ApiResponse.ok("Book issued", libraryService.issueBook(request));
    }

    @PatchMapping("/issues/{id}/return")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<BookIssueRecord> returnBook(
            @PathVariable Long id, @RequestBody(required = false) ReturnRequest request) {
        return ApiResponse.ok("Book returned", libraryService.returnBook(id, request));
    }
}