package middleware;

import http.HttpRequest;
import http.HttpResponse;

public class ResponseHeaderHandler implements Interceptor{
  @Override
  public HttpResponse apply(HttpRequest request, HttpResponse response) {
    try{
      if(request.getHeaders().containsKey("Connection")){
        if(request.getHeaders().get("Connection").equalsIgnoreCase("close")){
          response.addHeader("Connection", "close");
        }
      }
      return response;
    } catch(NullPointerException e){
      throw new RuntimeException(e);
    }
  }
}
