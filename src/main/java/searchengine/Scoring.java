package searchengine;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;


/**
 * This class represents a Scoring Manager.
 * The Scoring class utilizes {@link DataBase} to calculate TermFrequency and InverseDocumentFrequency scores for WebPages and query Strings.
 * Additionally, the class creates a map assigning a 'pageScore' to every {@link WebPage} object which matches the query.
 * 
 * @author Amanda Cunha and Grant Johnson and Johannes Hackl and Pauli Jensen
 * @version 0.2
 */
public class Scoring {

    private DataBase database;    
    
    /**
     * Constructor for objects of class Scoring.
     * 
     * @param database  The database to be used for the calculation of the IDF (inverse document frequency) score.
     */
    public Scoring(DataBase database)
    {
        this.database=database;
    }


    /**
     * Add WebPage--Score (key--value) pairs to the pageScore map. The entry will only be overwritten, 
     * if the newly calculated score is higher than any score that might have been assigned
     * to this WebPage previously.
     * 
     * @param pageScore             The map containing pages with scores for the query.
     * @param groupCommonWebPages   The intersection of WebPage objects which match the query group (split by OR, if applicable).
     * @param words                 The words contained in the query group to be used to calculate the scores.
     * @return                      A map containing WebPage--Score (key--value) pairs.
     */
    public HashMap<WebPage, Double> populateMapWithScore (HashMap<WebPage, Double> pageScore, Set<WebPage> groupCommonWebPages, String[] words) 
    {
        double score = 0;
        for (WebPage page : groupCommonWebPages) {

            // -----------------------------------------------------------------------------
            // CHOOSE SCORING METHOD HERE BY COMMENTING OUT ONE OF THE TWO OPTIONS BELOW:
                // score = getTF(page, words);
                score = getTFIDF(page, words);
            // -----------------------------------------------------------------------------

            if (pageScore.containsKey(page)) {

                if (pageScore.get(page) < score) {
                    pageScore.put(page, score);
                }
            } else {
                pageScore.put(page,score);
            }                
        }
        return pageScore;
    }

    
    /**
     * Get the Term Frequency score for a WebPage for a query group.
     * 
     * @param page  The WebPage for which to calculate the TF score.
     * @param words An array of string objects, which represent words in the query group.
     * @return      The combined Term Frequency score of all words, for the specific WebPage as a double.
     */
    public double getTF(WebPage page, String[] words)
    {   
        double pageScore = 0;
        for (String word : words) {
            pageScore += page.calculateTermFrequency(word);
        }
        return pageScore;
    }


    /**
     * Get the TermFrequency--InverseDocumentFrequency score for a WebPage for a query group.
     * 
     * @param page  The WebPage for which to calculate the TF-IDF score.
     * @param words An array of string objects, which represent words in the query group.
     * @return      The combined TermFrequency--InverseDocumentFrequency score of all words, for the specific WebPage as a double.
     */
    public double getTFIDF(WebPage page, String[] words)
    {
        double pageScore = 0;
        for (String word : words) {
            pageScore += page.calculateTermFrequency(word) * calculateIDF(word);
        }
        return pageScore;
    }


    /**
     * Calculate the Inverse Document Frequency score for a specific word.
     * 
     * @param queryWord A string object representing a word from the query.
     * @return          The Inverse Document Frequency score for the specific word as a double.
     */
    public double calculateIDF(String queryWord)
    {
        int numberOfMatches= database.getInvertedIndex().getOrDefault(queryWord.toLowerCase(), new HashSet<>()).size(); 
        int totalPageCount = database.getTotalPageCount();
        double idf = Math.log(totalPageCount / (1 + numberOfMatches)); 
        return idf;
    }    
}
