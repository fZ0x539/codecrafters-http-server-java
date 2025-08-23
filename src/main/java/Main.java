import routing.Router;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.Executors;

public class Main {

  static String genericOkResponse =
      "HTTP/1.1 200 OK\r\n" +
          "Content-Length: 0\r\n"
          + "\r\n";


  public static void main(String[] args) {
    try (
        ServerSocket serverSocket = new ServerSocket(4221);
        var executor = Executors.newVirtualThreadPerTaskExecutor()
    ) {
      Path directoryPath = parseDirectoryArg(args);
      Router router = new Router(directoryPath);
      serverSocket.setReuseAddress(true);
      while (true) {
        System.out.println("Refreshed.");
        Socket clientSocket = serverSocket.accept();
        System.out.println("accepted new connection");
        //Spin up a vThread for each connection
        executor.submit(() -> ClientHandler.handleClient(clientSocket, directoryPath, router));
      }
    } catch (IOException e) {
      System.out.println(e.getMessage());
    }
  }

  public static Path parseDirectoryArg(String[] args) {
    try {
      Path directoryPath = null;
      if (args.length >= 2 && args[0].equals("--directory")) {
        directoryPath = Paths.get(args[1]);
        if (!Files.isDirectory(directoryPath))
          throw new InvalidPathException(args[1], "Directory doesn't exist.");
      }
      return directoryPath;

    } catch (InvalidPathException e) {
      throw new RuntimeException(e);
    }
  }
}
