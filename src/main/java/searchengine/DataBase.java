package searchengine;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;


/**
 * This class represents a Data Base containing {@link WebPage} objects.
 * It stores an inverted index map consisting of Strings representing single words as the keys of the map, and
 * sets of {@link WebPage}s which contain the word, as the map values.
 * 
 * This class also creates a {@link FileReader} to help parsing the input file.
 * 
 * @author Amanda Cunha and Grant Johnson and Johannes Hackl and Pauli Jensen
 * @version 0.4
 */
public class DataBase {

    private HashMap<String,HashSet<WebPage>> invertedIndex;
    private FileReader reader;
    private HashSet<WebPage> pages;
    
    
    /**
     * Constructor for objects of class DataBase.
     * 
     * @param filename      The filename of the input .txt file.
     * @throws IOException  
     */
    public DataBase(String filename) throws IOException 
    {
        reader = new FileReader(filename);
        invertedIndex = new HashMap<>();

        pages = reader.getSetOfWebPages();
        createInvertedIndex();
    }


    /**
     * Create an inverted index map consisting of words (keys) 
     * and a set of the WebPages which these words can be found on (values).
     * 
     * @throws IOException
     */
    public void createInvertedIndex() throws IOException
    {  
        for(WebPage page : pages)
        {
            List<String> titleWords = Arrays.asList(page.getTitle().toLowerCase().split(" "));
            scanWebPage(page, titleWords);
            scanWebPage(page, page.getContent());
        }
    }


    /**
     * Add a WebPage to a word's value set in the inverted index map, if the WebPage contains the word. 
     * 
     * @param webPage   The WebPage object to be searched through.
     * @param words     The list of words for which to search.
     */
    public void scanWebPage(WebPage webPage, List<String> words) 
    {
        for (String word : words) {
            if(invertedIndex.containsKey(word)) {
                HashSet<WebPage> newPages = invertedIndex.get(word);
                newPages.add(webPage);
                invertedIndex.put(word, newPages);               
               } 
            
            // creates a new HashSet with one element, the page associated with word
            else { 
                HashSet<WebPage> temp = new HashSet<>();
                temp.add(webPage);
                invertedIndex.put(word, temp);
            }

        }
    }


    /**
     * Get the inverted Index map.
     * 
     * @return  The map consisting of words (keys) and a set of the WebPages which these words can be found on (values).
     */
    public HashMap<String, HashSet<WebPage>> getInvertedIndex() 
    {
        return invertedIndex;
    }


    /**
     * Get the total number of WebPages in the database.
     * 
     * @return  The size of the collection.
     */
    public int getTotalPageCount() 
    {
        return pages.size();
    }


    /**
     * Get the FileReader object.
     * 
     * @return  The FileReader object created by the DataBase.
     */
    public FileReader getReader() 
    {
        return reader;
    }


    /**
     * Get the pages List containing all WebPage objects in the database.
     * 
     * @return  The pages collection.
     */
    public HashSet<WebPage> getPages() 
    {
        return pages;
    }
}
