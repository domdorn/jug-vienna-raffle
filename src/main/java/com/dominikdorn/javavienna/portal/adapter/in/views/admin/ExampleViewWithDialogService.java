package com.dominikdorn.javavienna.portal.adapter.in.views.admin;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Example of how to use DialogService in a view.
 * Instead of injecting many use cases, the view only needs DialogService.
 */
public class ExampleViewWithDialogService extends VerticalLayout {
    
    private final DialogService dialogService;
    
    @Autowired
    public ExampleViewWithDialogService(DialogService dialogService) {
        this.dialogService = dialogService;
        
        // Create a button that opens a talk dialog
        Button openTalkDialogButton = new Button("Create Talk", e -> openTalkDialog());
        add(openTalkDialogButton);
    }
    
    private void openTalkDialog() {
        // Use DialogService to create the dialog - no need to inject all use cases
        var dialog = dialogService.createTalkDialog(
            null, // new talk
            "Event description",
            this::saveTalk
        );
        dialog.open();
    }
    
    private void saveTalk(TalkRecord talk) {
        // Handle saving the talk
        // The dialog has all its dependencies injected by Spring
    }
}