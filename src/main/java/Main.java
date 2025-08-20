import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Objects;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) {
        // You can use print statements as follows for debugging, they'll be visible when running tests.
        System.out.println("Logs from your program will appear here!");

        // Uncomment this block to pass the first stage
        //
        try (
                ServerSocket serverSocket = new ServerSocket(4221);
        ) {
            while (true) {
                try (
                        var executor = Executors.newVirtualThreadPerTaskExecutor()
                ) {
                    System.out.println("Refreshed.");
                    serverSocket.setReuseAddress(true);
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("accepted new connection");
                    String response =
                            "HTTP/1.1 200 OK\r\n" +
                                    "Content-Length: 0\r\n"
                                    + "\r\n";

                    executor.submit(() -> {
                        try (
                                InputStream input = clientSocket.getInputStream(); //Input Stream from the Client to read what they sent
                                OutputStream outputStream = clientSocket.getOutputStream();
                        ) {
                            BufferedReader reader = new BufferedReader(new InputStreamReader(input));
                            for (String inputLine; ((inputLine = reader.readLine()) != null && !inputLine.isEmpty()); ) {
                                String[] parts = inputLine.split(" ");
                                if (Objects.equals(parts[0], "GET")) {
                                    System.out.println(parts[1]);
                                    if (parts[1].equals("/")) {
                                        outputStream.write("HTTP/1.1 200 OK\r\n\r\n".getBytes());
                                    } else if (parts[1].startsWith("/echo/")) {
                                        outputStream.write(echoEndpoint(parts[1].replace("/echo/", "")).getBytes());
                                    } else {
                                        outputStream.write("HTTP/1.1 404 Not Found\r\n\r\n".getBytes());
                                    }
                                    outputStream.flush();
                                }
                            }
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });
                }
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }


    public static String echoEndpoint(String echoMsg) {
        return
                "HTTP/1.1 200 OK\r\n" +
                "Content-Type: text/plain\r\n" +
                "Content-Length: " + echoMsg.length() + "\r\n" + "\r\n"
                + echoMsg;
    }
}
