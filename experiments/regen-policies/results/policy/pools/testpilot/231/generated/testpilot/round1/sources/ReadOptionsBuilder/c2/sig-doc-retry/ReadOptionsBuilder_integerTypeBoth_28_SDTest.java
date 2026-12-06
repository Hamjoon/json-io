package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_28_SDTest {

    /**
     * Retrieves the name of the integer‑type setting from a {@link ReadOptions} instance.
     * The library version used in the tests may expose this information either via a
     * {@code getIntegerType()} method or a private {@code integerType} field.  This helper
     * abstracts over those differences and returns the {@code toString()} value of the
     * underlying enum (or {@code null} if it cannot be determined).
     */
    private static String getIntegerTypeName(Object options) {
        // First try a public accessor method
        try {
            Method getter = options.getClass().getMethod("getIntegerType");
            Object value = getter.invoke(options);
            return value != null ? value.toString() : null;
        } catch (NoSuchMethodException ignored) {
            // fall back to a private field
        } catch (Exception e) {
            fail("Unable to invoke getIntegerType(): " + e);
        }

        // Try to read a private field named "integerType"
        try {
            Field field = options.getClass().getDeclaredField("integerType");
            field.setAccessible(true);
            Object value = field.get(options);
            return value != null ? value.toString() : null;
        } catch (NoSuchFieldException ignored) {
            // No field – give up
        } catch (Exception e) {
            fail("Unable to access integerType field: " + e);
        }

        fail("ReadOptions does not expose integer type information via method or field");
        return null; // unreachable
    }

    @Test
    public void testIntegerTypeBoth() {
        // Build a default ReadOptions instance – it should NOT be set to BOTH
        ReadOptionsBuilder defaultBuilder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = defaultBuilder.build();

        String defaultIntType = getIntegerTypeName(defaultOptions);
        assertNotEquals("Default integer type should not be BOTH",
                "BOTH", defaultIntType);

        // Now configure the builder to use BOTH integer types
        ReadOptionsBuilder bothBuilder = new ReadOptionsBuilder();
        bothBuilder.integerTypeBoth();               // the method under test
        ReadOptions bothOptions = bothBuilder.build();

        // Verify that the integer type is correctly set to BOTH
        String bothIntType = getIntegerTypeName(bothOptions);
        assertEquals("integerTypeBoth() should configure integer type to BOTH",
                "BOTH", bothIntType);
    }
}
