package searchengine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import java.util.Arrays;
import java.util.List;

@TestInstance(Lifecycle.PER_CLASS)

class WebPageTest {
    WebPage webPage;

    @Test 
    void doesWebPageContainQuery_ValidWebPage_QueriesReturnCorrectBoolean() 
    {
        List<String> content = Arrays.asList("herodotus", "was", "a", "greek", "historian");
        WebPage webPage = new WebPage ("https://en.wikipedia.org/wiki/Herodotus", "Herodotus", content);
       
        assertTrue(webPage.doesWebPageContainQuery("Herodotus"));

        assertTrue(webPage.doesWebPageContainQuery("historian"));

        assertFalse(webPage.doesWebPageContainQuery("Denmark"));

        assertFalse(webPage.doesWebPageContainQuery(" "));

        assertFalse(webPage.doesWebPageContainQuery(null));
    }
    

    @Test 
    void calculateTermFrequency_ValidWebPage_ReturnsCorrectFrequency() 
    {
        List<String> content = Arrays.asList("herodotus", "was", "a", "greek", "historian");
        WebPage webPage = new WebPage ("https://en.wikipedia.org/wiki/Herodotus", "Herodotus", content);

        double tfHerodotus = webPage.calculateTermFrequency("herodotus");
        assertEquals(2.0 / 6.0, tfHerodotus); // 2 occurances of the word "herodotus" in title + content.

        double tfGreek = webPage.calculateTermFrequency("greek");
        assertEquals(1.0 / 6.0, tfGreek); // 1 occurance of the word "greek" in title + content.

        double tfDenmark = webPage.calculateTermFrequency("Denmark");
        assertEquals(0.0, tfDenmark); // 0 occurance of the word "Denmark".

        double tfEmpty = webPage.calculateTermFrequency(" ");
        assertEquals(0.0, tfEmpty);

        double tfNull = webPage.calculateTermFrequency(null);
        assertEquals(0.0, tfNull); 
    }

    
    @Test
    void equals_ValidWebPages_ReturnCorrectEqualsBoolean() 
    {
        List<String> content1 = Arrays.asList("herodotus", "was", "a", "greek", "historian");
        List<String> content2 = Arrays.asList("testing", "not", "a", "real", "webpage");
        List<String> content3 = Arrays.asList();
    
        WebPage webPage1 = new WebPage ("https://en.wikipedia.org/wiki/Herodotus", "Herodotus", content1);
        WebPage webPage2 = new WebPage ("https://en.wikipedia.org/wiki/Herodotus", "Herodotus", content1);
        WebPage webPage3 = new WebPage ("https://en.wikipedia.org/wiki/Herodotus", "Herodotus", content2);
        WebPage webPage4 = new WebPage(null, null, content3);
        WebPage webPage5 = new WebPage(null, null, null);
        WebPage webPage6 = new WebPage ("test", "Herodotus", content1);

        assertEquals(true, webPage1.equals(webPage2));
        assertEquals(false, webPage1.equals(webPage3));
        assertEquals(false, webPage5.equals(webPage4));
        assertEquals(false, webPage1.equals(webPage5));
        assertEquals(true, webPage5.equals(webPage5));
        assertFalse(webPage5.equals(webPage1));
        assertFalse(webPage1.equals(webPage6));
        assertFalse(webPage4.equals(webPage1));
    }
}
