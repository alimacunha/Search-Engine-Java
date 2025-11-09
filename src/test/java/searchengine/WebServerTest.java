package searchengine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;

import java.net.BindException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;


@TestInstance(Lifecycle.PER_CLASS)
class WebServerTest 
{
    private WebServer server;


    @BeforeAll
    void setUp() {
        try {
            // var rnd = new Random();
            int attempts = 0;
            int maxTries = 10;

            while (server == null && attempts < maxTries) 
            {
                try {
                    server = new WebServer(8081, "data/test-file.txt"); 
                    attempts++;
                } catch (BindException e) {
                    // port in use. Try again
                    attempts++;
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @AfterAll
    void tearDown() {
        server.stopHttpServer();
        server = null;
    }


    private String httpGet(String url) 
    {
        var uri = URI.create(url);
        var client = HttpClient.newHttpClient();
        var request = HttpRequest.newBuilder().uri(uri).GET().build();
        try {
            return client.send(request, BodyHandlers.ofString()).body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }


    @Test
    void webServerConstructor_validPath_throwsNoException() 
    {
        boolean exceptionThrown = true;
        String validPath = "data/test-file.txt";

        try {
            new WebServer(8082, validPath);
            exceptionThrown = false;
        } catch (IOException e) {
            e.printStackTrace();
            exceptionThrown = true;
        }
        assertFalse(exceptionThrown);
    }


    @Test
    void webServerConstructor_invalidPath_throwsException() 
    {
        boolean exceptionThrown = false;
        String invalidPath = "invalidpath.txt";

        try {
            new WebServer(8083, invalidPath);
        } catch (IOException e) {
            exceptionThrown = true;
        }
        assertTrue(exceptionThrown);
    }


    @Test
    void search_queryString_returnsWebPagesString() 
    {
        String baseURL = String.format("http://localhost:%d/search?q=", server.getHttpServer().getAddress().getPort());
        
        // OUTPUT FORMAT: "[{"url": "http://page1.com", "title": "title1"}]"

        String queryString = "word1";
        assertEquals("[{\"url\": \"http://page1.com\", \"title\": \"title1\"}, {\"url\": \"http://page2.com\", \"title\": \"title2\"}]", 
            httpGet(baseURL + queryString));

        queryString = "word2";
        assertEquals("[{\"url\": \"http://page1.com\", \"title\": \"title1\"}]",
            httpGet(baseURL + queryString));

        queryString = "word3";
        assertEquals("[{\"url\": \"http://page2.com\", \"title\": \"title2\"}]", 
            httpGet(baseURL + queryString));

        queryString = "word4";
        assertEquals("[]", 
            httpGet(baseURL + queryString));
    }


    @Test
    void search_queryString_returnsMultipleResults() 
    {
        String queryString = "word1";
        String baseURL = String.format("http://localhost:%d/search?q=", server.getHttpServer().getAddress().getPort());
        String response = httpGet(baseURL + queryString);

        assertTrue(response.contains("http://page1.com"));
        assertTrue(response.contains("http://page2.com"));
    }


    @Test
    void search_queryString_returnsSingleResult() 
    {
        String queryString = "word2";
        String baseURL = String.format("http://localhost:%d/search?q=", server.getHttpServer().getAddress().getPort());
        String response = httpGet(baseURL + queryString);

        assertTrue(response.contains("http://page1.com"));
        assertFalse(response.contains("http://page2.com"));
    }


    @Test
    void search_queryString_returnsNoResults() 
    {
        String queryString = "word4";
        String baseURL = String.format("http://localhost:%d/search?q=", server.getHttpServer().getAddress().getPort());
        String response = httpGet(baseURL + queryString);

        assertFalse(response.contains("http://page1.com"));
        assertFalse(response.contains("http://page2.com"));
        assertEquals("[]", response);
    }


    @Test
    void getFile_nonExistingFile_returnsEmptyByteArray() 
    {       
        byte[] fileContent = server.getFile("nothing.txt");
        assertTrue(fileContent.length == 0);
    }


    @Test
    void getFile_existingFile_returnsNonEmptyByteArray() 
    {
        byte[] fileContent = server.getFile("web/index.html");
        assertNotNull(fileContent);
        assertTrue(fileContent.length > 0);
    }
}
