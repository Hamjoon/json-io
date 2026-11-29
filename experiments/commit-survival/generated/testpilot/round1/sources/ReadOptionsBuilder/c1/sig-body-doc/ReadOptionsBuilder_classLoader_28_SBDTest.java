package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_classLoader_28_SBDTest {

    @Test
    public void testClassLoader() {
        // Arrange – create a builder and a distinct ClassLoader instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ClassLoader customLoader = new URLClassLoader(new URL[0], null);

        // Act – set the custom ClassLoader
        builder.classLoader(customLoader);

        // Assert – the internal options must hold the same ClassLoader instance
        try {
            // ReadOptionsBuilder has a private field named "options"
            Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);

            // The options object contains a field "converterOptions"
            Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
            converterOptionsField.setAccessible(true);
            Object converterOptions = converterOptionsField.get(options);

            // The ConverterOptions class contains the field "classloader"
            Field classloaderField = converterOptions.getClass().getDeclaredField("classloader");
            classloaderField.setAccessible(true);
            Object storedLoader = classloaderField.get(converterOptions);

            assertSame("The classloader set via the builder should be stored internally",
                    customLoader, storedLoader);
        } catch (Exception e) {
            fail("Reflection failed while verifying stored classloader: " + e);
        }

        // Additional check – passing null must result in an exception (as per Convention.throwIfNull)
        try {
            builder.classLoader(null);
            fail("Expected an exception when a null ClassLoader is supplied");
        } catch (Exception e) {
            // The library throws IllegalArgumentException for null arguments; accept that or NPE
            assertTrue("Unexpected exception type: " + e,
                    e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }
    }
}
