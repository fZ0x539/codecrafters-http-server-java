package middleware;

import http.HttpCodes;
import http.HttpRequest;
import http.HttpResponse;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.zip.GZIPOutputStream;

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
    try {
      if (request.getHeaders().containsKey("Accept-Encoding")) {
        String[] encodingTypes = request.getHeaders().get("Accept-Encoding").split(",");
        for (String encoding : encodingTypes) {
          if (getAvailableEncodings().contains(encoding.trim())) {
            response.addHeader("Content-Encoding", encoding);
            String compressedBody = compressGzip(response.getBody());
            response.findHeaderAndReplace("Content-Length", String.valueOf(compressedBody.length()));
            response.setBody(compressedBody);
          }
        }
      }
      System.out.println(response);
      return response;
    } catch (IOException e) {
      return new HttpResponse(HttpCodes.INTERNAL_SERVER_ERROR_500.getResponse());
    }
  }

  private String compressGzip(String content) throws IOException {
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    try (GZIPOutputStream gzipOs = new GZIPOutputStream(outputStream);) {
      gzipOs.write(content.getBytes(StandardCharsets.UTF_8));
    }
    byte[] compressedBytes = outputStream.toByteArray();
    return Base64.getEncoder().encodeToString(compressedBytes);
  }


//  public static void main(String[] args) {
//
//    CompressionHandler compressionHandler = new CompressionHandler();
//    try {
//      String original = "abc";
//      String compressed = compressionHandler.compressGzip(original);
//      System.out.println("Compressed: " + compressed);
//
//      // Should give you: H4sIAAAAAAAAA0tMSgYAwkEkNQMAAAA=
//      // Instead of:      H4sIAAAAAAAA/0tMSgYAwkEkNQMAAAA=
//
//    } catch (IOException e) {
//      e.printStackTrace();
//    }
//  }

}
