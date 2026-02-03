package com.stockportfolio.service.dto;

import java.time.LocalDateTime;

public class NewsItemDTO {
    private String title;
    private String link;
    private String publisher;
    private LocalDateTime publishedAt;
    private String summary;

    public NewsItemDTO() {}

    public NewsItemDTO(String title, String link, String publisher, LocalDateTime publishedAt, String summary) {
        this.title = title;
        this.link = link;
        this.publisher = publisher;
        this.publishedAt = publishedAt;
        this.summary = summary;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }
    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }
    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
}
