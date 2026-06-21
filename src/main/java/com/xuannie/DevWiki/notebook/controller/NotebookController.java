package com.xuannie.DevWiki.notebook.controller;

import com.xuannie.DevWiki.notebook.model.Notebook;
import com.xuannie.DevWiki.notebook.service.NotebookService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/notebooks")
public class NotebookController {
    private final NotebookService notebookService;

    public NotebookController(NotebookService notebookService) {
        this.notebookService = notebookService;
    }

    @GetMapping
    public String listNotebooks(Model model) {
        model.addAttribute("retrievedNotebooks", notebookService.findAll());
        return "notebooks/listpage";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("targetNotebook", new Notebook());
        return "notebooks/formpage";
    }

    @PostMapping
    public String create(@ModelAttribute Notebook notebook) {
        Notebook created = notebookService.create(notebook);
        return "redirect:/notebooks/" + created.getId() + "/pages";
    }

    // Just redirect — PageController handles the actual /pages route
    @GetMapping("/{notebookId}")
    public String view(@PathVariable Long notebookId) {
        return "redirect:/notebooks/" + notebookId + "/pages";
    }

    @GetMapping("/{notebookId}/edit")
    public String editForm(@PathVariable Long notebookId, Model model) {
        // Use the same attribute name "notebook" as newForm so formpage.html works for both
        model.addAttribute("targetNotebook", notebookService.findById(notebookId));
        return "notebooks/formpage";
    }

    @PostMapping("/{notebookId}/edit")
    public String update(@PathVariable Long notebookId, @ModelAttribute Notebook notebook) {
        notebookService.update(notebookId, notebook);
        return "redirect:/notebooks/" + notebookId + "/pages"; // was notebook.toString() — bug fixed
    }

    @PostMapping("/{notebookId}/delete") // was /{id}/delete — bug fixed
    public String delete(@PathVariable Long notebookId) {
        notebookService.delete(notebookId);
        return "redirect:/notebooks";
    }
}