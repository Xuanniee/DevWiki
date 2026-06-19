package com.xuannie.DevWiki.page.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents a row in the DB as a Java Object/Bean
 */
@Entity
@Table(name = "pages")
public class Page {
    /**
     * Page Attributes
     */
    // Long because page can have a null ID before it is actually persisted
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(columnDefinition = "TEXT")
    private String bodyContent;
    private String title;
    private LocalDateTime created;
    private LocalDateTime modified;

    /**
     * Constructors
     * One for JPA/Hibernate which requires a no-argument constructor
     * The other to actually create a Java Page object/bean
     */
    // Basically used by SQL for their queries
    protected Page() {};
    public Page(String title, String bodyContent) {
        this.title = title;
        this.bodyContent = bodyContent;
        this.created = LocalDateTime.now();
        this.modified = LocalDateTime.now();
    }

    /**
     * Page Methods
     */
    public Long getId() {
        return this.id;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String newTitle) {
        this.title = newTitle;
        // Update the Modified Timestamp
        this.modified = LocalDateTime.now();
    }

    public String getBodyContent() {
        return this.bodyContent;
    }

    public void setBodyContent(String newBodyContent) {
        this.bodyContent = newBodyContent;
        // Update the Modified Timestamp
        this.modified = LocalDateTime.now();
    }

    public LocalDateTime getModified() {
        return this.modified;
    }

    public LocalDateTime getCreated() {
        return this.created;
    }
}
