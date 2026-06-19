package com.xuannie.DevWiki.page.model;

/**
 * DTO version of Page to allow the DB to create Pages as Page() is protected
 */
public class PageForm {
    private String title;
    private String bodyContent;

    // public no-arg constructor — Thymeleaf needs this
    public PageForm() {}

    // Setters and Getters
    public String getTitle() {
        return this.title;
    }

    public String setTitle(String newTitle) {
        return this.title = newTitle;
    }

    public String getBodyContent() {
        return this.bodyContent;
    }

    public String setBodyContent(String newBodyContent) {
        return this.bodyContent = newBodyContent;
    }
}
