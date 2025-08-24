package routing.endpoint;

import http.HeaderType;
import http.HttpRequest;
import http.HttpResponse;

public class Echo implements Endpoint {
  @Override
  public String controller(HttpRequest parsedRequest) {
    String echoMsg = parsedRequest.getPath().substring(6);
    HttpResponse response = new HttpResponse();

    response.setHeader(HeaderType.CONTENT_TYPE, "text/plain");
    response.setHeader(HeaderType.CONTENT_LENGTH, String.valueOf(echoMsg.length()));
    response.setContent(echoMsg);

    return response.toString();
  }
}
