package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#classLoader(ClassLoader)}.
 */
public class ReadOptionsBuilder_classLoader_29_SBDTest {

    @Test
    public void testClassLoader() {
        // -------------------------------------------------
        // Positive case – a non‑null ClassLoader is stored
        // -------------------------------------------------
        ClassLoader customLoader = new ClassLoader() { };
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // invoke the method under test
        builder.classLoader(customLoader);

        try {
            // builder has a private field named "options"
            Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);

            // options has a private field named "converterOptions"
            Field converterField = options.getClass().getDeclaredField("converterOptions");
            converterField.setAccessible(true);
            Object converterOptions = converterField.get(options);

            // converterOptions has a private field named "classloader"
            Field classloaderField = converterOptions.getClass().getDeclaredField("classloader");
            classloaderField.setAccessible(true);
            Object storedLoader = classloaderField.get(converterOptions);

            assertSame("The classloader set via the builder should be stored internally",
                    customLoader, storedLoader);
        } catch (Exception e) {
            fail("Reflection failed while verifying stored classloader: " + e);
        }

        // -------------------------------------------------
        // Negative case – passing null must throw
        // -------------------------------------------------
        try {
            builder.classLoader(null);
            fail("Expected an exception when a null ClassLoader is supplied");
        } catch (Exception e) {
            // The implementation uses Convention.throwIfNull which throws IllegalArgumentException
            // (or possibly NullPointerException). Accept either.
            assertTrue("Exception should be IllegalArgumentException or NullPointerException",
                    e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }
    }
}
