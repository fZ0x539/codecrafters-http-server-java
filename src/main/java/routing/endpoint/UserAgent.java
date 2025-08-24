package routing.endpoint;

import http.HeaderType;
import http.HttpRequest;
import http.HttpResponse;

public class UserAgent implements Endpoint{
  @Override
  public String controller(HttpRequest parsedRequest) {
    String userAgent = parsedRequest.getHeaders().get("User-Agent");
    if (userAgent == null) return "HTTP/1.1 404 Not Found\r\n\r\n";

    HttpResponse response = new HttpResponse();

    response.setHeader(HeaderType.CONTENT_TYPE, "text/plain");
    response.setHeader(HeaderType.CONTENT_LENGTH, String.valueOf(userAgent.length()));
    response.setContent(userAgent);

    return response.toString();
  }
}
