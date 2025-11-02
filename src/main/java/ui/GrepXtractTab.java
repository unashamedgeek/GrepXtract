package ui;

import burp.api.montoya.MontoyaApi;
import core.MatchResult;
import core.RegexMatcher;
import core.SearchOptions;
import export.ExportManager;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class GrepXtractTab extends JPanel {
    private final MontoyaApi api;
    private final RegexMatcher matcher;
    private final ExportManager exportManager;

    private PatternPanel patternPanel;
    private OptionsPanel optionsPanel;
    private ResultsPanel resultsPanel;

    private SwingWorker<List<MatchResult>, Void> currentSearchWorker;

    public GrepXtractTab(MontoyaApi api) {
        this.api = api;
        this.matcher = new RegexMatcher(api);
        this.exportManager = new ExportManager(api);
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        // Create UI panels
        patternPanel = new PatternPanel(api, matcher);
        optionsPanel = new OptionsPanel(api);
        resultsPanel = new ResultsPanel(api);

        // Create split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setTopComponent(createTopPanel());
        splitPane.setBottomComponent(resultsPanel);
        splitPane.setDividerLocation(450);
        splitPane.setResizeWeight(0.4);

        add(splitPane, BorderLayout.CENTER);

        // Wire up event handlers
        optionsPanel.getSearchButton().addActionListener(e -> performSearch());
        optionsPanel.getExportButton().addActionListener(e -> exportResults());

        // Apply Burp theme
        api.userInterface().applyThemeToComponent(this);
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));

        // Create split pane for pattern and options
        JSplitPane topSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        topSplitPane.setLeftComponent(patternPanel);
        topSplitPane.setRightComponent(optionsPanel);
        topSplitPane.setDividerLocation(600);
        topSplitPane.setResizeWeight(0.6);

        topPanel.add(topSplitPane, BorderLayout.CENTER);

        return topPanel;
    }

    private void performSearch() {
        String pattern = patternPanel.getPattern();

        if (pattern.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a regex pattern first.",
                    "No Pattern",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!matcher.isValidPattern(pattern)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid regex pattern. Please fix the pattern first.",
                    "Invalid Pattern",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // Get search options
        SearchOptions options = optionsPanel.getSearchOptions();
        options.setRegexPattern(pattern);
        options.setCaseSensitive(patternPanel.isCaseSensitive());

        // Validate search options - at least one location must be selected
        if (!options.isSearchRequestHeaders() && !options.isSearchRequestBody() &&
            !options.isSearchResponseHeaders() && !options.isSearchResponseBody()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select at least one search location.",
                    "No Search Location",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Cancel any existing search
        if (currentSearchWorker != null && !currentSearchWorker.isDone()) {
            currentSearchWorker.cancel(true);
        }

        // Clear previous results
        resultsPanel.clearResults();
        optionsPanel.setSearching(true);
        optionsPanel.setExportButtonEnabled(false);

        api.logging().logToOutput("Starting search with pattern: " + pattern);

        // Perform search in background thread
        currentSearchWorker = new SwingWorker<List<MatchResult>, Void>() {
            @Override
            protected List<MatchResult> doInBackground() throws Exception {
                return matcher.searchProxyHistory(options);
            }

            @Override
            protected void done() {
                try {
                    if (!isCancelled()) {
                        List<MatchResult> results = get();
                        resultsPanel.setResults(results);
                        optionsPanel.setStatus(results.size() + " match(es) found");
                        optionsPanel.setExportButtonEnabled(results.size() > 0);

                        api.logging().logToOutput("Search completed: " + results.size() + " matches found");
                    }
                } catch (Exception e) {
                    api.logging().logToError("Search failed: " + e.getMessage());
                    JOptionPane.showMessageDialog(
                            GrepXtractTab.this,
                            "Search failed: " + e.getMessage(),
                            "Search Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                } finally {
                    optionsPanel.setSearching(false);
                }
            }
        };

        currentSearchWorker.execute();
    }

    private void exportResults() {
        if (!resultsPanel.hasResults()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No results to export.",
                    "No Results",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        List<MatchResult> results = resultsPanel.getResults();
        Frame parentFrame = api.userInterface().swingUtils().suiteFrame();

        exportManager.showExportDialog(results, parentFrame);
    }

    public void addSearchFromContextMenu(String text) {
        patternPanel.setTestText(text);
    }

    /**
     * Clean shutdown - cancel any running searches
     */
    public void cleanup() {
        if (currentSearchWorker != null && !currentSearchWorker.isDone()) {
            currentSearchWorker.cancel(true);
        }
    }
}
