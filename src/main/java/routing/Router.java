package routing;

import http.HttpCodes;
import http.HttpRequest;
import http.HttpResponse;
import middleware.CompressionHandler;
import routing.endpoint.*;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class Router {
  Path directoryPath;
  Map<String, Endpoint> endpoints;
  CompressionHandler compressionHandler;

  public Router(Path directoryPath) {
    this.directoryPath = directoryPath;
    endpoints = new HashMap<>();
    endpoints.put("", new Index());
    endpoints.put("echo", new Echo());
    endpoints.put("files", new HandleFiles(getDirectoryPath()));
    endpoints.put("user-agent", new UserAgent());
  }

  public Path getDirectoryPath() {
    return directoryPath;
  }

  public HttpResponse handleRouting(HttpRequest parsedRequest) {
    compressionHandler = new CompressionHandler();

    String[] paths = parsedRequest.parsePathname();
    Endpoint endpoint = endpoints.get(paths[0]);
    System.out.println(paths[0]); //* PRINT CURRENT ROUTE

    if (endpoint != null) {
      HttpResponse response = endpoint.controller(parsedRequest);
      return compressionHandler.apply(parsedRequest, response);
    } else
      return notFound();
  }

  private HttpResponse notFound() {
    return new HttpResponse(HttpCodes.NOT_FOUND_404.getResponse() + "\r\n");
  }
}
