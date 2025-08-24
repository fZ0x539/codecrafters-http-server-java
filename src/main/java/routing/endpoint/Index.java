package routing.endpoint;

import http.HttpCodes;
import http.HttpRequest;

public class Index implements Endpoint{
  @Override
  public String controller(HttpRequest parsedRequest) {
    return HttpCodes.OK_200.getResponse() + "\r\n";
  }
}
