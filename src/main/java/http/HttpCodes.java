package http;

public enum HttpCodes {
  OK_200("HTTP/1.1 200 OK\r\n"),
  NOT_FOUND_404("HTTP/1.1 404 Not Found\r\n"),
  BAD_REQUEST_400("HTTP/1.1 404 Bad Request \r\n\r\n"),
  INTERNAL_SERVER_ERROR_500("HTTP/1.1 500 Internal Server Error\r\n\r\n");

  private final String response;

  HttpCodes(String response) {
    this.response = response;
  }

  public String getResponse() {
    return response;
  }
}

