package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.URL;
import java.net.URLClassLoader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the {@code classLoader(ClassLoader)} method of {@link ReadOptionsBuilder}.
 */
public class ReadOptionsBuilder_classLoader_29_SDTest {

    @Test
    public void testClassLoader() throws Exception {
        // Create a distinct ClassLoader instance to use in the test
        ClassLoader customLoader = new URLClassLoader(new URL[0], null);

        // Build the options using the builder and set the custom ClassLoader
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.classLoader(customLoader);

        // The builder creates a ReadOptions instance via the build() method.
        // The concrete type of the returned object is not part of the public API,
        // so we use reflection to verify that the ClassLoader was stored correctly.
        Object readOptions = builder.build();

        // First try to use a public getter if it exists
        Class<?> optionsClass = readOptions.getClass();
        ClassLoader storedLoader = null;
        try {
            Method getter = optionsClass.getMethod("getClassLoader");
            storedLoader = (ClassLoader) getter.invoke(readOptions);
        } catch (NoSuchMethodException ignored) {
            // No public getter – fall back to direct field access
            Field field = optionsClass.getDeclaredField("classLoader");
            field.setAccessible(true);
            storedLoader = (ClassLoader) field.get(readOptions);
        }

        // Verify that the stored ClassLoader is exactly the one we supplied
        assertSame("The ClassLoader set via the builder should be stored unchanged",
                customLoader, storedLoader);
    }
}
