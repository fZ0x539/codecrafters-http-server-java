import http.HttpRequest;
import http.HttpResponse;
import routing.Router;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

import static http.HttpRequestParser.parseRequest;
import static view.ConsoleUI.printInfo;

public class ClientHandler {

  public static void handleClient(Socket clientSocket, Router router) {
    System.out.println("accepted new connection");
    try (InputStream input = clientSocket.getInputStream();
         OutputStream outputStream = clientSocket.getOutputStream();) {
      while (!clientSocket.isClosed()) {
        try {
          HttpRequest parsedRequest = parseRequest(input);
          if (parsedRequest == null)
            break;
//          printInfo("Request: " + parsedRequest);
          HttpResponse response = router.handleRouting(parsedRequest);
//          printInfo("Response: " + response);
          outputStream.write(response.getRLAndHeaderBytes());
          if(response.getBody() != null)
            outputStream.write(response.getBody());
          outputStream.flush();
          if (parsedRequest.getHeaders().get("Connection").equalsIgnoreCase("close"))
            break;
        } catch (NullPointerException e) {
          continue;
        } catch (IOException e) {
          System.err.println("Connection closed by client or error: " + e.getMessage());
          break;
        }
      }
    } catch (IOException e) {
      throw new RuntimeException(e);
    } finally {
      try {
        if (!clientSocket.isClosed())
          clientSocket.close();
      } catch (IOException e) {
        System.err.println("Error closing client socket: " + e.getMessage());
      }
    }
  }
}
