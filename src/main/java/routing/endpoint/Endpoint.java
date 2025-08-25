package routing.endpoint;

import http.HttpRequest;
import http.HttpResponse;

public interface Endpoint {
  HttpResponse controller(HttpRequest parsedRequest);
}
