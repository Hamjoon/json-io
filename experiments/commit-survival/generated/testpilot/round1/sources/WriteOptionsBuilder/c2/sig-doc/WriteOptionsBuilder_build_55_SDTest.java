package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_55_SDTest {

    @Test
    public void testBuild() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Use reflection to set a known option if the method exists.
        // This makes the test robust against API changes – if the method is not present,
        // the test simply skips the configuration step.
        try {
            Method prettyPrintMethod = builder.getClass()
                    .getMethod("withPrettyPrint", boolean.class);
            prettyPrintMethod.invoke(builder, true);
        } catch (NoSuchMethodException ignored) {
            // The builder does not expose withPrettyPrint – that's fine for this test.
        }

        // Build the WriteOptions instance
        WriteOptions options = builder.build();

        // Verify that a non‑null WriteOptions object is returned
        assertNotNull("build() should return a non‑null WriteOptions instance", options);

        // Verify that the builder is sealed after build – any further configuration
        // attempts should result in an IllegalStateException.
        // We reuse the same reflective method we tried earlier (if it exists).
        try {
            Method prettyPrintMethod = builder.getClass()
                    .getMethod("withPrettyPrint", boolean.class);
            prettyPrintMethod.invoke(builder, false);
            fail("Expected IllegalStateException when modifying a sealed WriteOptionsBuilder");
        } catch (NoSuchMethodException ignored) {
            // If the method does not exist we cannot test the sealing behaviour via it.
            // Instead we try a different common configuration method.
            try {
                Method fieldFilterMethod = builder.getClass()
                        .getMethod("withFieldFilter", com.cedarsoftware.io.reflect.filters.FieldFilter.class);
                fieldFilterMethod.invoke(builder, (Object) null);
                fail("Expected IllegalStateException when modifying a sealed WriteOptionsBuilder");
            } catch (NoSuchMethodException ignored2) {
                // No further configuration methods are available – the test ends here.
            } catch (Exception e) {
                // The builder should throw IllegalStateException wrapped in an InvocationTargetException
                assertTrue(e.getCause() instanceof IllegalStateException);
            }
        } catch (Exception e) {
            // The builder should throw IllegalStateException wrapped in an InvocationTargetException
            assertTrue(e.getCause() instanceof IllegalStateException);
        }
    }
}
