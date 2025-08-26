package http;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class HttpRequestParser {


  //! Temporary solution, reads one character at a time and checks where the headers end, then if POST reads the body.
  //! Suitable for this challenge, horrible for performance on a larger scale. Will likely continue on the above WIP later on
//  public static HttpRequest parseRequestBytes(InputStream inputStream) throws IOException {
//    if(inputStream.available() == 0)
//      return null;
//
//    StringBuilder headerBuffer = new StringBuilder();
//    int character;
//
//    // Read until we find \r\n\r\n
//    while ((character = inputStream.read()) != -1) {
//      headerBuffer.append((char) character);
//      if (character == '\n')
//        if (headerBuffer.toString().endsWith("\r\n\r\n")) {
//          break;
//        }
//    }
//
//    String headersString = headerBuffer.toString();
//    String[] headersArray = headersString.split("\r\n");
//
//    String[] requestLine = headersArray[0].split(" ");
//    String method = requestLine[0];
//    String path = requestLine[1];
//    String version = requestLine[2];
//
//    HttpRequest request = new HttpRequest(method, path, version);
//    Map<String, String> headers = new HashMap<>();
//    for (int i = 1; i < headersArray.length; i++) {
//      int idx = headersArray[i].indexOf(":");
//      String headerName = headersArray[i].substring(0, idx).trim();
//      String headerValue = headersArray[i].substring(idx + 1).trim();
//      headers.put(headerName, headerValue);
//    }
//    request.setHeaders(headers);
//
//    if (method.equals("POST")) {
//      int contentLength = Integer.parseInt(headers.get("Content-Length"));
//      ByteArrayOutputStream bodyBuffer = new ByteArrayOutputStream();
//      byte[] body = new byte[contentLength];
//      int bytesRead = inputStream.read(body);
//      bodyBuffer.write(body, 0, contentLength);
//      System.out.println("BodyBuffer: " + bodyBuffer.toString(StandardCharsets.UTF_8));
//      request.setBody(bodyBuffer.toString(StandardCharsets.UTF_8));
//    }
//
//    return request;
//  }


  @SuppressWarnings("D")
  public static HttpRequest parseRequest(InputStream input) throws IOException {
    BufferedReader reader = new BufferedReader(new InputStreamReader(input));

    String requestLine = reader.readLine();
    if (requestLine == null || requestLine.isEmpty()) {
      return null;
    }


    String[] parts = requestLine.split(" ");
    if (parts.length != 3) {
      throw new IOException("Invalid request line: " + requestLine);
    }

    String method = parts[0];
    String path = parts[1];
    String version = parts[2];

    var request = new HttpRequest(method, path, version);

    Map<String, String> headers = parseHeaders(reader);
    request.setHeaders(headers);

    if(method.equalsIgnoreCase("POST")){
      String body = parseBody(reader, headers);
      request.setBody(body);
    }


    return request;
  }

  private static Map<String, String> parseHeaders(BufferedReader reader) {
    Map<String, String> headers = new HashMap<>();
    try {
      String headerLine;
      while ((headerLine = reader.readLine()) != null && !headerLine.isEmpty()) {
        int colonIndex = headerLine.indexOf(':');
        if (colonIndex > 0) {
          String headerName = headerLine.substring(0, colonIndex).trim();
          String headerValue = headerLine.substring(colonIndex + 1).trim();
          headers.put(headerName, headerValue);
        }
      }
      return headers;
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }


  private static String parseBody(BufferedReader reader, Map<String, String> headers) {
    try {
      String body = "";
      if (headers.containsKey("Content-Length")) {
        int contentLength = Integer.parseInt(headers.get("Content-Length"));
        if (contentLength > 0) {
          char[] bodyChars = new char[contentLength];
          int totalBytesRead = 0;

          while (totalBytesRead < contentLength) {
            int bytesRead = reader.read(bodyChars, totalBytesRead, contentLength - totalBytesRead);
            if (bytesRead == -1) {
              throw new IOException("Expected " + contentLength + " bytes, but read " + bytesRead);
            }
            totalBytesRead += bytesRead;
          }
          body = new String(bodyChars);
          return body;
        }
      }
      return "";
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }


}
