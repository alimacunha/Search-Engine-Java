package searchengine;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.sun.net.httpserver.HttpExchange;
/**
  * This class represents a Search Engine capable of processing and ranking WebPage obejcts, based on a query string.
 *  The Search Engine utilizes {@link DataBase}, {@link QueryHandler} and{@link Scoring} objects.
 *  such as query occurrences and term frequency.
 * 
 * @author Amanda Cunha and Grant Johnson and Johannes Hackl and Pauli Jensen
 * @version 0.6
 */
public class SearchEngine {

    static final Charset CHARSET = StandardCharsets.UTF_8;

    private DataBase database;
    private QueryHandler queryHandler;
    private Scoring scoring;

    private String queryString;

    /**
     * Constructs a SeachEngine instance using the filename file to initialise the database and scoring class.
     *
     * @param filename The name of the file containing the data for initialisation of the Search Engine.
     * @throws IOException
     */
    public SearchEngine(String filename) throws IOException
    {
        database = new DataBase(filename);
        queryHandler = new QueryHandler();
        scoring = new Scoring(database);
    }

    
    /**
     * Order Web Page objects by their scores, based on a given query string.
     * 
     * @param queryString The String query used to search and compute relevance scores.
     * @return A list of WebPage objects sorted by their score in descending order.
     */
    public List<WebPage> orderByScore(String queryString)
    {   
        HashMap<WebPage,Double> matches = createWebPagesScoreMap(queryString);
       
        List<WebPage> sortedWebpages = matches.entrySet()
            .stream()
            .sorted((Map.Entry.comparingByValue()))
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());

        Collections.reverse(sortedWebpages);
        
        return sortedWebpages;
    }


    /**
     * Creates a mapping of the Web Pages to their calculated scored, based on the query searched.
     * 
     * @param queryString The query used to calculate the scores of the WebPage object.
     * @return A HashMap where keys are WebPage objects and values are the relevance scores, represented as a double.
     */
    public HashMap<WebPage,Double> createWebPagesScoreMap(String queryString)
    {  
        HashMap<WebPage,Double> pageScore = new HashMap<>();        

        for (String queryGroup : queryHandler.splitByOR(queryString)) 
        {
            Set<WebPage> groupCommonWebPages = getGroupMatches(queryGroup);
            String[] words = queryHandler.splitBySpace(queryGroup);

            pageScore = scoring.populateMapWithScore(pageScore, groupCommonWebPages, words);
        }   
        
        return pageScore;
    }

    
    /**
     * Retrieves WebPage objects that match a group of query words.
     * 
     * @param queryGroup A String containing multiple words,extraced from the multi-entry query string, separated by "OR".
     * @return A Set of WebPage objects matching the query group.
     */
    public Set<WebPage> getGroupMatches(String queryGroup) 
    {
        HashSet<HashSet<WebPage>> groupMatches = new HashSet<>();

        queryGroup = queryGroup.toLowerCase();

        for (String word : queryHandler.splitBySpace(queryGroup)) {
            groupMatches.add(getWordMatches(word));
        }

        Set<WebPage> groupCommonWebPages = queryHandler.getCommonWebPages(groupMatches);
        
        return groupCommonWebPages;
    }


    /**
     * Returns WebPage objects that match a single query string.
     * 
     * @param queryWord The word to search for in the inverted index.
     * @return A HashSet of WebPage objects matching the query.
     */
    public HashSet<WebPage> getWordMatches(String queryWord) 
    {
        HashSet<WebPage> wordMatches = database.getInvertedIndex().getOrDefault(queryWord.toLowerCase(), new HashSet<>());
        return wordMatches;
    }


    /**
     * Handles the HTTP search request.
     * 
     * @param webServer The WebServer used to send responses.
     * @param io The HttpExchange object containing request details.
     */
    void search(WebServer webServer, HttpExchange io) 
    {   
        this.queryString = URLDecoder.decode(io.getRequestURI().getRawQuery().split("=")[1], StandardCharsets.UTF_8);

        var response = new ArrayList<String>();
        List<WebPage> sortedPagesByScore = orderByScore(queryString);

        for (var page : sortedPagesByScore)
        {
            response.add(String.format("{\"url\": \"%s\", \"title\": \"%s\"}",
                                       page.getUrl().substring(6), page.getTitle()));
        }

        var bytes = response.toString().getBytes(CHARSET);
        webServer.respond(io, 200, "application/json", bytes);
    }


    /**
     * Returns the scoring object used for calculating the score of the WebPages.
     * 
     * @return The Scoring object used in this Search Engine.
     */
    public Scoring getScoring() 
    {
        return scoring;
    }    
}
