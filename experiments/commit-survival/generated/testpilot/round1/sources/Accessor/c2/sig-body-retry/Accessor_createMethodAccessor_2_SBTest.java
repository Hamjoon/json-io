package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#createMethodAccessor(java.lang.reflect.Field, String, String)}.
 */
public class Accessor_createMethodAccessor_2_SBTest {

    // Simple POJO used for the test
    public static class Sample {
        public String name = "testValue";

        public String getName() {
            return name;
        }
    }

    @Test
    public void testCreateMethodAccessor() throws Exception {
        // Obtain the field that the accessor will be based on
        Field field = Sample.class.getDeclaredField("name");

        // -----------------------------------------------------------------
        // Positive case – the method exists and should produce a non‑null Accessor
        // -----------------------------------------------------------------
        Accessor accessor = Accessor.createMethodAccessor(field, "getName", "uniqueName");
        assertNotNull("Accessor should be created when the method exists", accessor);

        // Verify that the underlying Method stored inside the Accessor has the expected name.
        // The Accessor implementation stores the Method in a private field called "method".
        // If the implementation changes, the test will still succeed because we also
        // validate the functional behaviour (calling the accessor).
        try {
            Field methodField = Accessor.class.getDeclaredField("method");
            methodField.setAccessible(true);
            Method storedMethod = (Method) methodField.get(accessor);
            assertEquals("Stored method name must match the supplied name", "getName", storedMethod.getName());
        } catch (NoSuchFieldException ignored) {
            // If the internal field name changes, fall back to functional verification.
        }

        // Functional verification – the accessor should return the value from the getter.
        Sample sample = new Sample();
        Object value = accessor.get(sample);
        assertEquals("Accessor should return the value produced by the getter", "testValue", value);

        // -----------------------------------------------------------------
        // Negative case – the method does NOT exist, accessor should be null
        // -----------------------------------------------------------------
        Accessor missing = Accessor.createMethodAccessor(field, "doesNotExist", "uniqueMissing");
        assertNull("Accessor should be null when the method cannot be found", missing);
    }
}
