package context;

import burp.api.montoya.MontoyaApi;
import burp.api.montoya.core.Range;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.ui.contextmenu.ContextMenuEvent;
import burp.api.montoya.ui.contextmenu.ContextMenuItemsProvider;
import burp.api.montoya.ui.contextmenu.MessageEditorHttpRequestResponse;
import ui.GrepXtractTab;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GrepXtractContextMenu implements ContextMenuItemsProvider {
    private final MontoyaApi api;
    private final GrepXtractTab mainTab;

    public GrepXtractContextMenu(MontoyaApi api, GrepXtractTab mainTab) {
        this.api = api;
        this.mainTab = mainTab;
    }

    @Override
    public List<Component> provideMenuItems(ContextMenuEvent event) {
        List<Component> menuItems = new ArrayList<>();

        // Only show menu item if there's a message editor with request/response
        if (event.messageEditorRequestResponse().isEmpty()) {
            return menuItems;
        }

        JMenuItem sendToGrepXtract = new JMenuItem("Send to GrepXtract");
        sendToGrepXtract.addActionListener(e -> {
            event.messageEditorRequestResponse().ifPresent(editor -> {
                String textToSend;

                // Check if there's a selection
                if (editor.selectionOffsets().isPresent()) {
                    textToSend = getSelectedText(editor);
                    if (textToSend != null && !textToSend.isEmpty()) {
                        mainTab.addSearchFromContextMenu(textToSend);
                        api.logging().logToOutput("Sent selected text to GrepXtract: " + textToSend.length() + " characters");
                    }
                } else {
                    // No selection - send full message based on context
                    textToSend = getFullText(editor);
                    if (textToSend != null && !textToSend.isEmpty()) {
                        mainTab.addSearchFromContextMenu(textToSend);
                        api.logging().logToOutput("Sent message to GrepXtract: " + textToSend.length() + " characters");
                    }
                }
            });
        });

        menuItems.add(sendToGrepXtract);
        return menuItems;
    }

    private String getSelectedText(MessageEditorHttpRequestResponse editor) {
        if (editor.selectionOffsets().isEmpty()) {
            return "";
        }

        Range range = editor.selectionOffsets().get();
        int start = range.startIndexInclusive();
        int end = range.endIndexExclusive();

        // Get the content based on selection context
        byte[] content;
        MessageEditorHttpRequestResponse.SelectionContext context = editor.selectionContext();

        HttpRequestResponse requestResponse = editor.requestResponse();

        if (context == MessageEditorHttpRequestResponse.SelectionContext.REQUEST) {
            content = requestResponse.request().toByteArray().getBytes();
        } else {
            // Response context
            if (requestResponse.response() != null) {
                content = requestResponse.response().toByteArray().getBytes();
            } else {
                return "";
            }
        }

        // Extract selected bytes
        if (start >= 0 && end <= content.length && start < end) {
            byte[] selectedBytes = new byte[end - start];
            System.arraycopy(content, start, selectedBytes, 0, end - start);
            return new String(selectedBytes);
        }

        return "";
    }

    private String getFullText(MessageEditorHttpRequestResponse editor) {
        MessageEditorHttpRequestResponse.SelectionContext context = editor.selectionContext();
        HttpRequestResponse requestResponse = editor.requestResponse();

        if (context == MessageEditorHttpRequestResponse.SelectionContext.REQUEST) {
            return requestResponse.request().toString();
        } else {
            // Response context
            if (requestResponse.response() != null) {
                return requestResponse.response().toString();
            }
        }

        return "";
    }
}
