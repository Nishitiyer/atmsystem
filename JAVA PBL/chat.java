import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.util.*;

public class chat {
    private static final List<String> messages = Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Serve index.html
        server.createContext("/", exchange -> {
            File file = new File("index.html");
            if (!file.exists()) {
                String notFound = "<h1>index.html not found</h1>";
                exchange.sendResponseHeaders(404, notFound.length());
                exchange.getResponseBody().write(notFound.getBytes());
                exchange.close();
                return;
            }

            byte[] response = new byte[(int) file.length()];
            try (FileInputStream fis = new FileInputStream(file)) {
                fis.read(response);
            }
            exchange.getResponseHeaders().add("Content-Type", "text/html");
            exchange.sendResponseHeaders(200, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });

        // Handle chat messages
        server.createContext("/chat", exchange -> {
            if ("POST".equals(exchange.getRequestMethod())) {
                InputStream is = exchange.getRequestBody();
                BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                StringBuilder body = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    body.append(line);
                }

                String[] parts = body.toString().split("&");
                String user = parts[0].split("=")[1];
                String msg = parts[1].split("=")[1].replace("+", " ");
                messages.add(user + ": " + msg);

                exchange.getResponseHeaders().add("Location", "/");
                exchange.sendResponseHeaders(302, -1);
                exchange.close();
            } else {
                StringBuilder response = new StringBuilder();
                synchronized (messages) {
                    for (String m : messages) {
                        response.append(m).append("\n");
                    }
                }
                byte[] bytes = response.toString().getBytes();
                exchange.getResponseHeaders().add("Content-Type", "text/plain");
                exchange.sendResponseHeaders(200, bytes.length);
                exchange.getResponseBody().write(bytes);
                exchange.close();
            }
        });

        server.setExecutor(null);
        server.start();
        System.out.println("✅ Server running at http://localhost:8080/");
    }
}
