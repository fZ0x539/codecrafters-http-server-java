package http;

import java.util.Map;

public class HttpRequest {
  String method;
  String path;
  String version;
  Map<String, String> headers;
  String body;



  public HttpRequest(String method, String path, String version) {
    this.method = method;
    this.path = path;
    this.version = version;
    this.body = "";
  }

  public String[] parsePathname() {
    return getPath().replaceFirst("^/", "").split("/");
  }

  public String getMethod() {
    return method;
  }

  public void setMethod(String method) {
    this.method = method;
  }

  public String getPath() {
    return path;
  }

  public void setBody(String body) {
    this.body = body;
  }

  public String getBody() {
    return body;
  }

  public String getVersion() {
    return version;
  }

  public void setVersion(String version) {
    this.version = version;
  }

  public Map<String, String> getHeaders() {
    return headers;
  }

  public void setHeaders(Map<String, String> headers) {
    this.headers = headers;
  }

  @Override
  public String toString() {
    return "HttpRequestDto{" +
        "method=" + method + '\n' +
        ", path=" + path + '\n' +
        ", version=" + version + '\n' +
        ", headers=" + headers + '\n' +
        ", body="+ body + '\n'+
        '}';
  }
}
