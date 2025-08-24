package http;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class HttpRequestParser {

  public static HttpRequest parseRequest(BufferedReader reader, InputStream inputStream) throws IOException {
    String requestLine = reader.readLine();
    String[] parts = requestLine.split(" ");

    String method = parts[0];
    String path = parts[1];
    String version = parts[2];
    String body = "";

    var httpRequest = new HttpRequest(method, path, version);
    StringBuilder bodybuilder = new StringBuilder();


    Map<String, String> headers = new HashMap<>();
    int idx;
    for (String inputLine; ((inputLine = reader.readLine()) != null && !inputLine.isEmpty()); ) {
      idx = inputLine.indexOf(":");
//      if (inputLine.equals("\r\n")) {
//        break;
//      }
      String name = inputLine.substring(0, idx).trim();
      String value = inputLine.substring(idx + 1).trim();
//      if(name.equals("User-Agent"))
//        System.out.println("Value: " + value  + "\nLength: " + value.length());
      headers.put(name, value);
    }
    httpRequest.setHeaders(headers);

    //set the body if not
    if (!method.equals("GET")) {
//      String bodyLine = reader.readLine();
//      if(bodyLine != null && !bodyLine.isEmpty())
//        httpRequest.setBody(bodyLine);
//      for (String bodyLine; ((bodyLine = reader.readLine()) != null && !bodyLine.isEmpty()); ) {
//        bodybuilder.append(bodyLine);
//      }
      String contentLengthString = headers.get("Content-Length");
      int contentLength = Integer.parseInt(contentLengthString);
      System.out.println("Content length string: " + contentLengthString);
      System.out.println("Content length integer: " + contentLength);
      byte[] bodyBytes = new byte[contentLength];
      int totalRead = 0;
      while (totalRead < contentLength) {
        System.out.println("Expecting " + contentLength + " bytes for body");
        int bytesRead = inputStream.read(bodyBytes, totalRead, contentLength - totalRead);
        System.out.println("Read " + totalRead);
        if (bytesRead == -1) {
          throw new IOException("Unexpected end of stream");
        }
        totalRead += bytesRead;
      }
      body = new String(bodyBytes, StandardCharsets.UTF_8);
      System.out.println("body: " + body);
    }


    httpRequest.setBody(body);

    return httpRequest;
  }


//  public static HttpRequest parseRequestBytes(InputStream inputStream) throws IOException {
//    byte[] temp = new byte[1024]; // 1KiB
//    ByteArrayOutputStream headerBuffer = new ByteArrayOutputStream(1024); // 1KiB initial size
//    ByteArrayOutputStream contentBuffer = new ByteArrayOutputStream(1024); // 1KiB initial size
//    int state = 0; //State machine: 0=no match, 1=\r, 2=\r\n, 3=\r\n\r, 4=\r\n\r\n
//
//    for (int bytesRead; ((bytesRead = inputStream.read(temp)) != -1); ) {
//
//      System.out.println("Bytes read: " + bytesRead);
//
//      // Check the new chunk for \r\n\r\n
//      for (int i = 0; i < bytesRead; i++) {
//        byte b = temp[i];
//        if (b == '\r') {
//          if (state == 0 || state == 2) state++;
//          else state = 1; // Reset to 1 if we see \r after something else
//        } else if (b == '\n' && (state == 1 || state == 3)) {
//          state++;
//        } else {
//          state = 0; // Reset if we see any other character
//        }
//
//        //* Found \r\n\r\n!
//        if (state == 4) {
//          byte[] headerSplit = Arrays.copyOfRange(temp, 0, i);
//          byte[] contentSplit = Arrays.copyOfRange(temp, headerSplit.length, bytesRead);
//          headerBuffer.write(headerSplit, 0, headerSplit.length);
//          contentBuffer.write(contentSplit, 0, contentSplit.length);
//          break;
//        }
//      }
//      if (state == 4) break;
//    }
//    String headerString = headerBuffer.toString();
//    System.out.println("HeaderBuffer: " + headerString);
//    String contentString = contentBuffer.toString();
//    System.out.println("HeaderBuffer: " + contentString);
//    return null;
//  }


//  @SuppressWarnings("D")
//  public static HttpRequest parseRequestBytes(InputStream inputStream) throws IOException {
//    ByteArrayOutputStream headerBuffer = new ByteArrayOutputStream();
//    byte[] temp = new byte[1024];
//    int state = 0;
//    boolean foundEnd = false;
//    int bytesRead;
//
//    // Read until we find the end of headers (\r\n\r\n)
//    while (!foundEnd && (bytesRead = inputStream.read(temp)) != -1) {
//      for (int i = 0; i < bytesRead; i++) {
//        byte b = temp[i];
//        headerBuffer.write(b);
//
//        // State machine for \r\n\r\n
//        if (b == '\r') {
//          if (state == 0 || state == 2) state++;
//          else state = 1;
//        } else if (b == '\n') {
//          if (state == 1 || state == 3) state++;
//          else state = 0;
//        } else {
//          state = 0;
//        }
//
//        if (state == 4) {
//          foundEnd = true;
//          break;
//        }
//      }
//    }
//
//    // Convert headers to string and parse
//    String headerText = headerBuffer.toString();
//    String[] headerLines = headerText.split("\r\n");
//
//    // Parse first line (GET / HTTP/1.1)
//    String[] requestLineParts = headerLines[0].split(" ");
//    String method = requestLineParts[0];
//    String path = requestLineParts[1];
//    String version = requestLineParts[2];
//
//    // Parse headers into key-value pairs
//    Map<String, String> headers = new HashMap<>();
//    for (int i = 1; i < headerLines.length; i++) {
//      String[] parts = headerLines[i].split(":", 2);
//      if (parts.length == 2) {
//        headers.put(parts[0].trim(), parts[1].trim());
//      }
//    }
//
//    // Get Content-Length
//    int contentLength = 0;
//    if (headers.containsKey("Content-Length")) {
//      contentLength = Integer.parseInt(headers.get("Content-Length"));
//    }
//
//    // Read the body exactly
//    ByteArrayOutputStream bodyBuffer = new ByteArrayOutputStream();
//    if (contentLength > 0) {
//      byte[] bodyBytes = new byte[contentLength];
//      int totalRead = 0;
//
//      while (totalRead < contentLength) {
//        bytesRead = inputStream.read(bodyBytes, totalRead, contentLength - totalRead);
//        if (bytesRead == -1) break;
//        totalRead += bytesRead;
//      }
//      bodyBuffer.write(bodyBytes, 0, totalRead);
//    }
//
//    String body = bodyBuffer.toString();
//    var request = new HttpRequest(method,path, version);
//    request.setHeaders(headers);
//    request.setBody(body);
//    System.out.println(request);
//    return request;
//  }



  //! Temporary solution, reads one character at a time and checks where the headers end, then if POST reads the body.
  //! Suitable for this challenge, horrible for performance on a larger scale. Will likely continue on the above WIP later on
  public static HttpRequest parseRequestBytes(InputStream inputStream) throws IOException {
    StringBuilder headerBuffer = new StringBuilder();
    int character;

    // Read until we find \r\n\r\n
    while ((character = inputStream.read()) != -1) {
      headerBuffer.append((char) character);
      if (character == '\n')
        if (headerBuffer.toString().endsWith("\r\n\r\n")) {
          break;
        }
    }

    String headersString = headerBuffer.toString();
    String[] headersArray = headersString.split("\r\n");

    String[] requestLine = headersArray[0].split(" ");
    String method = requestLine[0];
    String path = requestLine[1];
    String version = requestLine[2];

    HttpRequest request = new HttpRequest(method, path, version);
    Map<String, String> headers = new HashMap<>();
    for (int i = 1; i < headersArray.length; i++) {
      int idx = headersArray[i].indexOf(":");
      String headerName = headersArray[i].substring(0, idx).trim();
      String headerValue = headersArray[i].substring(idx + 1).trim();
      headers.put(headerName, headerValue);
    }
    request.setHeaders(headers);

    if (method.equals("POST")) {
      int contentLength = Integer.parseInt(headers.get("Content-Length"));
      ByteArrayOutputStream bodyBuffer = new ByteArrayOutputStream();
      byte[] body = new byte[contentLength];
      int bytesRead = inputStream.read(body);
      bodyBuffer.write(body, 0, contentLength);
      System.out.println("BodyBuffer: " + bodyBuffer.toString(StandardCharsets.UTF_8));
      request.setBody(bodyBuffer.toString(StandardCharsets.UTF_8));
    }

    return request;
  }
}
