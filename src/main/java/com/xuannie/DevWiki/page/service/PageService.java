package com.xuannie.DevWiki.page.service;

import com.xuannie.DevWiki.page.model.Page;
import com.xuannie.DevWiki.page.repository.PageRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Contains the Business Logic for various Functionality for Pages in DevWiki
 *
 * @Service to indicate it is a Spring Bean and to indicate it contains biz logic
 */
@Service
public class PageService {
    // Reference to DB for Pages
    private final PageRepository pageRepository;

    /**
     * Constructor that uses DI to inject a PageRepo after creating it first
     * @param pageRepository
     */
    public PageService(PageRepository pageRepository) {
        this.pageRepository = pageRepository;
    }

    /**
     * Page Methods including:
     * - Create a new page
     * - Update an existing page
     * - Delete an existing page
     * - Retrieve an individual page
     * - List all pages
     */
    public List<Page> findAll() {
        return pageRepository.findAll();
    }

    public Page findById(Long pageId) {
        // Since findById returns an Optional<Page>
        return pageRepository.findById(pageId)
                .orElseThrow(() -> new RuntimeException("Page with ID " + pageId + " not found"));
    }

    public Page create(Page page) {
        return pageRepository.save(page);
    }

    public Page update(Long pageId, Page updatedPage) {
        Page existingPage = findById(pageId);
        // Update the details instead of overwritting to prevent unnecessary updates like createdDate
        existingPage.setTitle(updatedPage.getTitle());
        existingPage.setBodyContent(updatedPage.getBodyContent());

        return pageRepository.save(existingPage);
    }

    public void deleteById(Long pageId) {
        // Should check if the pageExist first
        pageRepository.deleteById(pageId);
        return;
    }
}
