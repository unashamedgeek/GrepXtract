package export;

import burp.api.montoya.MontoyaApi;
import core.MatchResult;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class ExportManager {
    private final MontoyaApi api;

    public ExportManager(MontoyaApi api) {
        this.api = api;
    }

    public void showExportDialog(List<MatchResult> results, Frame parent) {
        if (results == null || results.isEmpty()) {
            JOptionPane.showMessageDialog(
                    parent,
                    "No results to export.",
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // Ask user for export format
        String[] options = {"CSV", "JSON", "Plain Text"};
        int choice = JOptionPane.showOptionDialog(
                parent,
                "Select export format:",
                "Export Results",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == JOptionPane.CLOSED_OPTION) {
            return;
        }

        String format = options[choice];

        // Ask user for export mode
        String[] modeOptions = {"Full Details (URL, Location, Match, Context)", "Matches Only"};
        int modeChoice = JOptionPane.showOptionDialog(
                parent,
                "Select export mode:",
                "Export Mode",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                modeOptions,
                modeOptions[0]
        );

        if (modeChoice == JOptionPane.CLOSED_OPTION) {
            return;
        }

        boolean matchesOnly = (modeChoice == 1);
        String extension = getExtension(format);

        // Show file chooser
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Results");
        fileChooser.setSelectedFile(new File("grepxtract_results." + extension));
        fileChooser.setFileFilter(new FileNameExtensionFilter(
                format + " Files (*." + extension + ")",
                extension
        ));

        if (fileChooser.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();

            // Add extension if not present
            if (!file.getName().toLowerCase().endsWith("." + extension)) {
                file = new File(file.getAbsolutePath() + "." + extension);
            }

            try {
                exportToFile(results, file, format, matchesOnly);
                JOptionPane.showMessageDialog(
                        parent,
                        "Results exported successfully to:\n" + file.getAbsolutePath(),
                        "Export Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );
                api.logging().logToOutput("Results exported to: " + file.getAbsolutePath());
            } catch (IOException e) {
                api.logging().logToError("Export failed: " + e.getMessage());
                JOptionPane.showMessageDialog(
                        parent,
                        "Export failed: " + e.getMessage(),
                        "Export Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    private void exportToFile(List<MatchResult> results, File file, String format, boolean matchesOnly) throws IOException {
        try (FileWriter writer = new FileWriter(file)) {
            switch (format) {
                case "CSV":
                    exportToCSV(results, writer, matchesOnly);
                    break;
                case "JSON":
                    exportToJSON(results, writer, matchesOnly);
                    break;
                case "Plain Text":
                    exportToText(results, writer, matchesOnly);
                    break;
                default:
                    throw new IllegalArgumentException("Unknown format: " + format);
            }
        }
    }

    private void exportToCSV(List<MatchResult> results, FileWriter writer, boolean matchesOnly) throws IOException {
        if (matchesOnly) {
            // Write header for matches only
            writer.write("Match\n");

            // Write data - only matched text
            for (MatchResult result : results) {
                writer.write(escapeCsv(result.getMatchedText()));
                writer.write("\n");
            }
        } else {
            // Write header for full details
            writer.write("URL,Location,Match,Context\n");

            // Write data - all columns
            for (MatchResult result : results) {
                writer.write(escapeCsv(result.getUrl()));
                writer.write(",");
                writer.write(escapeCsv(result.getLocation()));
                writer.write(",");
                writer.write(escapeCsv(result.getMatchedText()));
                writer.write(",");
                writer.write(escapeCsv(result.getContext()));
                writer.write("\n");
            }
        }
    }

    private void exportToJSON(List<MatchResult> results, FileWriter writer, boolean matchesOnly) throws IOException {
        if (matchesOnly) {
            // Simple array of matches
            writer.write("{\n");
            writer.write("  \"matches\": [\n");

            for (int i = 0; i < results.size(); i++) {
                writer.write("    " + escapeJson(results.get(i).getMatchedText()));

                if (i < results.size() - 1) {
                    writer.write(",");
                }
                writer.write("\n");
            }

            writer.write("  ],\n");
            writer.write("  \"totalMatches\": " + results.size() + "\n");
            writer.write("}\n");
        } else {
            // Full details with all fields
            writer.write("{\n");
            writer.write("  \"results\": [\n");

            for (int i = 0; i < results.size(); i++) {
                MatchResult result = results.get(i);

                writer.write("    {\n");
                writer.write("      \"url\": " + escapeJson(result.getUrl()) + ",\n");
                writer.write("      \"location\": " + escapeJson(result.getLocation()) + ",\n");
                writer.write("      \"match\": " + escapeJson(result.getMatchedText()) + ",\n");
                writer.write("      \"context\": " + escapeJson(result.getContext()) + ",\n");
                writer.write("      \"startIndex\": " + result.getStartIndex() + ",\n");
                writer.write("      \"endIndex\": " + result.getEndIndex() + "\n");
                writer.write("    }");

                if (i < results.size() - 1) {
                    writer.write(",");
                }
                writer.write("\n");
            }

            writer.write("  ],\n");
            writer.write("  \"totalMatches\": " + results.size() + "\n");
            writer.write("}\n");
        }
    }

    private void exportToText(List<MatchResult> results, FileWriter writer, boolean matchesOnly) throws IOException {
        if (matchesOnly) {
            // Simple list of matches, one per line
            for (MatchResult result : results) {
                writer.write(result.getMatchedText());
                writer.write("\n");
            }
        } else {
            // Full details with formatting
            writer.write("GrepXtract Results\n");
            writer.write("==================\n");
            writer.write("Total matches: " + results.size() + "\n\n");

            for (int i = 0; i < results.size(); i++) {
                MatchResult result = results.get(i);

                writer.write("Match #" + (i + 1) + "\n");
                writer.write("URL: " + result.getUrl() + "\n");
                writer.write("Location: " + result.getLocation() + "\n");
                writer.write("Match: " + result.getMatchedText() + "\n");
                writer.write("Context: " + result.getContext() + "\n");
                writer.write("\n");
            }
        }
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "\"\"";
        }

        // Escape quotes and wrap in quotes if contains comma, quote, or newline
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }

        return "\"" + value + "\"";
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "\"\"";
        }

        return "\"" + value.replace("\\", "\\\\")
                           .replace("\"", "\\\"")
                           .replace("\n", "\\n")
                           .replace("\r", "\\r")
                           .replace("\t", "\\t") + "\"";
    }

    private String getExtension(String format) {
        switch (format) {
            case "CSV":
                return "csv";
            case "JSON":
                return "json";
            case "Plain Text":
                return "txt";
            default:
                return "txt";
        }
    }
}
