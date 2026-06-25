package com.example.knowledgebase.controller;

import com.example.knowledgebase.dto.DocumentCreateRequest;
import com.example.knowledgebase.dto.StatusUpdateRequest;
import com.example.knowledgebase.entity.Document;
import com.example.knowledgebase.entity.User;
import com.example.knowledgebase.service.AuthService;
import com.example.knowledgebase.service.DocumentService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    private final AuthService authService;
    private final DocumentService documentService;

    public DocumentController(AuthService authService, DocumentService documentService) {
        this.authService = authService;
        this.documentService = documentService;
    }

    @GetMapping
    public List<Document> list(HttpSession session) {
        User user = authService.currentUser(session);
        return documentService.list(user);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Document create(@Valid @RequestBody DocumentCreateRequest request, HttpSession session) {
        User user = authService.currentUser(session);
        return documentService.create(request, user);
    }

    @PatchMapping("/{id}/status")
    public Document updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request,
            HttpSession session
    ) {
        User user = authService.currentUser(session);
        return documentService.updateStatus(id, request.getStatus(), user);
    }
}
