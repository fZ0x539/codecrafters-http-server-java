package middleware;

import http.HttpRequest;
import http.HttpResponse;

public interface Interceptor {
  HttpResponse apply(HttpRequest request, HttpResponse response);
}
