import dto.HttpRequestDto;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executors;

public class Main {

  static String genericOkResponse =
      "HTTP/1.1 200 OK\r\n" +
          "Content-Length: 0\r\n"
          + "\r\n";


  public static void main(String[] args) {
    try (
        ServerSocket serverSocket = new ServerSocket(4221);
    ) {
      serverSocket.setReuseAddress(true);
      try (
          var executor = Executors.newVirtualThreadPerTaskExecutor()
      ) {
        while (true) {
          System.out.println("Refreshed.");
          Socket clientSocket = serverSocket.accept();
          System.out.println("accepted new connection");
          //Spin up a vThread for each connection
          executor.submit(() -> handleClient(clientSocket));
        }
      }
    } catch (IOException e) {
      System.out.println(e.getMessage());
    }
  }

  private static void handleClient(Socket clientSocket) {
    try (
        InputStream input = clientSocket.getInputStream(); //Input Stream from the Client to read what they sent
        OutputStream outputStream = clientSocket.getOutputStream();
        BufferedReader reader = new BufferedReader(new InputStreamReader(input));
    ) {

      HttpRequestDto parsedRequest = parseRequest(reader);
      String response = handleRouting(parsedRequest);
      outputStream.write(response.getBytes());
      outputStream.flush();

    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }


  public static HttpRequestDto parseRequest(BufferedReader reader) throws IOException {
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
    return new HttpRequestDto(method, path, version, headers);
  }

  //! TOMORROW
  //! fix the switch statement, check if it's even possible to do it in this case since we need to look for startsWith.
  //!

  public static String handleRouting(HttpRequestDto parsedRequest) {
    String path = parsedRequest.getPath();
    switch (path) {
      case "/" -> {
        return "HTTP/1.1 200 OK\r\n\r\n";
      }
      case String s when s.toLowerCase().startsWith("/echo/") -> {
        return echoEndpoint(s);
      }
      case String s when s.toLowerCase().startsWith("/user-agent") -> {
        return userAgentEndpoint(parsedRequest);
      }
      default -> {
        return "HTTP/1.1 404 Not Found\r\n\r\n";
      }
    }
  }

//  public static String formatResponse(HttpRequestDto request){
//    StringBuilder response = new StringBuilder();
//
//  }


  public static String echoEndpoint(String echoMsg) {
    echoMsg = echoMsg.substring(6);
    return
        "HTTP/1.1 200 OK\r\n" +
            "Content-Type: text/plain\r\n" +
            "Content-Length: " + echoMsg.length() + "\r\n" + "\r\n"
            + echoMsg;
  }

  public static String userAgentEndpoint(HttpRequestDto request) {
    String userAgent = request.getHeaders().get("User-Agent");
    if (userAgent == null) return "HTTP/1.1 404 Not Found\r\n\r\n";

    String response = "HTTP/1.1 200 OK\r\n" +
        "Content-Type: text/plain\r\n" +
        "Content-Length: " + userAgent.length() + "\r\n" + "\r\n"
        + userAgent;

    return response;
  }
}
