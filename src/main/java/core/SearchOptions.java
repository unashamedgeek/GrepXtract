package core;

public class SearchOptions {
    private String regexPattern;
    private boolean searchRequestHeaders;
    private boolean searchRequestBody;
    private boolean searchResponseHeaders;
    private boolean searchResponseBody;
    private boolean inScopeOnly;
    private boolean caseSensitive;
    private int contextWindowSize;

    public SearchOptions() {
        // Default values - all search locations enabled
        this.searchRequestHeaders = true;
        this.searchRequestBody = true;
        this.searchResponseHeaders = true;
        this.searchResponseBody = true;
        this.inScopeOnly = false;
        this.caseSensitive = false;
        this.contextWindowSize = 100;
    }

    public String getRegexPattern() {
        return regexPattern;
    }

    public void setRegexPattern(String regexPattern) {
        this.regexPattern = regexPattern;
    }

    public boolean isSearchRequestHeaders() {
        return searchRequestHeaders;
    }

    public void setSearchRequestHeaders(boolean searchRequestHeaders) {
        this.searchRequestHeaders = searchRequestHeaders;
    }

    public boolean isSearchRequestBody() {
        return searchRequestBody;
    }

    public void setSearchRequestBody(boolean searchRequestBody) {
        this.searchRequestBody = searchRequestBody;
    }

    public boolean isSearchResponseHeaders() {
        return searchResponseHeaders;
    }

    public void setSearchResponseHeaders(boolean searchResponseHeaders) {
        this.searchResponseHeaders = searchResponseHeaders;
    }

    public boolean isSearchResponseBody() {
        return searchResponseBody;
    }

    public void setSearchResponseBody(boolean searchResponseBody) {
        this.searchResponseBody = searchResponseBody;
    }

    public boolean isInScopeOnly() {
        return inScopeOnly;
    }

    public void setInScopeOnly(boolean inScopeOnly) {
        this.inScopeOnly = inScopeOnly;
    }

    public boolean isCaseSensitive() {
        return caseSensitive;
    }

    public void setCaseSensitive(boolean caseSensitive) {
        this.caseSensitive = caseSensitive;
    }

    public int getContextWindowSize() {
        return contextWindowSize;
    }

    public void setContextWindowSize(int contextWindowSize) {
        this.contextWindowSize = contextWindowSize;
    }
}
