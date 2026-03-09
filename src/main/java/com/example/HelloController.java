package com.example;

@RestController
public class HelloController {

    @GetMapping("/")
    public String index() {
        return "Greetings from Spring Boot!";
    }

    @GetMapping("/hello")
    public String hello(@RequestParam(value = "name", defaultValue = "World") String name) {
        return "Hello " + name;
    }

    @GetMapping("/pi")
    public String pi() {
        return String.valueOf(Math.PI);
    }

    @GetMapping("/euler")
    public String euler() {
        return "e = " + String.valueOf(Math.E);
    }
}
