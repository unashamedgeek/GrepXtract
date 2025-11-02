package core;

public class MatchResult {
    private final String url;
    private final String location;
    private final String matchedText;
    private final String context;
    private final int startIndex;
    private final int endIndex;

    public MatchResult(String url, String location, String matchedText, String context, int startIndex, int endIndex) {
        this.url = url;
        this.location = location;
        this.matchedText = matchedText;
        this.context = context;
        this.startIndex = startIndex;
        this.endIndex = endIndex;
    }

    public String getUrl() {
        return url;
    }

    public String getLocation() {
        return location;
    }

    public String getMatchedText() {
        return matchedText;
    }

    public String getContext() {
        return context;
    }

    public int getStartIndex() {
        return startIndex;
    }

    public int getEndIndex() {
        return endIndex;
    }

    @Override
    public String toString() {
        return "MatchResult{" +
                "url='" + url + '\'' +
                ", location='" + location + '\'' +
                ", matchedText='" + matchedText + '\'' +
                '}';
    }
}
