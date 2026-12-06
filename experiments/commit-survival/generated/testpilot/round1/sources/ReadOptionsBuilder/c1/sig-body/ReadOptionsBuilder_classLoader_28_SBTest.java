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
public class ReadOptionsBuilder_classLoader_28_SBTest {

    @Test
    public void testClassLoader() throws Exception {
        // Arrange – create a builder and a distinct class loader
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ClassLoader customLoader = new URLClassLoader(new URL[0], null);

        // Act – set the class loader
        ReadOptionsBuilder returned = builder.classLoader(customLoader);

        // Assert – the same builder instance is returned
        assertSame("classLoader should return the same builder instance", builder, returned);

        // Use reflection to reach the internal field where the class loader is stored:
        //   builder.options.converterOptions.classloader
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        Field classloaderField = converterOptions.getClass().getDeclaredField("classloader");
        classloaderField.setAccessible(true);
        Object storedLoader = classloaderField.get(converterOptions);

        assertSame("The class loader set via the builder must be stored internally", customLoader, storedLoader);

        // -----------------------------------------------------------------
        // Verify that a null argument is rejected with an IllegalArgumentException
        // (the exact exception type is defined by Convention.throwIfNull)
        // -----------------------------------------------------------------
        try {
            builder.classLoader(null);
            fail("Expected an IllegalArgumentException when passing null classloader");
        } catch (IllegalArgumentException | NullPointerException e) {
            // Expected path – the message should contain the hint from the source code
            assertTrue(e.getMessage().contains("classloader cannot be null"));
        }
    }
}
