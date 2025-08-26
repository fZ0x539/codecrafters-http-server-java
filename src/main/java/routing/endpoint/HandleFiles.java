package routing.endpoint;

import http.HeaderType;
import http.HttpCodes;
import http.HttpRequest;
import http.HttpResponse;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;

public class HandleFiles implements Endpoint {
  Path directoryPath;

  public HandleFiles(Path directoryPath) {
    this.directoryPath = directoryPath;
  }

  @Override
  public HttpResponse controller(HttpRequest parsedRequest) {
    if (Objects.equals(parsedRequest.getMethod(), "GET")) {
      return GET(parsedRequest);
    } else if (Objects.equals(parsedRequest.getMethod(), "POST")) {
      return POST(parsedRequest);
    } else {
      return badRequest();
    }
  }


  private HttpResponse POST(HttpRequest parsedRequest) {
    if (directoryPath == null)
      return notFound();
    try {
      return new HttpResponse(createFile(parsedRequest.getPath(), parsedRequest.getBody()));
    } catch (FileAlreadyExistsException e) {
      return badRequest();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  private HttpResponse GET(HttpRequest parsedRequest) {
    if (directoryPath == null)
      return notFound();

    try {
      String content = readFromFile(parsedRequest.getPath());
      HttpResponse response = new HttpResponse();

      response.setHeader(HeaderType.CONTENT_TYPE, "application/octet-stream");
      response.setHeader(HeaderType.CONTENT_LENGTH, String.valueOf(content.length()));
      response.setBody(content.getBytes());

      return response;
    } catch (FileNotFoundException e) {
      return notFound();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }


  private HttpResponse notFound() {
    return new HttpResponse(HttpCodes.NOT_FOUND_404.getResponse() + "\r\n");
  }

  private HttpResponse badRequest() {
    return new HttpResponse(HttpCodes.BAD_REQUEST_400.getResponse());
  }

  private String readFromFile(String filename) throws IOException {
//      File selectedFile = new File(directoryPath.toString(), "/" + filename.substring(7) );
    Path filePath = Paths.get(directoryPath.toString(), filename.substring(7));
    if (!Files.exists(filePath))
      throw new FileNotFoundException();
    System.out.println("filePath: " + filePath);
    return Files.readString(filePath);
  }

  private String createFile(String filename, String content) throws IOException {
    Path filePath = Paths.get(directoryPath.toString(), filename.substring(7));
    if (Files.exists(filePath))
      throw new FileAlreadyExistsException("File already exists.");
    else {
      Files.write(filePath, content.getBytes());
      return "HTTP/1.1 201 Created\r\n\r\n";
    }
  }
}
