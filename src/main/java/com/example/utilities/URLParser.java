package com.example.utilities;

import java.net.URL;
import java.net.MalformedURLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class URLParser {

    public static void main(String[] args) {
        try {
            URL myurl = new URL("http://ldbn.is.escuelaing.edu.co/respuestas.txt");

            System.out.println("Protocol: " + myurl.getProtocol());
            System.out.println("Authority: " + myurl.getAuthority());
            System.out.println("Host: " + myurl.getHost());
            System.out.println("Port: " + myurl.getPort());
            System.out.println("Path: " + myurl.getPath());
            System.out.println("Query: " + myurl.getQuery());
            System.out.println("File: " + myurl.getFile());
            System.out.println("Ref: " + myurl.getRef());
        } catch (MalformedURLException ex) {
            Logger.getLogger(URLParser.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
