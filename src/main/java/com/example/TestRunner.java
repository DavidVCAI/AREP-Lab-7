package com.example;

import java.lang.reflect.Method;

/**
 * Scans a class for methods annotated with @Test and executes them via reflection.
 * Similar to how JUnit discovers and runs tests.
 *
 * Usage: java com.example.TestRunner com.example.SampleTestClass
 */
public class TestRunner {

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java com.example.TestRunner <fully.qualified.ClassName>");
            return;
        }

        try {
            Class<?> c = Class.forName(args[0]);
            Object instance = c.getDeclaredConstructor().newInstance();

            int passed = 0;
            int failed = 0;
            int total = 0;

            System.out.format("Running tests for: %s%n%n", c.getName());

            for (Method m : c.getDeclaredMethods()) {
                if (m.isAnnotationPresent(Test.class)) {
                    total++;
                    try {
                        m.invoke(instance);
                        passed++;
                        System.out.format("  [PASSED] %s%n%n", m.getName());
                    } catch (Exception e) {
                        failed++;
                        System.out.format("  [FAILED] %s - %s%n%n", m.getName(), e.getCause().getMessage());
                    }
                }
            }

            System.out.format("Results: %d tests, %d passed, %d failed%n", total, passed, failed);

        } catch (ClassNotFoundException e) {
            System.out.format("Class not found: %s%n", args[0]);
        } catch (Exception e) {
            System.out.format("Error: %s%n", e.getMessage());
        }
    }
}
