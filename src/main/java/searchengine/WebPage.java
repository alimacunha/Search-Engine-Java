package searchengine;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
/**
  * This class represents a webpage with a title, URL, and content.
 *  This class provides methods to analyse the WebPage's content and title,
 *  such as query occurrences and term frequency.
 * 
 * @author Amanda Cunha and Grant Johnson and Johannes Hackl and Pauli Jensen
 * @version 0.3
 */
public class WebPage {
    
    
    private final String title;
    private final String url;
    private final List<String> content;

    /**
     * Constructor for objects of class WebPage.
     * 
     * @param url The URL of the webpage.
     * @param title The title of the webpage.
     * @param content The content of the webpage.
     */
    public WebPage(String url, String title, List<String> content) {
        this.url = url;
        this.title = title;
        this.content = content;
    }


    /**
     * Check if a WebPage object contains the String Query in it´s content or title.
     * 
     * @param queryString The search query String to check for within the WebPage.
     * @return true when WebPage contains the query String, and false when WebPage doesn´t contain the query String.
     */
    public boolean doesWebPageContainQuery(String queryString)
    {
        if(title.equals(queryString)) return true;

        for(String word : content)
        {
            if(word.equals(queryString))
            {
                return true;
            }
        }
        return false;
    }


    /**
     * Return the title of the WebPage object.
     * 
     * @return Title of the WebPage object.
     */
    public String getTitle() {
        return title;
    }


    /**
     * Return the Url of the WebPage object.
     * 
     * @return URL of the WebPage object.
     */
    public String getUrl() {
        return url;
    }

    
    /**
     * Return the content of the WebPage object.
     * 
     * @return Content of the WebPage object as a List of String objects.
     */
    public List<String> getContent() {
        return content;
    }


    /**
     * Override the hashCode method from the Object Class.
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((title == null) ? 0 : title.hashCode());
        result = prime * result + ((url == null) ? 0 : url.hashCode());
        result = prime * result + ((content == null) ? 0 : content.hashCode());
        return result;
    }


    /**
     * Override the equals method from the Object Class.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        WebPage other = (WebPage) obj;
        if (title == null) {
            if (other.title != null)
                return false;
        } else if (!title.equals(other.title))
            return false;
        if (url == null) {
            if (other.url != null)
                return false;
        } else if (!url.equals(other.url))
            return false;
        if (content == null) {
            if (other.content != null)
                return false;
        } else if (!content.equals(other.content))
            return false;
        return true;
    }


    /**
     * Calculate the total word count of a WebPage object.
     * 
     * @return double containing the total word count of a WebPage object.
     */
    private double getTotalWordCount() 
    {
        double total = title.split(" ").length + content.size();
        return total;
    }


    /**
     * Calculate the total occurences of a String in a WebPage object, including both the occurences 
     * in its title and in its content.
     * 
     * @param word The word to count occurrences of in the WebPage object.
     * @return  A double representing the amount of occurences of the word in the WebPage object.
     */

    private double getWordInstanceCount(String word)
    {
        double occurencesContent = Collections.frequency(content, word);
        double occurencesTitle = Collections.frequency(Arrays.asList(title.toLowerCase().split(" ")), word);
        return occurencesContent + occurencesTitle;
    }


    /**
     * Calculate Term Frequency of a String in a WebPage object.
     * 
     * @param word The word to calculate the Term Frenquency in the WebPage object.
     * @return A double representing the term frequency, calculated as the word's occurrence count divided by the total word count.
     */
    public double calculateTermFrequency(String word)
    {
        double tf = getWordInstanceCount(word) / getTotalWordCount();
        return tf;
    }
}
