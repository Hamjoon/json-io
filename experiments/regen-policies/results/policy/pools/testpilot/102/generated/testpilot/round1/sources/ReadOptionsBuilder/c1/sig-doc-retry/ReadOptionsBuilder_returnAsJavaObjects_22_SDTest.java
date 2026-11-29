package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Test that the {@link ReadOptionsBuilder#returnAsJavaObjects()} method participates in a fluent API
 * and that the resulting {@link ReadOptions} instance is configured to return Java objects.
 *
 * The test does not depend on the concrete visibility or location of the {@code ReturnMode}
 * enum or the exact accessor name for the mode.  It uses reflection to obtain the mode value
 * and verifies that it corresponds to {@code JAVA_OBJECTS}.
 */
public class ReadOptionsBuilder_returnAsJavaObjects_22_SDTest {

    @Test
    public void testReturnAsJavaObjects() throws Exception {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify that the fluent API returns the same builder instance
        ReadOptionsBuilder returnedBuilder = builder.returnAsJavaObjects();
        assertSame("returnAsJavaObjects should return the same builder instance for chaining",
                builder, returnedBuilder);

        // Build the ReadOptions
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after building", options);

        // ----------------------------------------------------------------------
        // Obtain the return mode via reflection – the API may expose it as a
        // method (e.g., getReturnMode()) or as a field (e.g., returnMode).
        // The enum itself may be package‑private, so we compare by name.
        // ----------------------------------------------------------------------
        Object mode = null;

        // Try a public accessor first
        try {
            Method getter = options.getClass().getMethod("getReturnMode");
            mode = getter.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // No public getter – fall back to a field
        }

        // If still null, look for a declared field named "returnMode"
        if (mode == null) {
            Field field = options.getClass().getDeclaredField("returnMode");
            field.setAccessible(true);
            mode = field.get(options);
        }

        assertNotNull("Return mode should be set on ReadOptions", mode);
        // The enum's name should be "JAVA_OBJECTS"
        assertEquals("Return mode must be JAVA_OBJECTS after calling returnAsJavaObjects()",
                "JAVA_OBJECTS", mode.toString());
    }
}
