package searchengine;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;


/**
 * This class represents a Query Handler, managing tasks related to the query string.
 * 
 * @author Amanda Cunha and Grant Johnson and Johannes Hackl and Pauli Jensen
 * @version 0.2
 */
public class QueryHandler {
    
    /**
     * Constructor for objects of class QueryHandler.
     */
    public QueryHandler() {
        
    }


    /**
     * Split the given string by white spaces between characters.
     * 
     * @param input The string object to be split.
     * @return      A string array containing the individual words of the input string.
     */
    public String[] splitBySpace(String input) 
    {
        if (input.isEmpty()) {
            return new String[]{};  
        }

        String[] words = input.trim().split("\\s+");
        return words;
    }


    /**
     * Split the given string by the capital characters "OR".
     * 
     * @param input The string object to be split.
     * @return      A string array containing the individual string groups (consisting of one or multiple words)
     *              separated by OR of the input string.
     */
    public String[] splitByOR(String input) 
    {   
        if (input.isEmpty()) {
            return new String[]{};  
        }

        String[] queries = input.trim().split("OR");
        return queries;
    }


    /**
     * Get the intersection of multiple sets of WebPage objects.
     * 
     * @param webPages  A set containing multiple sets of WebPage objects.
     * @return          The intersection of all sets (a.k.a. all WebPage objects in common).
     */
    public Set<WebPage> getCommonWebPages(HashSet<HashSet<WebPage>> webPages)
    {
        if (webPages.size() == 0) {
            return new HashSet<>(); 
        }

        Iterator<HashSet<WebPage>> it = webPages.iterator();
        HashSet<WebPage> commonPages = new HashSet<>(it.next());
    
        while (it.hasNext()) {
            commonPages.retainAll(it.next());
            if (commonPages.size() == 0) {
                break; 
            }
        }
        return commonPages;
    }    
}
