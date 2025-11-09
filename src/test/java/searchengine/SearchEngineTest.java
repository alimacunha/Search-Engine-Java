package searchengine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashSet;
import java.util.List;
import java.util.Set;


@TestInstance(Lifecycle.PER_CLASS)
public class SearchEngineTest {

    SearchEngine searchEngine;
    Scoring scoring;

    @BeforeAll
    void setUp() {
        try {
            searchEngine = new SearchEngine("data/enwiki-tiny.txt");
            scoring = searchEngine.getScoring();            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @ParameterizedTest
    @CsvSource({"university america austria,0", "university copenhagen,2"})
    void getGroupMatches_queryGroup_returnsCommonWebPages(String queryGroup, int appearances) 
    {
        Set<WebPage> groupMatches = searchEngine.getGroupMatches(queryGroup);
        int groupMatchesCount = groupMatches.size();

        assertEquals(appearances, groupMatchesCount);
    }

    @ParameterizedTest
    @CsvSource({"university,2", "america,1", "austria,0"})
    void getWordMatches_queryWords_returnsWebPages(String queryWord, int appearances) 
    {
        HashSet<WebPage> wordMatches = searchEngine.getWordMatches(queryWord);
        int wordMatchesCount = wordMatches.size();
        assertEquals(appearances, wordMatchesCount);
    }

    @Test
    void orderByScore_ValidQueryString_returnsCorrectOrder()
    {   
        String searchTerm = "denmark";
        List<WebPage> orderedList = searchEngine.orderByScore(searchTerm);

        for (int i = 0; i < orderedList.size() - 1; i++) {
            double currentPageScore = scoring.getTFIDF(orderedList.get(i), searchTerm.split("\\s+"));
            double nextPageScore = scoring.getTFIDF(orderedList.get(i+1), searchTerm.split("\\s+"));
            assertFalse(currentPageScore < nextPageScore);
        }
    }
}
