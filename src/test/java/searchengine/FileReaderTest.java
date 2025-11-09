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

import javax.annotation.processing.Filer;


@SuppressWarnings("unused")

@TestInstance(Lifecycle.PER_CLASS)
class FileReaderTest {
    
    FileReader fileReader;
    FileReader fileReaderError;
    FileReader fileReaderNonExistent;

    @BeforeAll
    void setUp() {
        try {
            fileReader = new FileReader("data/test-file.txt");
        } catch (IOException e) {
            e.printStackTrace();
        }

        try {
            fileReaderError = new FileReader("data/test-file-errors.txt");
        } catch (IOException e) {
            e.printStackTrace();
        }

        try {
            fileReaderNonExistent = new FileReader("data/non-existent-file.txt");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @Test
    void hasCorrectContent_validPageContent_returnsTrue() 
    {
        String[] lines = new String[]{"*PAGE:http://page1.com", "Titleword1 Titleword2", "word1", "word2", "word3"};
        List<String> content = new ArrayList<>(Arrays.asList(lines));
        boolean result = fileReader.hasCorrectContent(content);
        assertEquals(true, result);
    }

    @Test
    void hasCorrectContent_validTitleAndWords_returnsTrue() 
    {
        String[] lines = new String[]{"*PAGE:http://page1.com", "Titleword", "word1"};
        List<String> content = new ArrayList<>(Arrays.asList(lines));
        boolean result = fileReader.hasCorrectContent(content);
        assertEquals(true, result);
    }

    @Test
    void hasCorrectContent_invalidTitle_returnsFalse() // fails
    {
        String[] lines = new String[]{"*PAGE:http://page1.com", "Titleword"};
        List<String> content = new ArrayList<>(Arrays.asList(lines));
        boolean result = fileReaderError.hasCorrectContent(content);
        assertEquals(false, result);
    }

    @Test
    void hasCorrectContent_emptyTitle_returnsFalse() 
    {
        String[] lines = new String[]{"*PAGE:http://page1.com", "", "word1"};
        List<String> content = new ArrayList<>(Arrays.asList(lines));
        boolean result = fileReaderError.hasCorrectContent(content);
        assertEquals(false, result);
    }

    @Test
    void hasCorrectContent_invalidPageContent_returnsFalse() 
    {
        String[] lines = new String[]{"*PAGE:http://page1.com", "titleword1 titleword2"};
        List<String> content = new ArrayList<>(Arrays.asList(lines));
        boolean result = fileReaderError.hasCorrectContent(content);
        assertEquals(false, result);
    }

    @Test
    void hasCorrectContent_twoWordContent_returnsFalse() 
    {
        String[] lines = new String[]{"*PAGE:http://page1.com", "titleword1 titleword2", "word1 word2"};
        List<String> content = new ArrayList<>(Arrays.asList(lines));
        boolean result = fileReaderError.hasCorrectContent(content);
        assertEquals(false, result);
    }

    @Test
    void hasCorrectContent_emptyContent_returnsFalse() 
    {
        String[] lines = new String[]{"*PAGE:http://page1.com", "titleword1 titleword2", ""};
        List<String> content = new ArrayList<>(Arrays.asList(lines));
        boolean result = fileReaderError.hasCorrectContent(content);
        assertEquals(false, result);
    }


    @ParameterizedTest
    @CsvSource({"denmark,true", "DenMark,true", "Denmark Copenhagen,false"}) 
    void isOneWord_queryWords_returnsBoolean(String queryWord, boolean expectedResult) {
        assertEquals(expectedResult, fileReader.isOneWord(queryWord));
    }

    void isOneWord_emptyInput_returnsFalse() {
        assertEquals(false, fileReader.isOneWord(" "));
        assertEquals(false, fileReader.isOneWord(""));
    }


    @ParameterizedTest
    @CsvSource({"denmark,true", "Denmark,true", "Denmark Copenhagen,true", ",false"})
    void isTitle_variousInputs_returnsBoolean(String word, boolean expectedResult) { // fails
        assertEquals(expectedResult, fileReader.isTitle(word));
    }


    @Test
    void getSetOfWebPages_invalidPath_throwsException() {
        boolean exceptionThrown = true;

        try {
            fileReaderNonExistent.getSetOfWebPages();
            exceptionThrown = false;
        } catch (IOException e) {
            e.printStackTrace();
            exceptionThrown = true;
        }
    }


    @Test
    void getSetOfWebPages_validPath_returnsSetContaining2WebPages() {
        boolean exceptionThrown = true;
        HashSet<WebPage> pages = new HashSet<>();

        try {
            pages = fileReader.getSetOfWebPages();
            exceptionThrown = false;
        } catch (IOException e) {
            e.printStackTrace();
            exceptionThrown = true;
        }

        assertEquals(2, pages.size());
    }
}
