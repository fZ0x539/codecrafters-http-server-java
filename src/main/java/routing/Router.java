package routing;

import http.HeaderType;
import http.HttpRequest;
import http.HttpCodes;
import http.HttpResponse;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Router {
  Path directoryPath;

  public Router(Path directoryPath) {
    this.directoryPath = directoryPath;
  }

  public Path getDirectoryPath() {
    return directoryPath;
  }

  public String handleRouting(HttpRequest parsedRequest) {
    String path = parsedRequest.getPath();
    switch (path) {
      case "/" -> {
        return HttpCodes.OK_200.getResponse() + "\r\n";
      }
      case String s when s.toLowerCase().startsWith("/echo/") -> {
        return echoEndpoint(s);
      }
      case String s when s.toLowerCase().startsWith("/user-agent") -> {
        return userAgentEndpoint(parsedRequest);
      }
      case String s when s.toLowerCase().startsWith("/files/") -> {
        if (directoryPath != null) {
          return filesEndpoint(s);
        } else {
          return notFound();
        }
      }
      default -> {
        return notFound();
      }
    }
  }

  private String notFound() {
    return HttpCodes.NOT_FOUND_404.getResponse() + "\r\n";
  }


  private String echoEndpoint(String echoMsg) {
    echoMsg = echoMsg.substring(6);
    HttpResponse response = new HttpResponse();

    response.setHeader(HeaderType.CONTENT_TYPE, "text/plain");
    response.setHeader(HeaderType.CONTENT_LENGTH, String.valueOf(echoMsg.length()));
    response.setContent(echoMsg);

    return response.toString();
  }

  private String userAgentEndpoint(HttpRequest request) {
    String userAgent = request.getHeaders().get("User-Agent");
    if (userAgent == null) return "HTTP/1.1 404 Not Found\r\n\r\n";

    HttpResponse response = new HttpResponse();

    response.setHeader(HeaderType.CONTENT_TYPE, "text/plain");
    response.setHeader(HeaderType.CONTENT_LENGTH, String.valueOf(userAgent.length()));
    response.setContent(userAgent);

    return response.toString();
  }

  private String filesEndpoint(String filename) {
    try {
      String content = readFromFile(filename);
      HttpResponse response = new HttpResponse();

      response.setHeader(HeaderType.CONTENT_TYPE, "application/octet-stream");
      response.setHeader(HeaderType.CONTENT_LENGTH, String.valueOf(content.length()));
      response.setContent(content);

      return response.toString();
    } catch (FileNotFoundException e) {
      return notFound();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  private String readFromFile(String filename) throws IOException {
//      File selectedFile = new File(directoryPath.toString(), "/" + filename.substring(7) );
    Path filePath = Paths.get(directoryPath.toString(), filename.substring(7));
    if (!Files.exists(filePath))
      throw new FileNotFoundException();
    System.out.println("filePath: " + filePath);
    return Files.readString(filePath);
  }
}
