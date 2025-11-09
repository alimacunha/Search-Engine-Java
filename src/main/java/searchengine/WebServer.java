package searchengine;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
/**
  * This class represents a WebServer that handles HTTP requests.
 *	It initialises the server and handles requests.
 *  The WebServer utilizes an instance of {@link SearchEngine} to handle the search related functionalities.
 *  
 * 
 * @author Amanda Cunha and Grant Johnson and Johannes Hackl and Pauli Jensen
 * @version 0.4
 */
public class WebServer {

	private static final int BACKLOG = 0;
	private static final Charset CHARSET = StandardCharsets.UTF_8;

	private HttpServer server;
	private SearchEngine searchEngine;

	/**
	 * Construct a WebServer instance.
	 * 
	 * @param port The port number the server will utilise.
	 * @param filename	The file path used by the SearchEngine.
	 * @throws IOException	if there is an issue when setting up the server.
	 */
	WebServer(int port, String filename) throws IOException
	{
		this.searchEngine = new SearchEngine(filename);
		setupServer(port);
		printWebServerInfo(port);
	}


	/**
	 * Sets up the HTTP server and defines the context for different request paths.
	 * 
	 * @param port The port number the server will utilise.
	 * @throws IOException if there is an issue creating the server.
	 */
	private void setupServer(int port) throws IOException
	{
		server = HttpServer.create(new InetSocketAddress(port), BACKLOG);
		server.createContext("/", io -> respond(io, 200, "text/html", getFile("web/index.html")));
		server.createContext("/search", io -> searchEngine.search(this, io));
		server.createContext(
				"/favicon.ico", io -> respond(io, 200, "image/x-icon", getFile("web/favicon.ico")));
		server.createContext(
				"/code.js", io -> respond(io, 200, "application/javascript", getFile("web/code.js")));
		server.createContext(
				"/style.css", io -> respond(io, 200, "text/css", getFile("web/style.css")));
		server.start();
	}


	/**
	 * Stops the HTTP server.
	 * 
	 */
	public void stopHttpServer()
	{
		server.stop(0);
	}


	/**
	 * Returns the HttpServer instance.
	 * 
	 * @return the HttpServer instance.
	 */	
	public HttpServer getHttpServer()
	{
		return server;
	}


	/**
	 * Prints information about the WebServer.
	 * 
	 * @param port The port number the server is utilising.
	 */
	private void printWebServerInfo(int port) 
	{
		String msg = " WebServer running on http://localhost:" + port + " ";
		System.out.println("╭" + "─".repeat(msg.length()) + "╮");
		System.out.println("│" + msg + "│");
		System.out.println("╰" + "─".repeat(msg.length()) + "╯");
	}


	/**
	 * Read the content of a file from a specified path.
	 * 
	 * @param filename The path to the file.
	 * @return	The file content as a byte array or an empty byte array if the file cannot be read.
	 */
	byte[] getFile(String filename)
	{
		try {
			return Files.readAllBytes(Paths.get(filename));
		} catch (IOException e) {
			e.printStackTrace();
			return new byte[0];
		}
	}


	/**
	 * Send a response to the client for a HTTP request.
	 * 
	 * @param io 	The HttpExchange instance representing the request.
	 * @param code	The Http status code.
	 * @param mime	The MIME type of the response content.
	 * @param response	The response content as byte array.
	 */
	void respond(HttpExchange io, int code, String mime, byte[] response) 
	{
		try {
			io.getResponseHeaders()
					.set("Content-Type", String.format("%s; charset=%s", mime, CHARSET.name()));
			io.sendResponseHeaders(200, response.length);
			io.getResponseBody().write(response);
		} catch (Exception e) {
		} finally {
			io.close();
		}
	}
}
