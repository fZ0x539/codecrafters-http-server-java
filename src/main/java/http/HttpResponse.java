package http;

import java.util.HashMap;
import java.util.Map;

public class HttpResponse {
  String responseLine;
  Map<String, String> headers;
  byte[] body;

  public HttpResponse(String responseLine) {
    this.responseLine = responseLine;
    headers = new HashMap<>();
  }

  public String getResponseLine() {
    return responseLine;
  }

  public Map<String, String> getHeaders() {
    return headers;
  }

  public HttpResponse() {
    this.responseLine = HttpCodes.OK_200.getResponse();
    headers = new HashMap<>();
  }

  public void addHeader(String name, String value) {
    headers.put(name, value);
  }

  public void setBody(byte[] body) {
    this.body = body;
  }

  public void findHeaderAndReplace(String headName, String replacementValue) {
    if (headers.containsKey(headName))
      headers.replace(headName, replacementValue);
  }

  public byte[] getBody() {
    return body;
  }

  public void setResponseLine(String responseLine) {
    this.responseLine = responseLine;
  }

  public void setHeader(HeaderType type, String value) {
    headers.put(type.getName(), value);
  }

  public byte[] getRLAndHeaderBytes(){
    StringBuilder sb = new StringBuilder();

    sb.append(responseLine);

    if (!headers.isEmpty()) {
      for (Map.Entry<String, String> entry : headers.entrySet()) {
        sb.append(entry.getKey()).append(": ").append(entry.getValue()).append("\r\n");
      }
      sb.append("\r\n");
    }

    return sb.toString().getBytes();
  }

  @Override
  public String toString(){
    StringBuilder sb = new StringBuilder();

    sb.append(responseLine);

    if (!headers.isEmpty()) {
      for (Map.Entry<String, String> entry : headers.entrySet()) {
        sb.append(entry.getKey()).append(": ").append(entry.getValue()).append("\r\n");
      }
      sb.append("\r\n");
    }

    return sb.toString();
  }
}
