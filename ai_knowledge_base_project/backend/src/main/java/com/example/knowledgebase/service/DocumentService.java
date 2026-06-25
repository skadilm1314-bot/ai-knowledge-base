package com.example.knowledgebase.service;

import com.example.knowledgebase.dto.DocumentCreateRequest;
import com.example.knowledgebase.entity.Document;
import com.example.knowledgebase.entity.User;
import com.example.knowledgebase.mapper.DocumentMapper;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DocumentService {
    private final DocumentMapper documentMapper;

    public DocumentService(DocumentMapper documentMapper) {
        this.documentMapper = documentMapper;
    }

    public Document create(DocumentCreateRequest request, User user) {
        Document document = new Document();
        document.setTitle(request.getTitle());
        document.setContent(request.getContent());
        document.setStatus(0);
        document.setOwnerId(user.getId());
        return documentMapper.insert(document);
    }

    public List<Document> list(User user) {
        if (isAdmin(user)) {
            return documentMapper.findAll();
        }
        return documentMapper.findByOwnerId(user.getId());
    }

    public Document updateStatus(Long id, Integer status, User user) {
        if (!isAdmin(user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only administrators can update document status");
        }
        Document document = documentMapper.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found"));
        validateTransition(document.getStatus(), status);
        documentMapper.updateStatus(id, status);
        return documentMapper.findById(id).orElse(document);
    }

    private void validateTransition(Integer currentStatus, Integer nextStatus) {
        if (nextStatus < currentStatus) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Document status cannot move backward");
        }
        if (nextStatus - currentStatus > 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Document status must follow the lifecycle order");
        }
    }

    private boolean isAdmin(User user) {
        return "ADMIN".equals(user.getRole());
    }
}
