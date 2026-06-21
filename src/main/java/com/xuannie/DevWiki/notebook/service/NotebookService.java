package com.xuannie.DevWiki.notebook.service;

import com.xuannie.DevWiki.notebook.model.Notebook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import com.xuannie.DevWiki.notebook.repository.NotebookRepository;
import com.xuannie.DevWiki.page.model.Page;

/**
 * Spring Boot always scans for @Service, @Repository, and @Controller first
 *
 * @Transactional at the class level is a default: every public method in this class runs inside a database transaction,
 * unless the method overrides it
 */
@Service
@Transactional
public class NotebookService {
    private final NotebookRepository notebookRepository;

    // DI Constructor
    public NotebookService(NotebookRepository notebookRepository) {
        this.notebookRepository = notebookRepository;
    }

    @Transactional(readOnly = true)
    public List<Notebook> findAll() {
        return notebookRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Notebook findById(Long notebookId) {
        return notebookRepository.findById(notebookId)
                .orElseThrow(() -> new IllegalArgumentException("Notebook " + notebookId + " does not exist as it is not found."));
    }

    @Transactional(readOnly = true)
    public Notebook findBySlug(String slug) {
        return notebookRepository.findBySlug(slug)
                .orElseThrow(() -> new IllegalArgumentException("Notebook with Slug " + slug + " does not exist as it is not found."));
    }

    public Notebook create(Notebook notebook) {
        notebook.setSlug(generateUniqueSlug(notebook.getName()));
        return notebookRepository.save(notebook);
    }

    public Notebook update(Long notebookId, Notebook newNotebook) {
        // Retrieve Target Notebook
        Notebook targetNotebook = findById(notebookId);

        // Update relevant fields only
        targetNotebook.setName(newNotebook.getName());
        targetNotebook.setDescription(newNotebook.getDescription());

        // Slugs are immutable to avoid breaking URLs
        return notebookRepository.save(targetNotebook);
    }

    public void delete(Long notebookId) {
        notebookRepository.deleteById(notebookId);
        return;
    }

    /**
     * Functions to create a unique Slug
     */
    private static final Pattern NON_LATIN = Pattern.compile("[^\\w-]");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    public String toSlug(String input) {
        // Normalise to a Slug
        String normalisedString = Normalizer.normalize(input, Normalizer.Form.NFD);
        return NON_LATIN
                .matcher(WHITESPACE.matcher(normalisedString.toLowerCase(Locale.ENGLISH)).replaceAll("-"))
                .replaceAll("");
    }

    // Translates the name of the notebook into some unique slug, without duplicates
    public String generateUniqueSlug(String notebookName) {
        // Normalise the Notebook name to some slug format
        String baseSlug = toSlug(notebookName);
        // Check if the slug exists
        if (!notebookRepository.existsBySlug(baseSlug)) {
            // Unique, thus can return
            return baseSlug;
        }

        // Dup exists, needs to make it unique
        int i = 2;
        while (notebookRepository.existsBySlug(baseSlug + i)) {
            i += 1;
        }
        return baseSlug + i;
    }
}
