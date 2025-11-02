package ui;

import burp.api.montoya.MontoyaApi;
import core.MatchResult;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.util.List;

public class ResultsPanel extends JPanel {
    private final MontoyaApi api;
    private JTable resultsTable;
    private DefaultTableModel tableModel;
    private JLabel countLabel;

    private static final String[] COLUMN_NAMES = {"URL", "Location", "Match", "Context"};

    public ResultsPanel(MontoyaApi api) {
        this.api = api;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top panel: Count and actions
        JPanel topPanel = new JPanel(new BorderLayout());

        countLabel = new JLabel("No results");
        countLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JButton clearButton = new JButton("Clear Results");
        clearButton.addActionListener(e -> clearResults());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(clearButton);

        topPanel.add(countLabel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);

        // Create table
        tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        resultsTable = new JTable(tableModel);
        resultsTable.setAutoCreateRowSorter(true);
        resultsTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        resultsTable.setFont(new Font("Monospaced", Font.PLAIN, 11));

        // Set column widths
        TableColumnModel columnModel = resultsTable.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(300); // URL
        columnModel.getColumn(1).setPreferredWidth(120); // Location
        columnModel.getColumn(2).setPreferredWidth(200); // Match
        columnModel.getColumn(3).setPreferredWidth(400); // Context

        JScrollPane scrollPane = new JScrollPane(resultsTable);

        // Add components
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Apply Burp theme
        api.userInterface().applyThemeToComponent(this);
    }

    public void setResults(List<MatchResult> results) {
        clearResults();

        for (MatchResult result : results) {
            tableModel.addRow(new Object[]{
                    result.getUrl(),
                    result.getLocation(),
                    result.getMatchedText(),
                    result.getContext()
            });
        }

        updateCountLabel(results.size());
    }

    public void clearResults() {
        tableModel.setRowCount(0);
        updateCountLabel(0);
    }

    private void updateCountLabel(int count) {
        if (count == 0) {
            countLabel.setText("No results");
        } else if (count == 1) {
            countLabel.setText("1 match found");
        } else {
            countLabel.setText(count + " matches found");
        }
    }

    public List<MatchResult> getResults() {
        // Convert table data back to MatchResult objects
        java.util.List<MatchResult> results = new java.util.ArrayList<>();

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String url = (String) tableModel.getValueAt(i, 0);
            String location = (String) tableModel.getValueAt(i, 1);
            String match = (String) tableModel.getValueAt(i, 2);
            String context = (String) tableModel.getValueAt(i, 3);

            results.add(new MatchResult(url, location, match, context, 0, 0));
        }

        return results;
    }

    public boolean hasResults() {
        return tableModel.getRowCount() > 0;
    }

    public int getResultCount() {
        return tableModel.getRowCount();
    }
}
