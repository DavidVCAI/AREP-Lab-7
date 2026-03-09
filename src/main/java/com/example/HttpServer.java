package com.example;

import java.net.*;
import java.io.*;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;

public class HttpServer {

    private static Map<String, WebMethod> endPoints = new HashMap<>();
    private static String staticFilesPath = "";

    public static void get(String path, WebMethod wm) {
        endPoints.put(path, wm);
    }

    public static void staticfiles(String path) {
        staticFilesPath = path;
    }

    public static void start() throws IOException {

        ServerSocket serverSocket = null;
        try {
            serverSocket = new ServerSocket(35000);
        } catch (IOException e) {
            System.err.println("Could not listen on port: 35000.");
            System.exit(1);
        }

        System.out.println("Server started on port 35000");

        boolean running = true;
        while (running) {
            Socket clientSocket = null;
            try {
                System.out.println("Listo para recibir ...");
                clientSocket = serverSocket.accept();
            } catch (IOException e) {
                System.err.println("Accept failed.");
                System.exit(1);
            }

            handleRequest(clientSocket);
        }
        serverSocket.close();
    }

    private static void handleRequest(Socket clientSocket) throws IOException {
        BufferedReader in = new BufferedReader(
                new InputStreamReader(clientSocket.getInputStream()));
        OutputStream outStream = clientSocket.getOutputStream();
        PrintWriter out = new PrintWriter(outStream, true);

        String inputLine;
        String requestLine = "";

        while ((inputLine = in.readLine()) != null) {
            System.out.println("Received: " + inputLine);
            if (requestLine.isEmpty()) {
                requestLine = inputLine;
            }
            if (!in.ready()) {
                break;
            }
        }

        String fullPath = "/";
        if (requestLine.contains(" ")) {
            fullPath = requestLine.split(" ")[1];
        }

        Request req = new Request(fullPath);
        Response res = new Response();
        String path = req.getPath();

        WebMethod wm = endPoints.get(path);
        if (wm != null) {
            String body = wm.execute(req, res);
            String outputLine = "HTTP/1.1 200 OK\r\n"
                    + "Content-Type: " + res.getContentType() + "\r\n"
                    + "\r\n"
                    + body;
            out.println(outputLine);
        } else if (!staticFilesPath.isEmpty()) {
            serveStaticFile(path, outStream, out);
        } else {
            String outputLine = "HTTP/1.1 404 Not Found\r\n"
                    + "Content-Type: text/html\r\n"
                    + "\r\n"
                    + "<html><body><h1>404 Not Found</h1></body></html>";
            out.println(outputLine);
        }

        out.close();
        in.close();
        clientSocket.close();
    }

    private static void serveStaticFile(String path, OutputStream outStream, PrintWriter out) {
        try {
            String basePath = "target/classes" + staticFilesPath;
            String filePath = basePath + path;
            File file = new File(filePath);

            if (file.exists() && file.isFile()) {
                String contentType = getContentType(path);
                byte[] fileBytes = Files.readAllBytes(file.toPath());

                String header = "HTTP/1.1 200 OK\r\n"
                        + "Content-Type: " + contentType + "\r\n"
                        + "Content-Length: " + fileBytes.length + "\r\n"
                        + "\r\n";
                outStream.write(header.getBytes());
                outStream.write(fileBytes);
                outStream.flush();
            } else {
                String outputLine = "HTTP/1.1 404 Not Found\r\n"
                        + "Content-Type: text/html\r\n"
                        + "\r\n"
                        + "<html><body><h1>404 Not Found</h1></body></html>";
                out.println(outputLine);
            }
        } catch (IOException e) {
            String outputLine = "HTTP/1.1 500 Internal Server Error\r\n"
                    + "Content-Type: text/html\r\n"
                    + "\r\n"
                    + "<html><body><h1>500 Internal Server Error</h1></body></html>";
            out.println(outputLine);
        }
    }

    private static String getContentType(String path) {
        if (path.endsWith(".html")) return "text/html";
        if (path.endsWith(".css")) return "text/css";
        if (path.endsWith(".js")) return "application/javascript";
        if (path.endsWith(".png")) return "image/png";
        if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
        if (path.endsWith(".gif")) return "image/gif";
        if (path.endsWith(".svg")) return "image/svg+xml";
        if (path.endsWith(".ico")) return "image/x-icon";
        if (path.endsWith(".json")) return "application/json";
        return "text/plain";
    }
}
