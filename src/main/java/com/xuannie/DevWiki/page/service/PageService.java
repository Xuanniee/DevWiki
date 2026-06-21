package com.xuannie.DevWiki.page.service;

import com.xuannie.DevWiki.notebook.model.Notebook;
import com.xuannie.DevWiki.notebook.repository.NotebookRepository;
import com.xuannie.DevWiki.page.model.Page;
import com.xuannie.DevWiki.page.repository.PageRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


/**
 * Contains the Business Logic for various Functionality for Pages in DevWiki
 *
 * @Service to indicate it is a Spring Bean and to indicate it contains biz logic
 */
@Service
@Transactional
public class PageService {
    // Reference to DB for Pages
    private final PageRepository pageRepository;
    private final NotebookRepository notebookRepository;
    private final MarkdownService markdownService;

    /**
     * Constructor that uses DI to inject a PageRepo after creating it first
     * @param pageRepository
     * @param notebookRepository
     */
    public PageService(
            PageRepository pageRepository,
            NotebookRepository notebookRepository,
            MarkdownService markdownService
    ) {
        this.pageRepository = pageRepository;
        this.notebookRepository = notebookRepository;
        this.markdownService = markdownService;
    }

    /**
     * Markdown Methods for rendering and searching Markdown
     */
    // 1. Renders a Page's MD content to HTML for display
    public String renderMarkdownContent(Page page) {
        // Retrieve the bodyContent and transalte to HTML
        return markdownService.toHtml(page.getBodyContent());
    }

    // 2. Searches for Pages that contain a search term in their title or content
    public List<Page> search(String searchTerm) {
        // Check if empty search term
        if (searchTerm == null || searchTerm.isBlank()) {
            // Return empty list
            return List.of();
        }

        // Otherwise, search for Pages with the term in their title or content (case-insensitive)
        return pageRepository
                .findByTitleContainingIgnoreCaseOrBodyContentContainingIgnoreCase(searchTerm, searchTerm);
    }

    /**
     * Page Methods including:
     * - Create a new page
     * - Update an existing page
     * - Delete an existing page
     * - Retrieve an individual page
     * - List all pages
     */
    @Transactional(readOnly = true)
    public List<Page> findAll() {
        return pageRepository.findAll();
    }

    // Every public method is Transactional by default, just narrowing the focus for this
    @Transactional(readOnly = true)
    public Page findById(Long pageId) {
        // Since findById returns an Optional<Page>
        return pageRepository.findById(pageId)
                .orElseThrow(() -> new RuntimeException("Page with ID " + pageId + " not found"));
    }

    public Page create(String title, String bodyContent, Long notebookId, Long parentPageId) {
        // Retrieve the Notebook and Parent Page this new page belongs to
        Notebook targetNotebook = notebookRepository.findById(notebookId)
                .orElseThrow(() -> new RuntimeException("Notebook " + notebookId + " not found"));

        // Create the new Page with the details
        Page newPage = new Page();
        newPage.setNotebook(targetNotebook);
        newPage.setTitle(title);
        newPage.setBodyContent(bodyContent);

        // Check if this newly created page is a nested page
        if (parentPageId != null) {
            // A Nested Page, Find the parent Page
            Page parentPage = findById(parentPageId);
            // Ensure that the Parent belongs to the same Notebook
            if (!parentPage.getNotebook().getId().equals(notebookId)) {
                // Not the same notebook, throw error
                throw new IllegalArgumentException("Parent page belongs to a totally different notebook. Page cannot" +
                        "be created");
            }

            // Else set parent
            newPage.setParentPage(parentPage);
        }

        return pageRepository.save(newPage);
    }

    // Update should only updating changed fields
    public Page update(Long pageId, String title, String bodyContent, Long parentPageId) {
        Page existingPage = findById(pageId);
        // Update the details instead of overwritting to prevent unnecessary updates like createdDate
        existingPage.setTitle(title);
        existingPage.setBodyContent(bodyContent);

        if (parentPageId == null) {
            // A root page
            existingPage.setParentPage(null);
        } else {
            // Prevent a page from becoming its own ancestor
            if (isAncestorOf(pageId, parentPageId)) {
                throw new IllegalArgumentException("Cannot set a descendant as parent as it would create a cycle.");
            }
            existingPage.setParentPage(findById(parentPageId));
        }

        return pageRepository.save(existingPage);
    }

    public void deleteById(Long pageId) {
        // Should check if the pageExist first
        pageRepository.deleteById(pageId);
    }

    /**
     * Methods for Nested Pages
     *
     * Are just read queries, so we can restrict them
     *
     * But where are the implementations actually implemented?
     */
    @Transactional(readOnly = true)
    public List<Page> findRootPagesByNotebook(Notebook notebook) {
        return pageRepository.findRootPagesByNotebook(notebook);
    }

    @Transactional(readOnly = true)
    public List<Page> findChildrenByParentPage(Page parentPage) {
        return pageRepository.findChildrenByParentPage(parentPage);
    }

    @Transactional(readOnly = true)
    public List<Page> findAllPagesByNotebook(Notebook notebook) {
        return pageRepository.findAllPagesByNotebook(notebook);
    }

    @Transactional(readOnly = true)
    public List<Page> findRootPagesWithChildren(@Param("notebookId") Long notebookId) {
        return pageRepository.findRootPagesWithChildren(notebookId);
    }

    // Walk up the ancestor chain to detect cycles before reparenting
    private boolean isAncestorOf(Long candidateAncestorId, Long startPageId) {
        Page currentPage = findById(startPageId);

        // Keep on traversing the parent as long as a parent page exist
        while (currentPage.getParentPage() != null) {
            if (currentPage.getParentPage().getId().equals(candidateAncestorId)) {
                // Current Page belongs to this ancestor
                return true;
            }
            // Move to parent
            currentPage = currentPage.getParentPage();
        }
        return false;
    }
}
