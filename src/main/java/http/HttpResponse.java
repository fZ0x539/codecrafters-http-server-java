package http;

import java.util.HashMap;
import java.util.Map;

public class HttpResponse {
  String responseLine;
  Map<String, String> headers;
  String body;

  public HttpResponse(String responseLine) {
    this.responseLine = responseLine;
    headers = new HashMap<>();
  }

  public HttpResponse() {
    this.responseLine = HttpCodes.OK_200.getResponse();
    headers = new HashMap<>();
  }

  public void addHeader(String name, String value) {
    headers.put(name, value);
  }

  public void setBody(String body) {
    this.body = body;
  }

  public void findHeaderAndReplace(String headName, String replacementValue) {
    if (headers.containsKey(headName))
      headers.replace(headName, replacementValue);
  }

  public String getBody() {
    return body;
  }

  public void setResponseLine(String responseLine) {
    this.responseLine = responseLine;
  }

  public void setHeader(HeaderType type, String value) {
    headers.put(type.getName(), value);
  }


  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();

    sb.append(responseLine);

    if (!headers.isEmpty()) {
      for (Map.Entry<String, String> entry : headers.entrySet()) {
        sb.append(entry.getKey()).append(": ").append(entry.getValue()).append("\r\n");
      }
      sb.append("\r\n");
    }

    if (body != null)
      sb.append(body);


    return sb.toString();
  }
}
