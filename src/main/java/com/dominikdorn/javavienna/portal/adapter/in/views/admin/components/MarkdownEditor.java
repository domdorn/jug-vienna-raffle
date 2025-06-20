package com.dominikdorn.javavienna.portal.adapter.in.views.admin.components;

import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.data.value.ValueChangeMode;

/**
 * A simple markdown editor with preview functionality.
 * Meetup stores descriptions as markdown internally.
 */
public class MarkdownEditor extends CustomField<String> {
    
    private final TextArea editor = new TextArea();
    private final Div preview = new Div();
    private final Tabs tabs = new Tabs();
    private final Tab editTab = new Tab("Edit");
    private final Tab previewTab = new Tab("Preview");
    private final VerticalLayout content = new VerticalLayout();
    
    public MarkdownEditor() {
        this("");
    }
    
    public MarkdownEditor(String label) {
        setLabel(label);
        
        // Configure editor
        editor.setWidthFull();
        editor.setHeight("400px");
        editor.setPlaceholder("Enter description in Markdown format...\n\n" +
            "**Bold text**\n" +
            "*Italic text*\n" +
            "- Bullet points\n" +
            "[Link text](https://example.com)\n" +
            "## Heading");
        editor.setValueChangeMode(ValueChangeMode.LAZY);
        editor.addValueChangeListener(e -> updateValue());
        
        // Configure preview
        preview.setWidthFull();
        preview.setHeight("400px");
        preview.getStyle().set("border", "1px solid var(--lumo-contrast-20pct)");
        preview.getStyle().set("border-radius", "var(--lumo-border-radius-m)");
        preview.getStyle().set("padding", "var(--lumo-space-m)");
        preview.getStyle().set("background-color", "var(--lumo-base-color)");
        preview.getStyle().set("overflow-y", "auto");
        
        // Configure tabs
        tabs.add(editTab, previewTab);
        tabs.addSelectedChangeListener(e -> {
            content.removeAll();
            if (e.getSelectedTab() == editTab) {
                content.add(editor);
            } else {
                updatePreview();
                content.add(preview);
            }
        });
        
        // Layout
        content.setPadding(false);
        content.add(editor);
        
        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.add(tabs, content);
        
        add(layout);
        
        // Add help text
        HorizontalLayout helpLayout = new HorizontalLayout();
        helpLayout.setWidthFull();
        helpLayout.setSpacing(true);
        helpLayout.getStyle().set("font-size", "var(--lumo-font-size-s)");
        helpLayout.getStyle().set("color", "var(--lumo-secondary-text-color)");
        
        Div markdownHelp = new Div();
        markdownHelp.add(new H4("Markdown Syntax:"));
        markdownHelp.add(new Html("<div>" +
            "<code>**bold**</code> → <strong>bold</strong><br>" +
            "<code>*italic*</code> → <em>italic</em><br>" +
            "<code>[link](url)</code> → <a href='#'>link</a><br>" +
            "<code>## Heading</code> → <strong>Heading</strong><br>" +
            "<code>- item</code> → • item" +
            "</div>"));
        
        helpLayout.add(markdownHelp);
        layout.add(helpLayout);
    }
    
    @Override
    protected String generateModelValue() {
        return editor.getValue();
    }
    
    @Override
    protected void setPresentationValue(String value) {
        editor.setValue(value != null ? value : "");
        updatePreview();
    }
    
    private void updatePreview() {
        String markdown = editor.getValue();
        String html = convertMarkdownToHtml(markdown);
        preview.removeAll();
        preview.add(new Html("<div>" + html + "</div>"));
    }
    
    /**
     * Simple markdown to HTML converter.
     * Supports basic formatting that Meetup commonly uses.
     */
    private String convertMarkdownToHtml(String markdown) {
        if (markdown == null || markdown.isEmpty()) {
            return "<p style='color: var(--lumo-secondary-text-color);'>No content</p>";
        }
        
        // Escape HTML
        String html = markdown
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;");
        
        // Convert line breaks
        html = html.replace("\n\n", "</p><p>");
        html = "<p>" + html + "</p>";
        
        // Headers
        html = html.replaceAll("(?m)^### (.+)$", "<h3>$1</h3>");
        html = html.replaceAll("(?m)^## (.+)$", "<h2>$1</h2>");
        html = html.replaceAll("(?m)^# (.+)$", "<h1>$1</h1>");
        
        // Bold and italic
        html = html.replaceAll("\\*\\*(.+?)\\*\\*", "<strong>$1</strong>");
        html = html.replaceAll("\\*(.+?)\\*", "<em>$1</em>");
        html = html.replaceAll("__(.+?)__", "<strong>$1</strong>");
        html = html.replaceAll("_(.+?)_", "<em>$1</em>");
        
        // Links
        html = html.replaceAll("\\[([^\\]]+)\\]\\(([^\\)]+)\\)", "<a href=\"$2\" target=\"_blank\">$1</a>");
        
        // Lists
        html = html.replaceAll("(?m)^\\* (.+)$", "<li>$1</li>");
        html = html.replaceAll("(?m)^- (.+)$", "<li>$1</li>");
        html = html.replaceAll("(?m)^\\d+\\. (.+)$", "<li>$1</li>");
        html = html.replaceAll("(<li>.*</li>\\s*)+", "<ul>$0</ul>");
        
        // Code blocks
        html = html.replaceAll("`([^`]+)`", "<code>$1</code>");
        
        // Line breaks
        html = html.replace("\n", "<br>");
        
        // Clean up empty paragraphs
        html = html.replaceAll("<p>\\s*</p>", "");
        html = html.replaceAll("<p><br>", "<p>");
        html = html.replaceAll("<br></p>", "</p>");
        
        return html;
    }
    
    public void setHeight(String height) {
        editor.setHeight(height);
        preview.setHeight(height);
    }
}