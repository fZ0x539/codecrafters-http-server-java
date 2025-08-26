package middleware;

import http.HttpRequest;
import http.HttpResponse;

import java.util.Arrays;
import java.util.List;

public class Filter implements Interceptor {
  private final List<Interceptor> interceptors;


  public Filter() {
    this.interceptors = Arrays.asList(
        new ResponseHeaderHandler(),
        new CompressionHandler()
    );
  }

  @Override
  public HttpResponse apply(HttpRequest request, HttpResponse response) {
    return interceptors.stream()
        .reduce(response,
            (resp, interceptor) -> interceptor.apply(request, resp),
            (r1, r2) -> r2);
  }
}
