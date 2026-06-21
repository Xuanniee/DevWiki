package com.xuannie.DevWiki.page.controller;

import com.xuannie.DevWiki.notebook.model.Notebook;
import com.xuannie.DevWiki.notebook.repository.NotebookRepository;
import com.xuannie.DevWiki.notebook.service.NotebookService;
import com.xuannie.DevWiki.page.model.Page;
import com.xuannie.DevWiki.page.model.PageForm;
import com.xuannie.DevWiki.page.service.PageService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Receives HTTP requests for Pages and sends View Names so they know which pages to render
 * Different from RestController which return JSON responses
 */
@Controller
@RequestMapping("/notebooks/{notebookId}/pages")
public class PageController {
    private final PageService pageService;
    private final NotebookService notebookService;

    // DI Constructor, ensures PageService is created first
    public PageController(PageService pageService, NotebookService notebookService) {
        this.notebookService = notebookService;
        this.pageService = pageService;
    }

    /**
     * Helpers
     */
    // Places sidebar data into the model for every view
    private void addSidebarData(Model model, Long notebookId) {
        model.addAttribute("sidebarNotebooks", notebookService.findAll());
        model.addAttribute("sidebarRootPages", pageService.findRootPagesWithChildren(notebookId));
    }

    /**
     * Markdown Endpoints for Search
     */
    @GetMapping("/search")
    public String search(
            @RequestParam(required = false) String searchQuery,
            Model model
    ) {
        List<Page> searchResults = pageService.search(searchQuery);
        model.addAttribute("searchQuery", searchQuery);
        model.addAttribute("searchResults", searchResults);
        return "pages/search-results";
    }

    /**
     * RESTful Endpoints
     *
     * Model is how Spring passes data to the Thymeleaf Template
     * @GetMapping just needs whatever after /pages since applies to all
     */
    @GetMapping
    public String listAllPages(@PathVariable Long notebookId ,Model model) {
        // Retrieve the Target Notebook
        Notebook targetNotebook = notebookService.findById(notebookId);

        // Save that data to the Model
        model.addAttribute("targetNotebook", targetNotebook);
        addSidebarData(model, notebookId);
        return "pages/listpage";
    }

    @GetMapping("/{pageId}")
    public String viewPage(
            @PathVariable Long notebookId,
            @PathVariable Long pageId,
            Model model
    ) {
        // Retrieve Target Page to add the data to the model
        Page targetPage = pageService.findById(pageId);
        model.addAttribute("targetPage", targetPage);
        model.addAttribute("targetNotebook", targetPage.getNotebook());
        // Add Markdown content that needs to be rendered to HTML
        model.addAttribute("markdownContent", pageService.renderMarkdownContent(targetPage));

        // Fill individual data
        addSidebarData(model, notebookId);
        return "pages/viewpage";
    }

    /**
     *
     * @param notebookId
     * @param parentPageId the parent Page this is nested under
     * @param model
     * @return
     */
    @GetMapping("/new")
    public String newForm(
            @PathVariable Long notebookId,
            @RequestParam(required = false) Long parentPageId,
            Model model
    ) {
        // Retrieve notebook and all pages under that notebook
        Notebook targetNotebook = notebookService.findById(notebookId);
        List<Page> allPages = targetNotebook.getNotebookPages();

        model.addAttribute("targetNotebook", targetNotebook);
        model.addAttribute("targetAllPages", allPages);
        model.addAttribute("selectedParentPageId", parentPageId);
        addSidebarData(model, notebookId);
//        model.addAttribute("editId", null);
        return "pages/formpage";
    }

    // Why is there a redirefct
    @PostMapping
    public String create(
            @PathVariable Long notebookId,
            @RequestParam String title,
            @RequestParam(required = false) String contentBody,
            @RequestParam(required = false) Long parentPageId
    ) {
        // Create a new Page
        Page createdPage = pageService.create(title, contentBody, notebookId, parentPageId);
        // Redirect to the newly created page
        return "redirect:/notebooks/" + notebookId + "/pages/" + createdPage.getId();
    }

    @GetMapping("/{pageId}/edit")
    public String editForm(
            @PathVariable Long pageId,
            @PathVariable Long notebookId,
            Model model
    ) {
        Page targetPage = pageService.findById(pageId);
        Notebook targetNotebook = notebookService.findById(notebookId);
        List<Page> targetAllPages = targetNotebook.getNotebookPages();

        // Remove the current page from Parent options as cannot be own parent
        targetAllPages.removeIf(page -> page.getId().equals(pageId));

        // Save data to Model
        model.addAttribute("targetPage", targetPage);
        model.addAttribute("targetNotebook", targetNotebook);
        model.addAttribute("targetAllPages", targetAllPages);
        addSidebarData(model, notebookId);

        return "pages/formpage";
    }

    @PostMapping("/{pageId}")
    public String update(
            @PathVariable Long notebookId,
            @PathVariable Long pageId,
            @RequestParam String title,
            @RequestParam(required = false) String bodyContent,
            @RequestParam(required = false) Long parentPageId
    ) {
        // Update the page with arguments if passed
        pageService.update(pageId, title, bodyContent, parentPageId);
        return "redirect:/notebooks/" + notebookId + "/pages/" + pageId;
    }

    @PostMapping("/{pageId}/delete")
    public String delete(
            @PathVariable Long pageId,
            @PathVariable Long notebookId
    ) {
        pageService.deleteById(pageId);
        return "redirect:/notebooks/" + notebookId + "/pages";
    }
}
