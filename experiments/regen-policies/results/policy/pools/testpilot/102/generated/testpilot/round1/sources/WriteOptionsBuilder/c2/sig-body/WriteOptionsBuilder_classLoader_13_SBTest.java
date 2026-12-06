package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_classLoader_13_SBTest {

    @Test
    public void testClassLoader() throws Exception {
        // Arrange: create a distinct ClassLoader instance
        ClassLoader customLoader = new URLClassLoader(new URL[0], null);

        // Act: set the class loader on the builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.classLoader(customLoader);

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Use reflection again to read the 'classLoader' field from the options object
        Field clField = options.getClass().getDeclaredField("classLoader");
        clField.setAccessible(true);
        Object storedLoader = clField.get(options);

        // Assert: the stored class loader is exactly the one we supplied
        assertSame("The class loader set in WriteOptionsBuilder should be the one provided",
                customLoader, storedLoader);
    }
}
