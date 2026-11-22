package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedMethodFilterTest {

    /**
     * Helper class used to verify that class equality works with user‑defined types.
     */
    private static class DummyClass {}

    @Test
    public void testExactMatchReturnsTrue() {
        // Arrange
        Class<?> targetClass = String.class;
        String targetMethod = "length";
        MethodFilter filter = new NamedMethodFilter(targetClass, targetMethod);

        // Act
        boolean result = filter.filter(targetClass, targetMethod);

        // Assert
        assertTrue("Exact match of class and method name should return true", result);
    }

    @Test
    public void testDifferentClassReturnsFalse() {
        // Arrange
        Class<?> targetClass = String.class;
        String targetMethod = "length";
        MethodFilter filter = new NamedMethodFilter(targetClass, targetMethod);

        // Act
        boolean result = filter.filter(Integer.class, targetMethod);

        // Assert
        assertFalse("Different class with same method name should return false", result);
    }

    @Test
    public void testDifferentMethodNameReturnsFalse() {
        // Arrange
        Class<?> targetClass = String.class;
        String targetMethod = "length";
        MethodFilter filter = new NamedMethodFilter(targetClass, targetMethod);

        // Act
        boolean result = filter.filter(targetClass, "substring");

        // Assert
        assertFalse("Same class with different method name should return false", result);
    }

    @Test
    public void testBothDifferentReturnsFalse() {
        // Arrange
        Class<?> targetClass = String.class;
        String targetMethod = "length";
        MethodFilter filter = new NamedMethodFilter(targetClass, targetMethod);

        // Act
        boolean result = filter.filter(Integer.class, "intValue");

        // Assert
        assertFalse("Both class and method name different should return false", result);
    }

    @Test
    public void testUserDefinedClassMatch() {
        // Arrange
        Class<?> dummy = DummyClass.class;
        String method = "myMethod";
        MethodFilter filter = new NamedMethodFilter(dummy, method);

        // Act
        boolean result = filter.filter(dummy, method);

        // Assert
        assertTrue("Filter should work with user‑defined classes", result);
    }

    @Test
    public void testNullClassArgumentThrowsNPE() {
        // Arrange
        MethodFilter filter = new NamedMethodFilter(String.class, "length");

        // Act / Assert
        try {
            filter.filter(null, "length");
            fail("Expected NullPointerException when clazz argument is null");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testNullMethodNameArgumentThrowsNPE() {
        // Arrange
        MethodFilter filter = new NamedMethodFilter(String.class, "length");

        // Act / Assert
        try {
            filter.filter(String.class, null);
            fail("Expected NullPointerException when methodName argument is null");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testConstructorWithNullClassThrowsLaterNPE() {
        // Arrange
        MethodFilter filter = new NamedMethodFilter(null, "anyMethod");

        // Act / Assert
        try {
            filter.filter(String.class, "anyMethod");
            fail("Expected NullPointerException because internal clazz is null");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testConstructorWithNullMethodNameThrowsLaterNPE() {
        // Arrange
        MethodFilter filter = new NamedMethodFilter(String.class, null);

        // Act / Assert
        try {
            filter.filter(String.class, "anyMethod");
            fail("Expected NullPointerException because internal methodName is null");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testImplementsMethodFilterInterface() {
        // Arrange
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");

        // Act
        boolean implementsInterface = filter instanceof MethodFilter;

        // Assert
        assertTrue("NamedMethodFilter should implement MethodFilter interface", implementsInterface);
    }
}
