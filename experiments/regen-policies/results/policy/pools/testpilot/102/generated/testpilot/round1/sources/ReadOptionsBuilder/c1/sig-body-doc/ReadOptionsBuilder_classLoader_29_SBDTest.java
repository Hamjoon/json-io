package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_classLoader_29_SBDTest {

    @Test
    public void testClassLoader() {
        // Arrange – create a builder and a non‑null class loader
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ClassLoader expectedLoader = new URLClassLoader(new URL[0]);

        // Act – set the class loader
        builder.classLoader(expectedLoader);

        // Assert – verify that the internal options hold the same class loader
        try {
            // ReadOptionsBuilder has a private field named "options"
            Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);

            // The options object has a private field named "converterOptions"
            Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
            converterOptionsField.setAccessible(true);
            Object converterOptions = converterOptionsField.get(options);

            // The converterOptions object has a private field named "classloader"
            Field classloaderField = converterOptions.getClass().getDeclaredField("classloader");
            classloaderField.setAccessible(true);
            Object actualLoader = classloaderField.get(converterOptions);

            assertSame("The class loader set via the builder should be stored internally",
                    expectedLoader, actualLoader);
        } catch (Exception e) {
            fail("Reflection failed while inspecting internal state: " + e);
        }

        // Act & Assert – passing a null class loader must throw an exception
        try {
            builder.classLoader(null);
            fail("Expected an exception when a null class loader is supplied");
        } catch (RuntimeException ignored) {
            // Expected path – the builder validates the argument and throws
        }
    }
}
