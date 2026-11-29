package com.cedarsoftware.io;

import com.cedarsoftware.util.io.ReadOptions;
import com.cedarsoftware.util.io.ReferenceTracker;
import com.cedarsoftware.util.io.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class MapResolver_readWithFactoryIfExists_1_SBTest {

    /**
     * Subclass exposing the protected {@code readWithFactoryIfExists} method for testing.
     * The constructor supplies {@code null} for the three required arguments – they are not
     * used by the method under test, so this is safe.
     */
    private static class TestMapResolver extends MapResolver {
        TestMapResolver() {
            super((ReadOptions) null, (ReferenceTracker) null, (Converter) null);
        }

        Object invokeReadWithFactoryIfExists(Object o, Class<?> compType) {
            return super.readWithFactoryIfExists(o, compType);
        }
    }

    @Test
    public void testReadWithFactoryIfExists() {
        TestMapResolver resolver = new TestMapResolver();

        // Case 1: non‑null object and a concrete class
        Object result1 = resolver.invokeReadWithFactoryIfExists(new Object(), String.class);
        assertNull("Expected null when a non‑null object and a concrete class are supplied", result1);

        // Case 2: null object and a concrete class
        Object result2 = resolver.invokeReadWithFactoryIfExists(null, Integer.class);
        assertNull("Expected null when a null object and a concrete class are supplied", result2);

        // Case 3: non‑null object and null class (should also return null, no NPE)
        Object result3 = resolver.invokeReadWithFactoryIfExists(new Object(), null);
        assertNull("Expected null when a non‑null object and a null class are supplied", result3);
    }
}
