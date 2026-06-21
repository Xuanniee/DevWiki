package com.xuannie.DevWiki.notebook.model;

import com.xuannie.DevWiki.page.model.Page;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "notebooks")
public class Notebook {
    // Attributes
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    // URL Friendly Identifier e.g. networking or algorithms
    // Needs to be unique
    @Column(unique = true, nullable = false)
    private String slug;
    private String description;
    // Cascade Deletion so that deletion of a notebook will delete all the Pages in it as well
    @OneToMany(mappedBy = "notebook", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<Page> notebookPages = new ArrayList<>();

    /**
     * Constructor and Setters/Getters
     */
    public Notebook() {}
    public Notebook(String name, String description, String slug) {
        this.name = name;
        this.description = description;
        this.slug = slug;
    }

    public Long getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }
    public void setName(String newName) {
        this.name = newName;
        return;
    }

    public String getDescription() {
        return this.description;
    }
    public void setDescription(String newDescription) {
        this.description = newDescription;
        return;
    }

    public String getSlug() {
        return this.slug;
    }
    public void setSlug(String newSlug) {
        this.slug = newSlug;
        return;
    }

    public List<Page> getNotebookPages() {
        return this.notebookPages;
    }
}
