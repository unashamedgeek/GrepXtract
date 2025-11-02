package ui;

import burp.api.montoya.MontoyaApi;
import core.SearchOptions;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;

public class OptionsPanel extends JPanel {
    private final MontoyaApi api;

    private JCheckBox searchRequestHeadersCheckbox;
    private JCheckBox searchRequestBodyCheckbox;
    private JCheckBox searchResponseHeadersCheckbox;
    private JCheckBox searchResponseBodyCheckbox;
    private JCheckBox inScopeOnlyCheckbox;

    private JButton searchButton;
    private JButton exportButton;
    private JLabel statusLabel;

    public OptionsPanel(MontoyaApi api) {
        this.api = api;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Left panel: Search options
        JPanel optionsPanel = new JPanel();
        optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));

        // Search location panel
        JPanel locationPanel = new JPanel();
        locationPanel.setLayout(new BoxLayout(locationPanel, BoxLayout.Y_AXIS));
        locationPanel.setBorder(new TitledBorder("Search Locations"));

        searchRequestHeadersCheckbox = new JCheckBox("Request Headers", true);
        searchRequestBodyCheckbox = new JCheckBox("Request Body", true);
        searchResponseHeadersCheckbox = new JCheckBox("Response Headers", true);
        searchResponseBodyCheckbox = new JCheckBox("Response Body", true);

        locationPanel.add(searchRequestHeadersCheckbox);
        locationPanel.add(searchRequestBodyCheckbox);
        locationPanel.add(searchResponseHeadersCheckbox);
        locationPanel.add(searchResponseBodyCheckbox);

        // Scope panel
        JPanel scopePanel = new JPanel();
        scopePanel.setLayout(new BoxLayout(scopePanel, BoxLayout.Y_AXIS));
        scopePanel.setBorder(new TitledBorder("Scope"));

        inScopeOnlyCheckbox = new JCheckBox("In-scope items only", false);

        scopePanel.add(inScopeOnlyCheckbox);

        optionsPanel.add(locationPanel);
        optionsPanel.add(Box.createVerticalStrut(10));
        optionsPanel.add(scopePanel);

        // Right panel: Action buttons
        JPanel actionPanel = new JPanel();
        actionPanel.setLayout(new BoxLayout(actionPanel, BoxLayout.Y_AXIS));

        searchButton = new JButton("Search Proxy History");
        searchButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        exportButton = new JButton("Export Results");
        exportButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        exportButton.setEnabled(false);

        statusLabel = new JLabel(" ");
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        actionPanel.add(searchButton);
        actionPanel.add(Box.createVerticalStrut(10));
        actionPanel.add(exportButton);
        actionPanel.add(Box.createVerticalStrut(20));
        actionPanel.add(statusLabel);
        actionPanel.add(Box.createVerticalGlue());

        // Main layout
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        centerPanel.add(optionsPanel);
        centerPanel.add(actionPanel);

        add(centerPanel, BorderLayout.WEST);

        // Apply Burp theme
        api.userInterface().applyThemeToComponent(this);
    }

    public SearchOptions getSearchOptions() {
        SearchOptions options = new SearchOptions();

        options.setSearchRequestHeaders(searchRequestHeadersCheckbox.isSelected());
        options.setSearchRequestBody(searchRequestBodyCheckbox.isSelected());
        options.setSearchResponseHeaders(searchResponseHeadersCheckbox.isSelected());
        options.setSearchResponseBody(searchResponseBodyCheckbox.isSelected());

        options.setInScopeOnly(inScopeOnlyCheckbox.isSelected());

        return options;
    }

    public JButton getSearchButton() {
        return searchButton;
    }

    public JButton getExportButton() {
        return exportButton;
    }

    public void setExportButtonEnabled(boolean enabled) {
        exportButton.setEnabled(enabled);
    }

    public void setStatus(String status) {
        statusLabel.setText(status);
    }

    public void setSearching(boolean searching) {
        searchButton.setEnabled(!searching);
        if (searching) {
            statusLabel.setText("Searching...");
        }
    }
}
