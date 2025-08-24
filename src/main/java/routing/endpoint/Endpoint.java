package routing.endpoint;

import http.HttpRequest;

public interface Endpoint {
  String controller(HttpRequest parsedRequest);
}
