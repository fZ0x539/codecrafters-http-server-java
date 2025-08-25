package routing.endpoint;

import http.HttpCodes;
import http.HttpRequest;
import http.HttpResponse;

public class Index implements Endpoint{
  @Override
  public HttpResponse controller(HttpRequest parsedRequest) {
    return new HttpResponse(HttpCodes.OK_200.getResponse() + "\r\n");
  }
}
