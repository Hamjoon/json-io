package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link ReadOptionsBuilder#classLoader(ClassLoader)}.
 */
public class ReadOptionsBuilder_classLoader_29_SBTest {

    @Test
    public void testClassLoader() {
        // Arrange – create a builder and a non‑null class loader
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ClassLoader testLoader = new URLClassLoader(new URL[0]);

        // Act – set the class loader
        ReadOptionsBuilder returned = builder.classLoader(testLoader);

        // Assert – the builder returns itself (fluent API)
        assertSame("Method should return the same builder instance", builder, returned);

        // Assert – the internal options hold the supplied class loader
        try {
            // Access the private 'options' field of the builder
            Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);

            // Access the private 'converterOptions' field inside the options object
            Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
            converterOptionsField.setAccessible(true);
            Object converterOptions = converterOptionsField.get(options);

            // Finally, access the 'classloader' field inside the converter options
            Field classloaderField = converterOptions.getClass().getDeclaredField("classloader");
            classloaderField.setAccessible(true);
            Object storedLoader = classloaderField.get(converterOptions);

            assertSame("Stored class loader should be the one supplied", testLoader, storedLoader);
        } catch (Exception e) {
            fail("Reflection failed while verifying internal state: " + e);
        }

        // -----------------------------------------------------------------
        // Verify that passing a null class loader results in an exception
        // -----------------------------------------------------------------
        try {
            builder.classLoader(null);
            fail("Expected an exception when passing null to classLoader()");
        } catch (RuntimeException e) {
            // The exact exception type depends on Convention.throwIfNull implementation,
            // but it should contain the supplied message.
            assertThat(e.getMessage(), Matchers.containsString("classloader cannot be null"));
        }
    }
}
