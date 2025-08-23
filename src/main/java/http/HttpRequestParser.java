package http;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class HttpRequestParser {


  public static HttpRequest parseRequest(BufferedReader reader) throws IOException {
    String requestLine = reader.readLine();
    String[] parts = requestLine.split(" ");

    String method = parts[0];
    String path = parts[1];
    String version = parts[2];


    Map<String, String> headers = new HashMap<>();
    for (String inputLine; ((inputLine = reader.readLine()) != null && !inputLine.isEmpty()); ) {
      int idx = inputLine.indexOf(":");
      String name = inputLine.substring(0, idx).trim();
      String value = inputLine.substring(idx + 1).trim();
//      if(name.equals("User-Agent"))
//        System.out.println("Value: " + value  + "\nLength: " + value.length());
      headers.put(name, value);
    }
    return new HttpRequest(method, path, version, headers);
  }
}
