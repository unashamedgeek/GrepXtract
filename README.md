# GrepXtract
Authors: Claude Code / Paul Schmelzel  
  
A Burp Suite extension for extracting data from HTTP traffic using regular expressions. GrepXtract provides an interactive regex tester, granular search options, and flexible export capabilities.

## Features

### Core Functionality
- **Interactive Regex Tester**: Test patterns on sample text before searching proxy history
- **Live Pattern Validation**: Real-time feedback on regex syntax
- **Comprehensive Search Options**: Search any combination of:
  - Request Headers
  - Request Body
  - Response Headers
  - Response Body
- **Scope Filtering**: Option to search only in-scope items
- **Context Display**: Shows matched text with surrounding context
- **Multiple Matches**: Finds all matches in each request/response (e.g., all GUIDs in one response)

### Export Options
Export results in multiple formats with two modes:

**Export Formats:**
- CSV
- JSON
- Plain Text

**Export Modes:**
- **Full Details**: Exports URL, Location, Match, and Context
- **Matches Only**: Exports only the matched text (perfect for extracting lists of tokens, GUIDs, etc.)

### User Interface
- **Custom Tab**: Main interface with pattern testing and search configuration
- **Context Menu Integration**: Right-click on any request/response in Burp to "Send to GrepXtract"
- **Results Table**: Sortable display with URL, location, matched text, and context
- **Background Processing**: Non-blocking searches maintain UI responsiveness

## Building the Extension

### Prerequisites
- JDK 21 or higher
- Gradle (included via wrapper)

### Build Commands

```bash
# Build and run tests
./gradlew build

# Create JAR file only
./gradlew jar

# Clean build artifacts
./gradlew clean
```

The built JAR file will be located at: `build/libs/GrepXtract.jar`

## Loading into Burp Suite

1. In Burp Suite, go to **Extensions > Installed**
2. Click **Add**
3. Under **Extension details**, click **Select file**
4. Select `build/libs/GrepXtract.jar`
5. Click **Next**
6. Verify the extension loads successfully in the Output/Errors tabs

### Quick Reload During Development

To reload after making changes:
1. Rebuild: `./gradlew jar`
2. In Burp: **Extensions > Installed**
3. Hold `Ctrl` (or `⌘` on Mac) and click the **Loaded** checkbox next to GrepXtract

## Usage Examples

### Example 1: Extract All GUIDs from Responses
1. Enter pattern: `[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}`
2. Select: Response Body only
3. Click "Search Proxy History"
4. Export as "Matches Only" to get a clean list of GUIDs

### Example 2: Find API Keys in Request Headers
1. Enter pattern: `api[_-]?key[=:]\s*([A-Za-z0-9_-]+)`
2. Select: Request Headers only
3. Enable "In-scope items only"
4. Click "Search Proxy History"

### Example 3: Extract Email Addresses
1. Enter pattern: `[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}`
2. Select all locations (Request/Response, Headers/Body)
3. Click "Search Proxy History"
4. Export with Full Details to see where each email was found

## Project Structure

```
src/main/java/
├── Extension.java              # Main extension entry point
├── ui/
│   ├── GrepXtractTab.java     # Main tab UI
│   ├── PatternPanel.java      # Regex input and tester
│   ├── ResultsPanel.java      # Results table display
│   └── OptionsPanel.java      # Search options UI
├── context/
│   └── GrepXtractContextMenu.java  # Right-click menu integration
├── core/
│   ├── RegexMatcher.java      # Core search logic
│   ├── SearchOptions.java     # Search configuration model
│   └── MatchResult.java       # Result data model
└── export/
    └── ExportManager.java     # File export functionality
```

## Development Notes

### BApp Store Compliance
This extension follows BApp Store requirements:
- ✅ Uses SwingWorker for background searches (non-blocking UI)
- ✅ Proper thread cleanup on unload
- ✅ HTML escaping for safe display of untrusted content
- ✅ Burp's theme applied to all UI components
- ✅ Handles large proxy histories efficiently
- ✅ Uses Burp's networking (planned for future HTTP requests)

### Code Architecture
- **Montoya API 2025.10**: Modern Burp extension API
- **Java 21**: Target and source compatibility
- **Swing UI**: Native Burp Suite integration
- **Modular Design**: Separated concerns (UI, core logic, export)

## Future Enhancement Ideas

- Pattern library (save/load common patterns)
- Predefined patterns (JWT, API keys, credit cards, etc.)
- Search history
- Integration with Repeater/Intruder
- Match statistics and visualization
- Pattern explanation/syntax helper

## Resources

- **Montoya API Documentation**: https://portswigger.github.io/burp-extensions-montoya-api/javadoc/
- **Burp Extension Development**: https://portswigger.net/burp/documentation/desktop/extend-burp/extensions/creating
- **BApp Store Submission**: https://portswigger.net/burp/documentation/desktop/extend-burp/extensions/creating/bapp-store-submitting-extensions

## License

This project was created using PortSwigger's extension template.
