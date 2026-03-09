# AREP Lab - IoC Framework with Reflection and AWS Deployment

**Author:** David Velasquez

## Description

This project implements a lightweight IoC (Inversion of Control) web framework inspired by Spring Boot, built from scratch using Java sockets and reflection. The framework can scan the classpath for components annotated with `@RestController`, register REST endpoints defined with `@GetMapping`, and extract query parameters using `@RequestParam`. It also serves static files (HTML, CSS, JS, images) and was deployed on an AWS EC2 instance.

## Architecture

The project follows a modular architecture with the following components:

```
com.example
├── MicroSpringBoot.java       # IoC framework: classpath scanning, component loading, endpoint registration
├── HttpServer.java            # Core HTTP server: handles requests, routes endpoints, serves static files
├── WebMethod.java             # Functional interface for REST service handlers
├── Request.java               # Encapsulates HTTP request data and query parameter extraction
├── Response.java              # Encapsulates HTTP response metadata (content type, status code)
│
├── RestController.java        # @RestController annotation - marks classes as web components
├── GetMapping.java            # @GetMapping annotation - maps methods to HTTP GET endpoints
├── RequestParam.java          # @RequestParam annotation - binds query parameters to method args
│
├── HelloController.java       # Example @RestController with multiple endpoints
├── GreetingController.java    # Example @RestController with @RequestParam and state
│
├── ReflexionNavigator.java    # Demonstrates Java reflection: inspects class members
├── InvokeMain.java            # Invokes a class's main method via reflection
├── Test.java                  # Custom @Test annotation (demo)
├── TestRunner.java            # Discovers and runs @Test methods via reflection
├── SampleTestClass.java       # Example class with @Test methods
│
├── MathServices.java          # Example application using lambda-based routing
├── App.java                   # Basic hello world entry point
└── utilities/
    ├── URLReader.java          # Utility: reads web pages and HTTP headers
    ├── URLParser.java          # Utility: parses URL components
    ├── EchoClient.java         # TCP socket client example
    └── EchoServer.java         # TCP socket server example
```

### How it works

1. **MicroSpringBoot** starts and scans `target/classes` recursively for `.class` files
2. For each class annotated with `@RestController`, it creates an instance via reflection
3. It inspects the class's methods looking for `@GetMapping` annotations
4. Each annotated method is registered as an HTTP endpoint in `HttpServer`
5. When a request arrives, the server resolves `@RequestParam` annotations from query parameters
6. The method is invoked via reflection and the result is returned as the HTTP response
7. If no endpoint matches, static files are served from the configured directory

### Class Diagram

```
┌─────────────────────┐
│   MicroSpringBoot   │ (IoC Container)
│                     │
│ + main()            │──── scans classpath for ──────┐
│ + scanDirectory()   │                               │
│ + loadComponent()   │     ┌─────────────────────┐   │
└────────┬────────────┘     │  @RestController     │<──┘
         │ registers        │  @GetMapping         │
         │ endpoints in     │  @RequestParam       │
         ▼                  └─────────────────────┘
┌─────────────────────┐          applies to
│     HttpServer      │     ┌─────────────────────┐
│                     │     │  HelloController     │
│ - endPoints (Map)   │     │  GreetingController  │
│ - staticFilesPath   │     └─────────────────────┘
│                     │
│ + get(path, lambda) │     ┌──────────────┐     ┌──────────────┐
│ + staticfiles()     │────>│   Request    │     │   Response   │
│ + start()           │     │ - queryParams│     │ - contentType│
└─────────────────────┘     │ + getValues()│     │ - statusCode │
                            └──────────────┘     └──────────────┘
```

### Reflection Components

The project includes several classes that demonstrate Java reflection capabilities:

- **ReflexionNavigator**: Inspects any class's fields, constructors, and methods using `getDeclaredFields()`, `getDeclaredConstructors()`, `getDeclaredMethods()`
- **InvokeMain**: Loads a class by name and invokes its `main` method using `Class.forName()` + `getMethod()` + `invoke()`
- **TestRunner**: Discovers and executes methods annotated with `@Test`, similar to JUnit

## Prerequisites

- Java 17 or higher (Amazon Corretto 21 recommended for AWS)
- Maven 3.x

## How to Build

```bash
mvn compile
```

## How to Run

### IoC Framework (annotation-based routing)

