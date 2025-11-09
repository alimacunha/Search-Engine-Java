package searchengine;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.TestInstance.Lifecycle;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import  org.junit.jupiter.params.ParameterizedTest;
import  org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

import javax.annotation.processing.Filer;

@SuppressWarnings("unused")
@TestInstance(Lifecycle.PER_CLASS)

class QueryHandlerTest {
    QueryHandler query;
       

    @BeforeAll
    void setUp() {

        query= new QueryHandler();
    }
    @Test 
    void splitbySpace_validInput_returnArray(){
        String [] expectedwords = {"Queen","of", "Denmark"};
        assertArrayEquals(expectedwords, query.splitBySpace("Queen of Denmark")); 
    }
    @Test
    void splitbySpace_singleInput_returnArray(){
        String [] expectedwords = {"Queen"};
        assertArrayEquals(expectedwords, query.splitBySpace("Queen")); 
    }
    @Test
    void splitBySpace_emptyInput_returnsEmptyArray() {
        String[] expectedWords = {};
        assertArrayEquals(expectedWords, query.splitBySpace(""));
    }
    @Test
    void splitByOR_emptyInput_returnsEmptyArray() {
        String[] expectedWords = {};
        assertArrayEquals(expectedWords, query.splitByOR(""));
    }
    @Test 
    void splitbyOR_validInput_returnArray(){
        String [] expectedwords = {"Queen ", " Denmark"};
        assertArrayEquals(expectedwords, query.splitByOR("Queen OR Denmark")); 
    }
    @Test
    void getCommonWebPages_validInput_returnSet() {

    }
    @Test
    void getCommonWebPages_emptyInput_returnSet() {
        ArrayList<String> contentPage = new ArrayList<>();
       
        
        contentPage.add("anatolia from greek...");
   

        WebPage webPageOne = new WebPage("https://en.wikipedia.org/wiki/Anatolia", "Anatolia",contentPage);
        WebPage webPageTwo = new WebPage("", "Anatolia",contentPage );
        HashSet<WebPage> wordGroupOne = new HashSet<>();
        HashSet<WebPage> wordGroupTwo = new HashSet<>();
        
        wordGroupOne.add(webPageOne);
        wordGroupOne.add(webPageTwo);
        wordGroupTwo.add(webPageTwo);

        HashSet<HashSet<WebPage>> groupofWebPages = new HashSet<>();

        groupofWebPages.add(wordGroupOne);
        groupofWebPages.add(wordGroupTwo);

        assertEquals(1,query.getCommonWebPages(groupofWebPages).size());
    }

    @Test
        void getCommonWebPages_noCommonWords_returnEmptySet() {

        ArrayList<String> contentPage01 = new ArrayList<>();
        ArrayList<String> contentPage02 = new ArrayList<>();

        contentPage01.add("anatolia...");
        contentPage02.add("andy...");

        WebPage webPageOne = new WebPage("https://en.wikipedia.org/wiki/Anatolia", "Anatolia", contentPage01);
        WebPage webPageTwo = new WebPage("https://en.wikipedia.org/wiki/Andy_Warhol", "Andy Warhol", contentPage02);

        HashSet<WebPage> wordGroupOne = new HashSet<>();
        HashSet<WebPage> wordGroupTwo = new HashSet<>();

        wordGroupOne.add(webPageOne);
        wordGroupOne.add(webPageOne);
        wordGroupOne.add(webPageOne);
        wordGroupTwo.add(webPageTwo);

        HashSet<HashSet<WebPage>> groupOfWebPages = new HashSet<>();
        groupOfWebPages.add(wordGroupOne);
        groupOfWebPages.add(wordGroupTwo);

        assertTrue(query.getCommonWebPages(groupOfWebPages).isEmpty());
    }

    @Test
        void getCommonWebPages_emptyHashSetInput_returnEmptySet() {

            HashSet<HashSet<WebPage>> groupOfWebPages = new HashSet<>();
            assertEquals(0, query.getCommonWebPages(groupOfWebPages).size());
        }
}
