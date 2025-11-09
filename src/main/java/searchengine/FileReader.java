package searchengine;

import java.io.FileNotFoundException;
import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Paths;

import java.util.HashSet;
import java.util.List;


/**
 * This class represents a File Reader. 
 * It parses an input txt file, checks its entries for their validity,
 * creates {@link WebPage} objects and creates sets of WebPage objects.
 * 
 * @author Amanda Cunha and Grant Johnson and Johannes Hackl and Pauli Jensen
 * @version 0.2
 */
public class FileReader {
    
    private String filename;
    

    /**
     * Constructor for objects of class FileReader.
     * 
     * @param filename      The filename of the input .txt file.
     * @throws IOException
     */
    public FileReader(String filename) throws IOException
    {
        this.filename = filename;
    }


    /**
     * Parse the .txt file.
     * 
     * @return  A set containing WebPage objects.
     * @throws IOException
     */
    public HashSet<WebPage> getSetOfWebPages() throws IOException 
    {
        try { 
            List<String> lines = Files.readAllLines(Paths.get(filename));
            return createSetOfWebPages(lines);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return new HashSet<>();
        }
    }


    /**
     * Create WebPage objects and add them to a set of WebPage objects.
     * 
     * @param lines A list of String objects which represent WebPages,
     *              consisting of a URL, title and words.
     * @return  A set of WebPage objects.
     */
    private HashSet<WebPage> createSetOfWebPages(List<String> lines) 
    {
        HashSet<WebPage> pages = new HashSet<>(); 
        int lastIndex = lines.size();

        for (var i = lines.size()-1 ; i >= 0 ; i--) {
            if (lines.get(i).startsWith("*PAGE")) {
                List<String> sublist = lines.subList(i,lastIndex);                    

                if(hasCorrectContent(sublist)){
                    pages.add(createWebPage(lines, lastIndex, i, sublist));
                }
                lastIndex = i;
            }
        }
        return pages;
    }
    

    /**
     * Create a WebPage object.
     * 
     * @param lines     A list of String objects which represent WebPages,
     *                  consisting of a URL, title and words.
     * @param lastIndex The last line index (exclusive), which indicates the final 
     *                  row (the last word) of this web page in the data file.
     * @param i         The first line index (inclusive), which indicates the beginning
     *                  (the URL) of the web page in the data file.
     * @param sublist   A list of all lines relating to this web page. Starting with the URL,
     *                  followed by a title row and subsequently all of the web page's words.
     * @return          The newly created WebPage object.
     */
    private WebPage createWebPage(List<String> lines, int lastIndex, int i, List<String> sublist) {
        String url = sublist.get(0);
        String title = sublist.get(1);
        List<String> words = lines.subList(i+2, lastIndex);
        return new WebPage(url,title,words);
    }

    
    /**
     * Check if the given content - a list of String objects - has the correct format.
     * The row after the row containing "PAGE: URL" must be the title, which can consist of either 
     * one or multiple words. All following lines must be single words.
     * 
     * @param content   A list of String objects representing the content of one web page.
     * @return          True, if the content has the correct format.
     */
    public boolean hasCorrectContent(List<String> content)
    {
        boolean isValidEntry = true;
        int pageLineSize = content.size();

        if(pageLineSize >= 3){
            if(isTitle(content.get(1))){
                for (String word : content.subList(2, content.size())) {
                    if(!isOneWord(word)) {
                        isValidEntry = false;
                    }
                }
            } else {isValidEntry = false;}   
        } else {isValidEntry = false;}

        return isValidEntry; 
    }


    /**
     * Check if the given string has the correct formatting of a title - the string object 
     * is not null and not an empty string.
     * 
     * @param word  The string to be checked.
     * @return      True, if the string is not null and not an empty string.
     */
    public boolean isTitle(String word) 
    {
        if (word == null || word.isEmpty()) {
            return false;
        }
        // char firstChar = word.charAt(0);
        // return Character.isUpperCase(firstChar);
        return true;
    }


    /**
     * Check if the given string is a single word and is not null and not empty.
     * @param word  The string to be checked.
     * @return      True, if the string is a single word, not null and not an empty string.
     */
    public boolean isOneWord(String word)
    {
        if(word.equals(null) || word.isEmpty()) {
            return false;
        } else {
            int wordNum = word.trim().split("\\s+").length;
            if(wordNum != 1){
                return false;
            }
        }
        return true;
    }
}
