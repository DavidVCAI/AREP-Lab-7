package com.example;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

/**
 * Lightweight IoC framework inspired by Spring Boot.
 * Scans the classpath for classes annotated with @RestController,
 * registers methods annotated with @GetMapping as REST endpoints,
 * and resolves @RequestParam annotations for query parameter binding.
 *
 * Usage:
 *   java -cp target/classes com.example.MicroSpringBoot                          (scans classpath)
 *   java -cp target/classes com.example.MicroSpringBoot com.example.HelloController  (loads specific class)
 */
public class MicroSpringBoot {

    public static void main(String[] args) throws IOException {
        HttpServer.staticfiles("/webroot");

        if (args.length > 0) {
            // Load specific classes from command line arguments
            for (String className : args) {
                try {
                    Class<?> c = Class.forName(className);
                    loadComponent(c);
                } catch (ClassNotFoundException e) {
                    System.out.println("Class not found: " + className);
                } catch (Exception e) {
                    System.out.println("Error loading " + className + ": " + e.getMessage());
                }
            }
        } else {
            // Scan classpath for @RestController classes
            System.out.println("Scanning classpath for @RestController components...");
            String classPath = "target/classes";
            File classDir = new File(classPath);
            if (classDir.exists()) {
                scanDirectory(classDir, "");
            } else {
                System.out.println("Error: target/classes not found. Run 'mvn compile' first.");
                return;
            }
        }

        System.out.println("\nStarting server...");
        HttpServer.start();
    }

    /**
     * Recursively scans a directory for .class files and loads
     * those annotated with @RestController.
     */
    private static void scanDirectory(File dir, String packageName) {
        File[] files = dir.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isDirectory()) {
                String subPackage = packageName.isEmpty()
                        ? file.getName()
                        : packageName + "." + file.getName();
                scanDirectory(file, subPackage);
            } else if (file.getName().endsWith(".class")) {
                String className = packageName.isEmpty()
                        ? file.getName().replace(".class", "")
                        : packageName + "." + file.getName().replace(".class", "");
                try {
                    Class<?> c = Class.forName(className);
                    if (c.isAnnotationPresent(RestController.class)) {
                        loadComponent(c);
                    }
                } catch (Exception e) {
                    // Skip classes that can't be loaded
                }
            }
        }
    }

    /**
     * Loads a @RestController component: instantiates it and registers
     * all @GetMapping methods as HTTP endpoints.
     */
    private static void loadComponent(Class<?> c) throws Exception {
        if (!c.isAnnotationPresent(RestController.class)) {
            System.out.println("Warning: " + c.getName() + " is not annotated with @RestController");
            return;
        }

        Object instance = c.getDeclaredConstructor().newInstance();
        System.out.println("Loaded component: " + c.getName());

        for (Method method : c.getDeclaredMethods()) {
            if (method.isAnnotationPresent(GetMapping.class)) {
                GetMapping mapping = method.getAnnotation(GetMapping.class);
                String path = mapping.value();

                // Register the annotated method as an endpoint
                HttpServer.get(path, (req, res) -> {
                    try {
                        Parameter[] params = method.getParameters();
                        Object[] methodArgs = new Object[params.length];

                        for (int i = 0; i < params.length; i++) {
                            if (params[i].isAnnotationPresent(RequestParam.class)) {
                                RequestParam rp = params[i].getAnnotation(RequestParam.class);
                                String value = req.getValues(rp.value());
                                if (value.isEmpty() && !rp.defaultValue().isEmpty()) {
                                    value = rp.defaultValue();
                                }
                                methodArgs[i] = value;
                            }
                        }

                        return (String) method.invoke(instance, methodArgs);
                    } catch (Exception e) {
                        return "Error: " + e.getMessage();
                    }
                });

                System.out.println("  Mapped GET " + path + " -> " + method.getName() + "()");
            }
        }
    }
}
