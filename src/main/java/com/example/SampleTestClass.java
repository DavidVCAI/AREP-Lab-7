package com.example;

/**
 * Example class that uses the custom @Test annotation.
 */
public class SampleTestClass {

    @Test
    public void testSum() {
        int result = 2 + 3;
        System.out.println("  testSum: 2 + 3 = " + result);
        assert result == 5;
    }

    @Test
    public void testString() {
        String s = "Hello" + " World";
        System.out.println("  testString: " + s);
        assert s.equals("Hello World");
    }

    public void notATest() {
        System.out.println("  This should NOT be executed");
    }

    @Test
    public void testFail() {
        System.out.println("  testFail: This test will fail on purpose");
        throw new RuntimeException("Intentional failure");
    }
}
