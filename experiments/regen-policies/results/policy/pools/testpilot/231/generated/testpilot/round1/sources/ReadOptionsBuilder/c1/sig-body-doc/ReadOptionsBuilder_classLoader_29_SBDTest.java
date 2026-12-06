package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link ReadOptionsBuilder#classLoader(ClassLoader)}.
 */
public class ReadOptionsBuilder_classLoader_29_SBDTest {

    @Test
    public void testClassLoader() throws Exception {
        // -------------------------------------------------
        // Positive case – a non‑null ClassLoader is stored
        // -------------------------------------------------
        ClassLoader customLoader = new URLClassLoader(new URL[0], getClass().getClassLoader());

        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.classLoader(customLoader); // method under test

        // Use reflection to reach the private fields that hold the classloader
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder); // should be a ReadOptions instance

        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options); // inner ConverterOptions

        Field classLoaderField = converterOptions.getClass().getDeclaredField("classloader");
        classLoaderField.setAccessible(true);
        Object storedLoader = classLoaderField.get(converterOptions);

        assertSame("The classloader set via the builder must be stored unchanged",
                customLoader, storedLoader);

        // -------------------------------------------------
        // Negative case – passing null must throw
        // -------------------------------------------------
        try {
            builder.classLoader(null);
            fail("Expected IllegalArgumentException when passing null classloader");
        } catch (IllegalArgumentException e) {
            // The library uses Convention.throwIfNull which produces this message
            assertThat(e.getMessage(), containsString("classloader cannot be null"));
        }
    }
}
