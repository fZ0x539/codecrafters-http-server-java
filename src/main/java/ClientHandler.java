import http.HttpRequest;
import http.HttpResponse;
import routing.Router;

import java.io.*;
import java.net.Socket;
import java.nio.file.Path;

import static http.HttpRequestParser.parseRequestBytes;

public class ClientHandler {

  public static void handleClient(Socket clientSocket, Router router) {
    try (
        InputStream input = clientSocket.getInputStream(); //Input Stream from the Client to read what they sent
        OutputStream outputStream = clientSocket.getOutputStream();
    ) {

      HttpRequest parsedRequest = parseRequestBytes(input);
      HttpResponse response = router.handleRouting(parsedRequest);
      outputStream.write(response.getRLAndHeaderBytes());
      outputStream.write(response.getBody());
      outputStream.flush();

    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}
