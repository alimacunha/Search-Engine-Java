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
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

import javax.annotation.processing.Filer;

@SuppressWarnings("unused")
@TestInstance(Lifecycle.PER_CLASS)

public class ScoringTest {

    Scoring score;
    DataBase dataBase;
    HashMap<WebPage, Double> pageScore;
    WebPage web;
    HashSet<WebPage> pages;
    Set<WebPage> commonpages;
    String[] pageTitle;

    @BeforeAll
    
    void setUp() {
        try {
            dataBase = new DataBase("data/enwiki-tiny.txt");
        } catch (IOException e) {
            e.printStackTrace();
        }
        score= new Scoring(dataBase);
        pageScore = new HashMap<>();
        pages = dataBase.getPages();
        commonpages = new HashSet<>();
             
        Iterator<WebPage> it = pages.iterator();

        web = it.next();
        commonpages.add(web);
        pageTitle = web.getTitle().toLowerCase().split(" ");
    }
    @Test 
    void calculateIDF_ValidQuery_ReturnsIDF(){
        assertTrue(score.calculateIDF("america")>0); 
    }
    
    @Test
    void getTermFrequencyTFIDF_ValidInput_returnsDouble() {

        assertTrue(score.getTFIDF(web,pageTitle)>0);

    }
    @Test
    void getTermFrequencyTF_ValidInput_returnsDouble() {
        web.getContent();
        
        assertTrue(score.getTF(web,pageTitle) > 0);

    }

    @Test
    void getTermFrequencyTF_InvalidInput_returnsDouble() {
     
        String[] invalidWord = {"invalidword"};

        assertTrue(score.getTF(web,invalidWord)==0);
    }
    @Test
    void getTermFrequencyTFIDF_InvalidInput_returnsDouble() {
        
        String[] words = {"invalidword"};

        assertTrue(score.getTFIDF(web,words)==0);
    }
    @Test
    void populateMapWithScore_validInput_returnsHashMap() {
        score.populateMapWithScore(pageScore, commonpages, pageTitle);
        assertTrue(score.populateMapWithScore(pageScore, commonpages, pageTitle).size()>0);
    }
    @Test
    void getTermFrequencyTF_ValidInput_returnsTrue() {
        ArrayList<String> contentPage01 = new ArrayList<>();
        contentPage01.add("anatolia");
        contentPage01.add("albert");

        WebPage pageTest = new WebPage("http", "Test Page",contentPage01 );
        String[] arraywords = {"anatolia"};
        assertTrue(score.getTF(pageTest,arraywords) > 0);

    }
    @Test
    void getTermFrequencyTFIDF_ValidInput_returnsTrue() {
        ArrayList<String> contentPage01 = new ArrayList<>();
        contentPage01.add("anatolia");
        contentPage01.add("albert");

        WebPage pageTest = new WebPage("http", "Test Page",contentPage01 );
        String[] arraywords = {"anatolia"};
        assertTrue(score.getTFIDF(pageTest,arraywords) > 0);

    }
}
