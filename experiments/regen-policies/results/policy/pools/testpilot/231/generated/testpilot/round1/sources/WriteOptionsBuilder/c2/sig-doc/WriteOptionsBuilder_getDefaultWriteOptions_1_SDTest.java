package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_getDefaultWriteOptions_1_SDTest {

    @Test
    public void testGetDefaultWriteOptions() {
        // Obtain the default WriteOptions twice
        WriteOptions defaultFirst = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptions defaultSecond = WriteOptionsBuilder.getDefaultWriteOptions();

        // The default instance must never be null
        assertNotNull("Default WriteOptions should not be null", defaultFirst);

        // The method should return the same (singleton) instance each time
        assertSame("Subsequent calls should return the same instance", defaultFirst, defaultSecond);

        // The default instance should be immutable – any attempt to modify it must fail.
        // Most WriteOptions implementations expose mutating methods that throw
        // UnsupportedOperationException when called on the default instance.
        // We verify this contract by invoking a representative mutator (if present).
        // If the concrete class does not have a mutator, the test simply passes.
        try {
            // Example mutator – adjust according to the actual API.
            // Many WriteOptions implementations have a `setIndent` or similar method.
            // Here we use reflection to call any public method that starts with "set".
            java.lang.reflect.Method[] methods = defaultFirst.getClass().getMethods();
            boolean mutatorFound = false;
            for (java.lang.reflect.Method m : methods) {
                if (m.getName().startsWith("set") && m.getParameterCount() == 1) {
                    mutatorFound = true;
                    m.setAccessible(true);
                    // Pass a dummy value appropriate for the parameter type
                    Class<?> paramType = m.getParameterTypes()[0];
                    Object dummy = paramType.isPrimitive()
                            ? (paramType == boolean.class ? false
                              : paramType == char.class ? '\0'
                              : 0)
                            : null;
                    try {
                        m.invoke(defaultFirst, dummy);
                        fail("Expected UnsupportedOperationException when invoking mutator " + m.getName());
                    } catch (java.lang.reflect.InvocationTargetException ite) {
                        assertTrue("Mutator should throw UnsupportedOperationException",
                                ite.getCause() instanceof UnsupportedOperationException);
                    }
                }
            }
            // If no mutator was found, the immutability contract cannot be verified via reflection,
            // but the test still validates the singleton and non‑null aspects.
        } catch (Exception e) {
            // Any unexpected reflection exception should cause the test to fail.
            fail("Reflection error while testing immutability: " + e);
        }
    }
}
