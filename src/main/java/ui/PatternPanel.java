package ui;

import burp.api.montoya.MontoyaApi;
import core.RegexMatcher;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.List;

public class PatternPanel extends JPanel {
    private final MontoyaApi api;
    private final RegexMatcher matcher;

    private JTextField patternField;
    private JTextArea testTextArea;
    private JTextArea testResultsArea;
    private JCheckBox caseSensitiveCheckbox;
    private JLabel validationLabel;

    public PatternPanel(MontoyaApi api, RegexMatcher matcher) {
        this.api = api;
        this.matcher = matcher;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top panel: Pattern input
        JPanel patternInputPanel = new JPanel(new BorderLayout(5, 5));
        patternInputPanel.setBorder(new TitledBorder("Regex Pattern"));

        JPanel patternFieldPanel = new JPanel(new BorderLayout(5, 5));
        patternField = new JTextField();
        patternField.setFont(new Font("Monospaced", Font.PLAIN, 12));
        patternField.addActionListener(e -> validatePattern());
        patternFieldPanel.add(new JLabel("Pattern:"), BorderLayout.WEST);
        patternFieldPanel.add(patternField, BorderLayout.CENTER);

        caseSensitiveCheckbox = new JCheckBox("Case Sensitive");
        caseSensitiveCheckbox.addActionListener(e -> validatePattern());

        JPanel optionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        optionsPanel.add(caseSensitiveCheckbox);

        validationLabel = new JLabel(" ");
        validationLabel.setForeground(Color.RED);

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.add(patternFieldPanel, BorderLayout.NORTH);
        topPanel.add(optionsPanel, BorderLayout.CENTER);
        topPanel.add(validationLabel, BorderLayout.SOUTH);

        patternInputPanel.add(topPanel);

        // Middle panel: Test area
        JPanel testPanel = new JPanel(new BorderLayout(5, 5));
        testPanel.setBorder(new TitledBorder("Pattern Tester"));

        testTextArea = new JTextArea(8, 40);
        testTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        testTextArea.setLineWrap(true);
        testTextArea.setWrapStyleWord(false);
        JScrollPane testScrollPane = new JScrollPane(testTextArea);

        JButton testButton = new JButton("Test Pattern");
        testButton.addActionListener(e -> testPattern());

        JPanel testButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        testButtonPanel.add(testButton);

        testPanel.add(new JLabel("Test Text:"), BorderLayout.NORTH);
        testPanel.add(testScrollPane, BorderLayout.CENTER);
        testPanel.add(testButtonPanel, BorderLayout.SOUTH);

        // Bottom panel: Test results
        JPanel resultsPanel = new JPanel(new BorderLayout(5, 5));
        resultsPanel.setBorder(new TitledBorder("Test Results"));

        testResultsArea = new JTextArea(6, 40);
        testResultsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        testResultsArea.setEditable(false);
        testResultsArea.setLineWrap(true);
        testResultsArea.setWrapStyleWord(false);
        JScrollPane resultsScrollPane = new JScrollPane(testResultsArea);

        resultsPanel.add(resultsScrollPane, BorderLayout.CENTER);

        // Combine all panels
        JPanel topSection = new JPanel(new BorderLayout(5, 5));
        topSection.add(patternInputPanel, BorderLayout.NORTH);
        topSection.add(testPanel, BorderLayout.CENTER);

        add(topSection, BorderLayout.NORTH);
        add(resultsPanel, BorderLayout.CENTER);

        // Apply Burp theme
        api.userInterface().applyThemeToComponent(this);
    }

    private void validatePattern() {
        String pattern = patternField.getText().trim();

        if (pattern.isEmpty()) {
            validationLabel.setText(" ");
            validationLabel.setForeground(Color.GRAY);
            return;
        }

        if (matcher.isValidPattern(pattern)) {
            validationLabel.setText("✓ Valid pattern");
            validationLabel.setForeground(new Color(0, 128, 0));
        } else {
            validationLabel.setText("✗ Invalid regex syntax");
            validationLabel.setForeground(Color.RED);
        }
    }

    private void testPattern() {
        String pattern = patternField.getText().trim();
        String testText = testTextArea.getText();

        if (pattern.isEmpty()) {
            testResultsArea.setText("Please enter a regex pattern first.");
            return;
        }

        if (testText.isEmpty()) {
            testResultsArea.setText("Please enter test text.");
            return;
        }

        if (!matcher.isValidPattern(pattern)) {
            testResultsArea.setText("Invalid regex pattern. Please fix the pattern first.");
            return;
        }

        List<String> matches = matcher.testPattern(pattern, testText, caseSensitiveCheckbox.isSelected());

        if (matches.isEmpty()) {
            testResultsArea.setText("No matches found.");
        } else {
            StringBuilder results = new StringBuilder();
            results.append("Found ").append(matches.size()).append(" match(es):\n\n");

            for (int i = 0; i < matches.size(); i++) {
                results.append("[").append(i + 1).append("] ").append(matches.get(i)).append("\n");
            }

            testResultsArea.setText(results.toString());
        }

        api.logging().logToOutput("Pattern test completed: " + matches.size() + " matches found");
    }

    public String getPattern() {
        return patternField.getText().trim();
    }

    public void setPattern(String pattern) {
        patternField.setText(pattern);
        validatePattern();
    }

    public boolean isCaseSensitive() {
        return caseSensitiveCheckbox.isSelected();
    }

    public void setTestText(String text) {
        testTextArea.setText(text);
    }
}
