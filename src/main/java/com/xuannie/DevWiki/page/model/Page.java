package com.xuannie.DevWiki.page.model;

import com.xuannie.DevWiki.notebook.model.Notebook;
import jakarta.persistence.*;
import org.hibernate.annotations.BatchSize;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
     * 1. Notebooks can hold Pages, but each Page belongs to at most 1 Notebook
     * 2. Pages can hold other pages as well like in Notion, which is why we need
     * self-referencing
     *
     * Example
     * Space: "Computer Science"
     * ├── Page: "Algorithms"          ← top-level, parent = null
     * │   ├── Page: "Sorting"         ← child of Algorithms
     * │   │   ├── Page: "Quicksort"   ← child of Sorting
     * │   │   └── Page: "Mergesort"
     * │   └── Page: "Graph Traversal"
     * └── Page: "Networking"
     *     └── Page: "TCP/IP"
     */
    // Cannot be nullable since a Page must always belong to a Notebook
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "notebookId", nullable = false)
    private Notebook notebook;

    // Self-Referencing since each nested Page can only be nested in one Parent Page at most (e.g. Notion)
    // Can be nullable as possible for a page to not be nested in another page
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parentId", nullable = true)
    private Page parentPage;

    // Relationship for holding other Pages i.e. its children
    // mappedBy refers to which column we are joining
    @OneToMany(mappedBy = "parentPage", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 20)
    @OrderBy("title ASC")
    private List<Page> childrenPages = new ArrayList<>();

    /**
     * Lifecycle Callbacks
     */
    // Just before Insert
    @PrePersist
    protected void onCreate() {
        this.created = LocalDateTime.now();
        this.modified = LocalDateTime.now();
    }

    // Before any update calls
    @PreUpdate
    protected void onUpdate() {
        this.modified = LocalDateTime.now();
    }

    /**
     * Constructors
     * One for JPA/Hibernate which requires a no-argument constructor
     * The other to actually create a Java Page object/bean
     */
    public Page() {};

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

    public Notebook getNotebook() {
        return this.notebook;
    }
    public void setNotebook(Notebook newNotebook) {
        this.notebook = newNotebook;
    }

    public Page getParentPage() {
        return this.parentPage;
    }
    public void setParentPage(Page newParent) {
        this.parentPage = newParent;
    }

    public List<Page> getChildrenPages() {
        return this.childrenPages;
    }

    // Check if it is a Top-Level/Root page
    public boolean isRootPage() {
        return parentPage == null;
    }

    public LocalDateTime getModified() {
        return this.modified;
    }
    public LocalDateTime getCreated() {
        return this.created;
    }
}
