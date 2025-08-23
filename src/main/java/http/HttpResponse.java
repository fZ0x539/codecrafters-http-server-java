package http;

import java.util.HashMap;
import java.util.Map;

public class HttpResponse {
  String responseLine;
  Map<String, String> headers;
  String content;

  public HttpResponse() {
    this.responseLine = HttpCodes.OK_200.getResponse();
    headers = new HashMap<>();
  }

  public void setContent(String content) {
    this.content = content;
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

    for(Map.Entry<String, String> entry : headers.entrySet()){
      sb.append(entry.getKey()).append(": ").append(entry.getValue()).append("\r\n");
    }
    sb.append("\r\n");

    if(content != null)
      sb.append(content);


    return sb.toString();
  }
}
