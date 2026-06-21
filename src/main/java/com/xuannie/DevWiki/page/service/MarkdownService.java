package com.xuannie.DevWiki.page.service;

import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.springframework.stereotype.Service;
import org.commonmark.renderer.html.HtmlRenderer;

import java.util.List;


@Service
public class MarkdownService {
    //
    private final Parser htmlParser;
    private final HtmlRenderer htmlRenderer;

    // Public Constructor
    public MarkdownService() {
        // CommonMark's core parser only understands the original Markdown spec — headings, bold,
        // lists, links, fenced code blocks. It does not understand GitHub-style pipe tables
        // (| a | b |) out of the box. TablesExtension is a plugin that teaches the parser and
        // renderer that extra syntax.
        List<TablesExtension> extensions = List.of((TablesExtension) TablesExtension.create());

        // Construct MD parser and renderer personally
        this.htmlParser = Parser.builder().extensions(extensions).build();;
        this.htmlRenderer = HtmlRenderer.builder().extensions(extensions).build();
    }

    /**
     * Converts raw Markdown source into sanitized-by-construction HTML.
     * (CommonMark only emits tags from the spec it parses, so this is
     * already safer than naive string concatenation — but if you ever
     * accept Markdown from anyone other than yourself, run the output
     * through an HTML sanitizer like OWASP Java HTML Sanitizer too.)
     */
    public String toHtml(String markdownSource) {
        // Check if user provided a string
        if (markdownSource == null) {
            return "";
        }

        // Parse and Render the Markdown
        Node document = htmlParser.parse(markdownSource);
        return htmlRenderer.render(document);
    }
}
