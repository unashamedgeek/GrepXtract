package core;

import burp.api.montoya.MontoyaApi;
import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.http.message.responses.HttpResponse;
import burp.api.montoya.proxy.ProxyHttpRequestResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class RegexMatcher {
    private final MontoyaApi api;

    public RegexMatcher(MontoyaApi api) {
        this.api = api;
    }

    /**
     * Test a regex pattern on sample text
     */
    public List<String> testPattern(String regexPattern, String testText, boolean caseSensitive) {
        List<String> matches = new ArrayList<>();

        if (regexPattern == null || regexPattern.isEmpty() || testText == null) {
            return matches;
        }

        try {
            int flags = caseSensitive ? 0 : Pattern.CASE_INSENSITIVE;
            Pattern pattern = Pattern.compile(regexPattern, flags);
            Matcher matcher = pattern.matcher(testText);

            while (matcher.find()) {
                matches.add(matcher.group());
            }
        } catch (PatternSyntaxException e) {
            api.logging().logToError("Invalid regex pattern: " + e.getMessage());
        }

        return matches;
    }

    /**
     * Validate regex pattern syntax
     */
    public boolean isValidPattern(String regexPattern) {
        if (regexPattern == null || regexPattern.isEmpty()) {
            return false;
        }

        try {
            Pattern.compile(regexPattern);
            return true;
        } catch (PatternSyntaxException e) {
            return false;
        }
    }

    /**
     * Search proxy history for matches
     */
    public List<MatchResult> searchProxyHistory(SearchOptions options) {
        List<MatchResult> results = new ArrayList<>();

        if (options.getRegexPattern() == null || options.getRegexPattern().isEmpty()) {
            return results;
        }

        try {
            int flags = options.isCaseSensitive() ? 0 : Pattern.CASE_INSENSITIVE;
            Pattern pattern = Pattern.compile(options.getRegexPattern(), flags);

            List<ProxyHttpRequestResponse> history = api.proxy().history();

            for (ProxyHttpRequestResponse item : history) {
                HttpRequest request = item.request();

                // Skip if scope filtering is enabled and request is not in scope
                if (options.isInScopeOnly() && !request.isInScope()) {
                    continue;
                }

                String url = request.url();

                // Search in request (if any request location is enabled)
                if (options.isSearchRequestHeaders() || options.isSearchRequestBody()) {
                    results.addAll(searchInRequest(request, pattern, url, options));
                }

                // Search in response (if any response location is enabled and response exists)
                if ((options.isSearchResponseHeaders() || options.isSearchResponseBody()) && item.response() != null) {
                    results.addAll(searchInResponse(item.response(), pattern, url, options));
                }
            }

        } catch (PatternSyntaxException e) {
            api.logging().logToError("Invalid regex pattern: " + e.getMessage());
        }

        return results;
    }

    /**
     * Search in a single request
     */
    private List<MatchResult> searchInRequest(HttpRequest request, Pattern pattern, String url, SearchOptions options) {
        List<MatchResult> results = new ArrayList<>();

        // Search in request headers
        if (options.isSearchRequestHeaders()) {
            String headersText = request.headers().toString();
            results.addAll(findMatches(headersText, pattern, url, "Request Headers", options.getContextWindowSize()));
        }

        // Search in request body
        if (options.isSearchRequestBody()) {
            String bodyText = request.bodyToString();
            if (bodyText != null && !bodyText.isEmpty()) {
                results.addAll(findMatches(bodyText, pattern, url, "Request Body", options.getContextWindowSize()));
            }
        }

        return results;
    }

    /**
     * Search in a single response
     */
    private List<MatchResult> searchInResponse(HttpResponse response, Pattern pattern, String url, SearchOptions options) {
        List<MatchResult> results = new ArrayList<>();

        // Search in response headers
        if (options.isSearchResponseHeaders()) {
            String headersText = response.headers().toString();
            results.addAll(findMatches(headersText, pattern, url, "Response Headers", options.getContextWindowSize()));
        }

        // Search in response body
        if (options.isSearchResponseBody()) {
            String bodyText = response.bodyToString();
            if (bodyText != null && !bodyText.isEmpty()) {
                results.addAll(findMatches(bodyText, pattern, url, "Response Body", options.getContextWindowSize()));
            }
        }

        return results;
    }

    /**
     * Find all matches in text and create MatchResult objects
     */
    private List<MatchResult> findMatches(String text, Pattern pattern, String url, String location, int contextWindowSize) {
        List<MatchResult> results = new ArrayList<>();

        if (text == null || text.isEmpty()) {
            return results;
        }

        Matcher matcher = pattern.matcher(text);

        while (matcher.find()) {
            String matchedText = matcher.group();
            int start = matcher.start();
            int end = matcher.end();

            // Extract context around the match
            String context = extractContext(text, start, end, contextWindowSize);

            // HTML escape for safe display
            String safeMatchedText = escapeHtml(matchedText);
            String safeContext = escapeHtml(context);

            results.add(new MatchResult(url, location, safeMatchedText, safeContext, start, end));
        }

        return results;
    }

    /**
     * Extract context around a match
     */
    private String extractContext(String text, int start, int end, int windowSize) {
        int contextStart = Math.max(0, start - windowSize);
        int contextEnd = Math.min(text.length(), end + windowSize);

        StringBuilder context = new StringBuilder();

        if (contextStart > 0) {
            context.append("...");
        }

        context.append(text, contextStart, contextEnd);

        if (contextEnd < text.length()) {
            context.append("...");
        }

        return context.toString();
    }

    /**
     * HTML escape text for safe display in UI
     */
    private String escapeHtml(String text) {
        if (text == null) {
            return "";
        }

        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#x27;");
    }
}
