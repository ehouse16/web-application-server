package util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class HttpRequest {
    private String method;
    private String path;
    private String body;
    private final Map<String, String> headers = new HashMap<>();
    private final Map<String, String> params = new HashMap<>();
    private static final Logger log = LoggerFactory.getLogger(HttpRequest.class);
    private final BufferedReader reader;

    public HttpRequest(InputStream in) throws IOException {
        reader = new BufferedReader(new InputStreamReader(in));

        // 1. Request Line 파싱
        String line = reader.readLine();
        if (line == null || line.isEmpty()) {
            throw new IOException("Empty Request line");
        }

        parseRequestLine(line);

        // favicon 요청 무시
        if ("/favicon.ico".equals(path)) {
            log.debug("Favicon 요청 무시");
        }

        // 2. Header 파싱
        parseHeaders();

        // 3. Body 파싱 (POST 용)
        parseBody();
    }

    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public String getHeader(String name) {
        return headers.get(name);
    }

    public String getBody() {
        return body;
    }

    public String getParameter(String name) {
        return params.get(name);
    }

    public Map<String, String> getCookies() {
        String cookieHeader = headers.get("Cookie");
        return HttpRequestUtils.parseCookies(cookieHeader);
    }

    private void parseRequestLine(String requestLine) throws IOException {
        String[] tokens = requestLine.split(" ");
        if (tokens.length < 2) throw new IOException("Invalid Request line");

        this.method = tokens[0];

        int index = tokens[1].indexOf('?');
        this.path = (index == -1) ? tokens[1] : tokens[1].substring(0, index);

        if (index != -1) {
            parseParams(tokens[1].substring(index + 1));
        }
    }

    private void parseParams(String queryString) {
        params.putAll(HttpRequestUtils.parseQueryString(queryString));
    }

    private void parseHeaders() throws IOException {
        String line;
        while ((line = reader.readLine()) != null && !line.isEmpty()) {
            String[] headerTokens = line.split(": ", 2);
            headers.put(headerTokens[0], headerTokens[1]);
        }
    }

    private void parseBody() throws IOException {
        if (headers.containsKey("Content-Length")) {
            int length = Integer.parseInt(headers.get("Content-Length"));
            body = IOUtils.readData(reader, length);

            parseParams(body);
        }
    }
}