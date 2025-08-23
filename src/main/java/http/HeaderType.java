package http;

public enum HeaderType {
  CONTENT_LENGTH("Content-Length"),
  CONTENT_TYPE("Content-Type"),
  CONTENT_DISPOSITION("Content-Disposition"),
  CONNECTION("Connection"),
  USER_AGENT("User-Agent");

  private final String name;

  HeaderType(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }
}
