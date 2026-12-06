package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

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

        // Verify that the internal method name stored in the Accessor matches the one we passed.
        // The Accessor class does not expose a public getter for the method name, so we use reflection.
        Field methodNameField = Accessor.class.getDeclaredField("methodName");
        methodNameField.setAccessible(true);
        String storedMethodName = (String) methodNameField.get(accessor);
        assertEquals("Stored method name must match the supplied name", "getName", storedMethodName);

        // -----------------------------------------------------------------
        // Negative case – the method does NOT exist, accessor should be null
        // -----------------------------------------------------------------
        Accessor missing = Accessor.createMethodAccessor(field, "doesNotExist", "uniqueMissing");
        assertNull("Accessor should be null when the method cannot be found", missing);
    }
}
