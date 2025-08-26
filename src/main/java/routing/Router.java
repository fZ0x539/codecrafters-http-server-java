package routing;

import http.HttpCodes;
import http.HttpRequest;
import http.HttpResponse;
import middleware.CompressionHandler;
import middleware.Filter;
import routing.endpoint.*;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static view.ConsoleUI.printWarn;

public class Router {
  private final Path directoryPath;
  private final Map<String, Endpoint> endpoints;
  private final Filter filter;

  public Router(Path directoryPath) {
    this.directoryPath = directoryPath;
    endpoints = new HashMap<>();
    endpoints.put("", new Index());
    endpoints.put("echo", new Echo());
    endpoints.put("files", new HandleFiles(getDirectoryPath()));
    endpoints.put("user-agent", new UserAgent());
    filter = new Filter();
  }

  public Path getDirectoryPath() {
    return directoryPath;
  }

  public HttpResponse handleRouting(HttpRequest parsedRequest) {

    String[] paths = parsedRequest.parsePathname();
    Endpoint endpoint = endpoints.get(paths[0]);
//    printWarn(paths[0]); //* PRINT CURRENT ROUTE

    if (endpoint != null) {
      HttpResponse response = endpoint.controller(parsedRequest);
      return filter.apply(parsedRequest, response);
    } else
      return notFound();
  }

  private HttpResponse notFound() {
    return new HttpResponse(HttpCodes.NOT_FOUND_404.getResponse() + "\r\n");
  }
}