**Option 1: Automatic classpath scanning** (discovers all `@RestController` classes):
```bash
mvn compile exec:java "-Dexec.mainClass=com.example.MicroSpringBoot"
```

**Option 2: Load a specific controller** from the command line:
```bash
mvn compile exec:java "-Dexec.mainClass=com.example.MicroSpringBoot" "-Dexec.args=com.example.HelloController"
```

**Option 3: Without Maven** (using java -cp):
```bash
mvn compile
java -cp target/classes com.example.MicroSpringBoot
```

### Lambda-based routing (previous approach)

```bash
mvn compile exec:java "-Dexec.mainClass=com.example.MathServices"
```

### Reflection demos

```bash
# Inspect a class with ReflexionNavigator
mvn compile exec:java "-Dexec.mainClass=com.example.ReflexionNavigator"
mvn compile exec:java "-Dexec.mainClass=com.example.ReflexionNavigator" "-Dexec.args=java.util.ArrayList"

# Invoke main of another class via reflection
mvn compile exec:java "-Dexec.mainClass=com.example.InvokeMain" "-Dexec.args=com.example.ReflexionNavigator"

# Run custom @Test annotation demo
mvn compile exec:java "-Dexec.mainClass=com.example.TestRunner" "-Dexec.args=com.example.SampleTestClass"
```

The server starts on port **35000**.

## Features and Usage

### 1. @RestController - Component Discovery

Mark classes as REST components that will be automatically discovered:

```java
@RestController
public class HelloController {
    // ...
}
```

### 2. @GetMapping - Endpoint Registration

Map methods to HTTP GET endpoints:

```java
@GetMapping("/pi")
public String pi() {
    return String.valueOf(Math.PI);
}
```

### 3. @RequestParam - Query Parameter Binding

Bind query parameters to method arguments with optional defaults:

```java
@GetMapping("/greeting")
public String greeting(@RequestParam(value = "name", defaultValue = "World") String name) {
    return "Hello " + name;
}
```

### 4. Static File Serving

Static files (HTML, CSS, JS, images) are served from `target/classes/webroot/`.

### Example Controller

```java
@RestController
public class GreetingController {

    private static final String template = "Hello, %s!";
    private final AtomicLong counter = new AtomicLong();

    @GetMapping("/greeting")
    public String greeting(@RequestParam(value = "name", defaultValue = "World") String name) {
        long id = counter.incrementAndGet();
        return String.format("{\"id\": %d, \"content\": \"%s\"}", id, String.format(template, name));
    }
}
```

## Test Examples

Once the server is running with `MicroSpringBoot`, test the following URLs:

| URL | Expected Response |
|-----|-------------------|
| `http://localhost:35000/index.html` | Static HTML page with CSS and JS |
| `http://localhost:35000/` | `Greetings from Spring Boot!` |
| `http://localhost:35000/hello?name=Pedro` | `Hello Pedro` |
| `http://localhost:35000/hello` | `Hello World` (default value) |
| `http://localhost:35000/pi` | `3.141592653589793` |
| `http://localhost:35000/euler` | `e = 2.718281828459045` |
| `http://localhost:35000/greeting?name=Pedro` | `{"id": 1, "content": "Hello, Pedro!"}` |
| `http://localhost:35000/greeting` | `{"id": 2, "content": "Hello, World!"}` |

## AWS Deployment

The application was deployed on an AWS EC2 instance running Amazon Linux 2023.

### Steps to deploy

1. Connect to the instance:
```bash
ssh -i "AppServerKey.pem" ec2-user@100.54.109.44
```

2. Install Java and Maven:
```bash
sudo yum install java-21-amazon-corretto-devel -y
sudo yum install maven -y
```

3. Transfer the project and run:
```bash
cd ~/Lab-Maven
mvn compile
java -cp target/classes com.example.MicroSpringBoot
```

4. Access from browser (port 35000 must be open in Security Group):
```
http://100.54.109.44:35000/hello?name=Pedro
```

### Evidence

![Instance running on EC2](screenshots/ec2-running.png)

![Server running on WEB](screenshots/server-running.png)

![Hello endpoint](screenshots/hello-endpoint.png)

![Greeting endpoint](screenshots/greeting-endpoint.png)

![Pi endpoint](screenshots/pi-endpoint.png)

![Static files](screenshots/static-files.png)

## Built With

- Java 
- Maven
- Java Sockets (java.net)
- Java Reflection API (java.lang.reflect)
- AWS EC2 (Amazon Linux 2023)
