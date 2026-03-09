package com.example;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Loads a class by name from the command line and invokes its main method
 * using Java reflection. This demonstrates the foundation for an IoC framework.
 *
 * Usage: java -cp target/classes com.example.InvokeMain com.example.SomeClass
 */
public class InvokeMain {

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java com.example.InvokeMain <fully.qualified.ClassName> [args...]");
            return;
        }

        String className = args[0];

        try {
            Class<?> c = Class.forName(className);

            // Find the main method: public static void main(String[])
            Method mainMethod = c.getMethod("main", String[].class);

            // Prepare args to pass (everything after the class name)
            String[] appArgs = new String[args.length - 1];
            System.arraycopy(args, 1, appArgs, 0, appArgs.length);

            System.out.format("Invoking main on: %s%n", className);
            mainMethod.invoke(null, (Object) appArgs);

        } catch (ClassNotFoundException e) {
            System.out.format("Class not found: %s%n", className);
        } catch (NoSuchMethodException e) {
            System.out.format("No main method found in: %s%n", className);
        } catch (IllegalAccessException e) {
            System.out.format("Cannot access main method in: %s%n", className);
        } catch (InvocationTargetException e) {
            System.out.format("Error executing main in: %s%n", className);
            e.getCause().printStackTrace();
        }
    }
}
