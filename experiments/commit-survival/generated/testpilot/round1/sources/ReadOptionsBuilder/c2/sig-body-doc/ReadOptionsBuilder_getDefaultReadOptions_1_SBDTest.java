package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_SBDTest {

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default ReadOptions twice
        ReadOptions defaultOptions1 = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions defaultOptions2 = ReadOptionsBuilder.getDefaultReadOptions();

        // The default options should never be null
        assertNotNull("Default ReadOptions should not be null", defaultOptions1);
        assertNotNull("Default ReadOptions should not be null on second call", defaultOptions2);

        // The default options should be a singleton – the same instance each time
        assertSame("ReadOptionsBuilder.getDefaultReadOptions() should return the same instance", 
                   defaultOptions1, defaultOptions2);

        // Verify that the default options are effectively immutable.
        // Most ReadOptions implementations expose their internal configuration via getters.
        // Attempting to modify any of those collections should result in an
        // UnsupportedOperationException. We use reflection to locate a collection‑type
        // getter (e.g., getFactories) and ensure it is unmodifiable.

        try {
            // Look for a method that returns a java.util.Map (commonly used for factories)
            java.lang.reflect.Method[] methods = defaultOptions1.getClass().getMethods();
            for (java.lang.reflect.Method m : methods) {
                if (java.util.Map.class.isAssignableFrom(m.getReturnType())
                        && m.getParameterCount() == 0
                        && (m.getName().startsWith("get") || m.getName().startsWith("is"))) {
                    @SuppressWarnings("unchecked")
                    java.util.Map<Object, Object> map = (java.util.Map<Object, Object>) m.invoke(defaultOptions1);
                    // The map should be unmodifiable – attempting to put a value must throw
                    try {
                        map.put(new Object(), new Object());
                        fail("Expected UnsupportedOperationException when modifying default ReadOptions map returned by " + m.getName());
                    } catch (UnsupportedOperationException expected) {
                        // expected behaviour
                    }
                }
            }
        } catch (Exception e) {
            // If reflection fails, we still consider the primary contract (singleton & non‑null) verified.
            // However, we surface the exception to aid debugging.
            fail("Reflection based immutability check failed: " + e);
        }
    }
}
