package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link WriteOptionsBuilder#getDefaultWriteOptions()}.
 */
public class WriteOptionsBuilder_getDefaultWriteOptions_1_SBDTest {

    @Test
    public void testGetDefaultWriteOptions() throws Exception {
        // Obtain the default options twice and verify they are the same (singleton) instance.
        WriteOptions def1 = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptions def2 = WriteOptionsBuilder.getDefaultWriteOptions();

        assertNotNull("Default WriteOptions should not be null", def1);
        assertSame("Multiple calls should return the same instance", def1, def2);

        // Verify that the default instance is immutable.
        // Any public mutator (setter) method should throw UnsupportedOperationException.
        Method[] methods = WriteOptions.class.getMethods();
        boolean foundMutator = false;

        for (Method m : methods) {
            // Look for public instance methods that start with "set" and have exactly one argument.
            if (Modifier.isPublic(m.getModifiers())
                    && !Modifier.isStatic(m.getModifiers())
                    && m.getName().startsWith("set")
                    && m.getParameterCount() == 1) {

                foundMutator = true;
                Object arg = defaultArgumentFor(m.getParameterTypes()[0]);

                try {
                    m.invoke(def1, arg);
                    fail("Expected UnsupportedOperationException when invoking mutator " + m.getName());
                } catch (Exception e) {
                    // Unwrap InvocationTargetException if present.
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    assertTrue("Mutator " + m.getName() + " should throw UnsupportedOperationException",
                            cause instanceof UnsupportedOperationException);
                }
            }
        }

        // If the class has no mutator methods, the test still passes – we just ensure the
        // default instance is non‑null and singleton.
        if (!foundMutator) {
            // No mutators to test; this is acceptable.
        }
    }

    /**
     * Provides a sensible default argument for a given parameter type.
     */
    private Object defaultArgumentFor(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return false;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0.0f;
        }
        if (type == double.class) {
            return 0.0d;
        }
        if (type == char.class) {
            return '\0';
        }
        // Fallback – should never reach here.
        return null;
    }
}
