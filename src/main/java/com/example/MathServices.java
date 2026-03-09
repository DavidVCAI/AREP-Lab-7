package com.example;

import java.io.IOException;

public class MathServices {

    public static void main(String[] args) throws IOException {
        HttpServer.staticfiles("/webroot");
        HttpServer.get("/App/hello", (req, res) -> "Hello " + req.getValues("name"));
        HttpServer.get("/App/pi", (req, res) -> String.valueOf(Math.PI));
        HttpServer.get("/App/euler", (req, res) -> "e = " + Math.E);
        HttpServer.start();
    }
}
