package com.example.knowledgebase.mapper;

import com.example.knowledgebase.entity.Document;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class DocumentMapper {
    private final JdbcTemplate jdbcTemplate;

    public DocumentMapper(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Document insert(Document document) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO document (title, content, status, owner_id) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, document.getTitle());
            ps.setString(2, document.getContent());
            ps.setInt(3, document.getStatus());
            ps.setLong(4, document.getOwnerId());
            return ps;
        }, keyHolder);
        document.setId(keyHolder.getKey().longValue());
        return findById(document.getId()).orElse(document);
    }

    public List<Document> findAll() {
        return jdbcTemplate.query(
                "SELECT id, title, content, status, owner_id, created_at, updated_at FROM document ORDER BY updated_at DESC",
                rowMapper()
        );
    }

    public List<Document> findByOwnerId(Long ownerId) {
        return jdbcTemplate.query(
                "SELECT id, title, content, status, owner_id, created_at, updated_at FROM document WHERE owner_id = ? ORDER BY updated_at DESC",
                rowMapper(),
                ownerId
        );
    }

    public Optional<Document> findById(Long id) {
        return jdbcTemplate.query(
                "SELECT id, title, content, status, owner_id, created_at, updated_at FROM document WHERE id = ?",
                rowMapper(),
                id
        ).stream().findFirst();
    }

    public int updateStatus(Long id, Integer status) {
        return jdbcTemplate.update("UPDATE document SET status = ? WHERE id = ?", status, id);
    }

    private RowMapper<Document> rowMapper() {
        return (rs, rowNum) -> mapDocument(rs);
    }

    private Document mapDocument(ResultSet rs) throws SQLException {
        Document document = new Document();
        document.setId(rs.getLong("id"));
        document.setTitle(rs.getString("title"));
        document.setContent(rs.getString("content"));
        document.setStatus(rs.getInt("status"));
        document.setOwnerId(rs.getLong("owner_id"));
        document.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        document.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return document;
    }
}
