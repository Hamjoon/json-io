package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link ReadOptionsBuilder#classLoader(ClassLoader)}.
 */
public class ReadOptionsBuilder_classLoader_29_SBTest {

    @Test
    public void testClassLoader() throws Exception {
        // ----- Positive scenario: non‑null class loader -----
        ClassLoader customLoader = new URLClassLoader(new URL[0], Thread.currentThread().getContextClassLoader());

        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // method should return the same builder (fluent API)
        ReadOptionsBuilder returned = builder.classLoader(customLoader);
        assertSame("classLoader should return the same builder instance", builder, returned);

        // Build the options and inspect the internal field via reflection
        Object readOptions = builder.build(); // returns a ReadOptions instance
        // Access the private 'converterOptions' field
        Field convOptsField = readOptions.getClass().getDeclaredField("converterOptions");
        convOptsField.setAccessible(true);
        Object converterOptions = convOptsField.get(readOptions);

        // Access the private 'classloader' field inside ConverterOptions
        Field classLoaderField = converterOptions.getClass().getDeclaredField("classloader");
        classLoaderField.setAccessible(true);
        Object actualLoader = classLoaderField.get(converterOptions);

        assertSame("The classloader set in the builder must be stored in the options",
                customLoader, actualLoader);

        // ----- Negative scenario: null class loader should throw -----
        try {
            builder.classLoader(null);
            fail("Expected IllegalArgumentException when passing null classloader");
        } catch (IllegalArgumentException e) {
            // Expected path – verify the message contains the expected text
            assertTrue(e.getMessage().toLowerCase().contains("classloader"));
        }
    }
}
