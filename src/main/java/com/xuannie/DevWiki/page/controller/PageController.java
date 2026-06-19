package com.xuannie.DevWiki.page.controller;

import com.xuannie.DevWiki.page.model.Page;
import com.xuannie.DevWiki.page.model.PageForm;
import com.xuannie.DevWiki.page.service.PageService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Receives HTTP requests for Pages and sends View Names so they know which pages to render
 * Different from RestController which return JSON responses
 */
@Controller
@RequestMapping("/pages")
public class PageController {
    private final PageService pageService;

    // DI Constructor, ensures PageService is created first
    public PageController(PageService pageService) {
        this.pageService = pageService;
    }

    /**
     * RESTful Methods
     *
     * Model is how Spring passes data to the Thymeleaf Template
     * @GetMapping just needs whatever after /pages since applies to all
     */
    @GetMapping
    public String listAllPages(Model model) {
        // Results of all pages is placed under the key "pages"
        model.addAttribute("pages", pageService.findAll());
        return "pages/listpage";
    }

    @GetMapping("/{pageId}")
    public String viewPage(@PathVariable Long pageId, Model model) {
        // Store res in the key "page"
        model.addAttribute("page", pageService.findById(pageId));
        return "pages/viewpage";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("pageForm", new PageForm());
        // Since PageForm does not have an ID, we need to differentiate between new page and edit
        model.addAttribute("editId", null);
        return "pages/formpage";
    }

    // Why is there a redirefct
    @PostMapping
    public String create(@ModelAttribute Page page) {
        pageService.create(page);
        return "redirect:/";
    }

    @GetMapping("/{pageId}/edit")
    public String editForm(@PathVariable Long pageId, Model model) {
        // Find the existing page to edit first
        Page existingPage = pageService.findById(pageId);
        PageForm editingPage = new PageForm();

        // Populate the fields with the existing details
        editingPage.setTitle(existingPage.getTitle());
        editingPage.setBodyContent(existingPage.getBodyContent());

        // Add the details to the model to pass data
        model.addAttribute("pageForm", editingPage);
        model.addAttribute("editId", pageId);
        return "pages/formpage";
    }

    @PostMapping("/{pageId}")
    public String update(@PathVariable Long pageId, @ModelAttribute Page page) {
        // Where did this page come from?
        pageService.update(pageId, page);
        return "redirect:/pages/" + pageId;
    }

    @PostMapping("/{pageId}/delete")
    public String delete(@PathVariable Long pageId) {
        pageService.deleteById(pageId);
        return "redirect:/pages";
    }
}
