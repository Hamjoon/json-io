package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link WriteOptionsBuilder#classLoader(ClassLoader)}.
 */
public class WriteOptionsBuilder_classLoader_13_SBTest {

    @Test
    public void testClassLoader() throws Exception {
        // Arrange: create a distinct ClassLoader instance
        URL[] emptyUrls = new URL[0];
        ClassLoader customLoader = new URLClassLoader(emptyUrls, null);

        // Act: create a builder and set the class loader
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.classLoader(customLoader);

        // Assert: the method returns the same builder (fluent API)
        assertSame("classLoader should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal options object
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("Internal options object should not be null", options);

        // Use reflection to read the classLoader field from the options object
        Field classLoaderField = options.getClass().getDeclaredField("classLoader");
        classLoaderField.setAccessible(true);
        Object storedLoader = classLoaderField.get(options);

        // Verify that the stored class loader is exactly the one we supplied
        assertSame("The classLoader stored in options should be the custom loader",
                customLoader, storedLoader);
    }
}
