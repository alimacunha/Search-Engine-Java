package searchengine;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

@SuppressWarnings("unused")

public class Main {

    private static final int PORT = 8080;

    public static void main(final String... args) throws IOException 
    {
        String filename = Files.readString(Paths.get("config.txt")).strip();
        WebServer server = new WebServer(PORT, filename);
    }
}
