package middleware;

import http.HttpRequest;
import http.HttpResponse;

import java.util.ArrayList;
import java.util.List;

public class CompressionHandler implements Interceptor {
  List<String> availableEncodings;

  public CompressionHandler() {
    this.availableEncodings = new ArrayList<>();
    addEncoding("gzip");
  }

  public void addEncoding(String encoding) {
    this.availableEncodings.add(encoding);
  }

  public List<String> getAvailableEncodings() {
    return availableEncodings;
  }

  @Override
  public HttpResponse apply(HttpRequest request, HttpResponse response) {
    if (request.getHeaders().containsKey("Accept-Encoding")) {
      String[] encodingTypes = request.getHeaders().get("Accept-Encoding").split(",");
      for (String encoding : encodingTypes) {
        if (getAvailableEncodings().contains(encoding.trim())) {
          response.addHeader("Content-Encoding", encoding);
        }
      }
    }
    System.out.println(response);
    return response;
  }
}
