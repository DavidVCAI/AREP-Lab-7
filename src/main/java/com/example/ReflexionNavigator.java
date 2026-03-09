package com.example;

import static java.lang.System.out;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.lang.reflect.Method;

/**
 * Demonstrates Java reflection capabilities by inspecting
 * fields, constructors, and methods of a given class.
 */
public class ReflexionNavigator {

    public static void main(String[] args) {
        Class<?> c;
        if (args.length > 0) {
            try {
                c = Class.forName(args[0]);
            } catch (ClassNotFoundException e) {
                out.format("Class not found: %s%n", args[0]);
                return;
            }
        } else {
            c = "hola".getClass();
        }

        out.format("=== Inspecting: %s ===%n%n", c.getName());
        printMembers(c.getDeclaredFields(), "Fields");
        printMembers(c.getDeclaredConstructors(), "Constructors");
        printMembers(c.getDeclaredMethods(), "Methods");
    }

    private static void printMembers(Member[] mbrs, String s) {
        out.format("%s:%n", s);
        for (Member mbr : mbrs) {
            if (mbr instanceof Field) {
                out.format("  %s%n", ((Field) mbr).toGenericString());
            } else if (mbr instanceof Constructor) {
                out.format("  %s%n", ((Constructor) mbr).toGenericString());
            } else if (mbr instanceof Method) {
                out.format("  %s%n", ((Method) mbr).toGenericString());
            }
        }
        if (mbrs.length == 0) {
            out.format("  -- No %s --%n", s);
        }
        out.format("%n");
    }
}
