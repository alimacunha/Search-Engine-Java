package searchengine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import java.util.ArrayList;
import java.util.HashSet;


@TestInstance(Lifecycle.PER_CLASS)

class DataBaseTest {
    
    DataBase dataBaseTiny;
    DataBase dataBaseMedium;
    DataBase dataBaseError;
    FileReader fileReader;
    String fileName;

    @BeforeAll
    void setUp() {
        try {
            dataBaseTiny = new DataBase("data/enwiki-tiny.txt");
            dataBaseMedium = new DataBase("data/enwiki-medium.txt");
            dataBaseError = new DataBase("data/test-file-errors.txt");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @Test 
    void createInvertedIndex_InValidErrorDataBase_InvertedIndexisEmpty(){
        try{
            HashSet<WebPage> allSites = new HashSet<>();
            for (var webPageSet : dataBaseError.getInvertedIndex().values()) {
                for (var webPage : webPageSet) {
                    allSites.add(webPage);
                }
            }
            assertEquals(2, allSites.size());
        }
        catch (Exception e){
            e.printStackTrace();
        }
    }

    @Test 
    void createInvertedIndex_InValidErrorDataBase_InvertedIndexSizeMatchesPageSize(){
        try{
            HashSet<WebPage> allSites = new HashSet<>();
            for (var webPageSet : dataBaseError.getInvertedIndex().values()) {
                for (var webPage : webPageSet) {
                    allSites.add(webPage);
                }
            }
            assertEquals(dataBaseError.getTotalPageCount(), allSites.size());
        }
        catch (Exception e){
            e.printStackTrace();
        }
    }

    @Test 
    void createInvertedIndex_ValidTinyDataBase_InvertedIndexSize(){
        try{
            HashSet<WebPage> allSites = new HashSet<>();
            for (var webPageSet : dataBaseTiny.getInvertedIndex().values()) {
                for (var webPage : webPageSet) {
                    allSites.add(webPage);
                }
            }
            assertEquals(dataBaseTiny.getTotalPageCount(), allSites.size());
        }
        catch (Exception e){
            e.printStackTrace();
        }
    }


    @Test
    void scanWebPage_ValidTinyDataBase_ExistingWordfromInvertedIndexGetsNewPageEntry(){
        ArrayList<String> words = new ArrayList<>();
        words.add("america");
        WebPage page = new WebPage("test.com", "test page", words);
        dataBaseTiny.scanWebPage(page, page.getContent());
        
        boolean pageWasAdded = dataBaseTiny.getInvertedIndex().get("america").contains(page);
        assertEquals(true, pageWasAdded);

    }

    @Test
    void scanWebPage_ValidTinyDataBase_OneNewWordGetsInvertedIndexEntries(){
        ArrayList<String> words = new ArrayList<>();
        words.add("test1");
        WebPage page = new WebPage("test.com", "test page", words);
        dataBaseTiny.scanWebPage(page, page.getContent());

        for (WebPage webPage : dataBaseTiny.getInvertedIndex().get("test1")) {
            assertEquals(page, webPage);
        }
    }

    @Test
    void scanWebPage_ValidTinyDataBase_MultipleNewWordsGetInvertedIndexEntries(){
        ArrayList<String> words = new ArrayList<>();
        words.add("uniqueWord");
        words.add("veryUniqueWord");
        words.add("superUniqueWord");
        WebPage page = new WebPage("test.com", "test page", words);
        dataBaseTiny.scanWebPage(page, page.getContent());
        
        for (WebPage webPage : dataBaseTiny.getInvertedIndex().get("uniqueWord")) {
            assertEquals(page, webPage);
        }

        for (WebPage webPage : dataBaseTiny.getInvertedIndex().get("veryUniqueWord")) {
            assertEquals(page, webPage);
        }

        for (WebPage webPage : dataBaseTiny.getInvertedIndex().get("superUniqueWord")) {
            assertEquals(page, webPage);
        }

    }


    @Test
    void getInvertedIndex_ValidTinyDataBase_InvertedIndexContainsCorrectAmountofUniquePages(){
        HashSet<WebPage> allSites = new HashSet<>();
        for (var webPageSet : dataBaseTiny.getInvertedIndex().values()) {
            for (var webPage : webPageSet) {
                allSites.add(webPage);
            }
        }
        assertEquals(6, allSites.size());
    }

    @Test
    void getInvertedIndex_ValidMediumDataBase_InvertedIndexContainsCorrectAmountofUniquePages(){
        HashSet<WebPage> allSites = new HashSet<>();
        for (var webPageSet : dataBaseMedium.getInvertedIndex().values()) {
            for (var webPage : webPageSet) {
                allSites.add(webPage);
            }
        }
        assertEquals(25011, allSites.size());
    }

    @Test
    void getInvertedIndex_InValidErrorDataBase_InvertedIndexContainsCorrectAmountofUniquePages(){
        HashSet<WebPage> allSites = new HashSet<>();
        for (var webPageSet : dataBaseError.getInvertedIndex().values()) {
            for (var webPage : webPageSet) {
                allSites.add(webPage);
            }
        }
        assertEquals(2, allSites.size());
    }


    @Test
    void getTotalPageCount_ValidTinyDataBase_ReturnsCorrectSize(){
        int result = dataBaseTiny.getTotalPageCount();
        assertEquals(6, result);
    }

    @Test
    void getTotalPageCount_ValidMediumDataBase_ReturnsCorrectSize(){
        int result = dataBaseMedium.getTotalPageCount();
        assertEquals(25011, result);
    }

    @Test
    void getTotalPageCount_InValidErrorDataBase_ReturnsCorrectSize(){
        int result = dataBaseError.getTotalPageCount();
        assertEquals(2, result);
    }
}
