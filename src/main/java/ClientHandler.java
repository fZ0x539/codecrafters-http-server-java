import http.HttpRequest;
import routing.Router;

import java.io.*;
import java.net.Socket;
import java.nio.file.Path;

import static http.HttpRequestParser.parseRequestBytes;

public class ClientHandler {

  public static void handleClient(Socket clientSocket, Path directoryPath, Router router) {
    try (
        InputStream input = clientSocket.getInputStream(); //Input Stream from the Client to read what they sent
        OutputStream outputStream = clientSocket.getOutputStream();
//        BufferedReader reader = new BufferedReader(new InputStreamReader(input));
    ) {

      HttpRequest parsedRequest = parseRequestBytes(input);
      String response = router.handleRouting(parsedRequest);
      outputStream.write(response.getBytes());
      outputStream.flush();

    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}
