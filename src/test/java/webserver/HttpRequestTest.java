package webserver;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.HttpRequest;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class HttpRequestTest {
    private static final Logger log = LoggerFactory.getLogger(HttpRequestTest.class);
    private String testDirectory = "src/test/resources/";

    @Test
    public void request_GET() throws Exception{
        InputStream inputStream = new FileInputStream(new File(testDirectory + "Http_GET.txt"));

        HttpRequest request = new HttpRequest(inputStream);

        assertEquals("GET", request.getMethod());
        assertEquals("/user/create", request.getPath());
        assertEquals("keep-alive", request.getHeader("Connection"));
        assertEquals("soyun", request.getParameter("userId"));
    }

    @Test
    public void request_POST() throws Exception{
        InputStream inputStream = new FileInputStream(new File(testDirectory + "Http_POST.txt"));

        HttpRequest request = new HttpRequest(inputStream);

        assertEquals("POST", request.getMethod());
        assertEquals("/user/create", request.getPath());
        assertEquals("keep-alive", request.getHeader("Connection"));
        assertEquals("soyun", request.getParameter("userId"));
    }
}
