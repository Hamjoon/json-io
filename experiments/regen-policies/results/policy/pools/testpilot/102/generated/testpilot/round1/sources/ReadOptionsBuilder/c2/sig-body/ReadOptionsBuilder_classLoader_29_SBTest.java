package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_classLoader_29_SBTest {

    @Test
    public void testClassLoader() throws Exception {
        // Arrange – create a distinct ClassLoader instance
        ClassLoader customLoader = new URLClassLoader(new URL[0]);

        // Act – set the class loader on a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.classLoader(customLoader);

        // Assert – the builder should be returned (fluent API)
        assertSame("Builder should return itself", builder, returned);

        // Use reflection to reach the internal options and verify the classloader was stored
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        Field classloaderField = converterOptions.getClass().getDeclaredField("classloader");
        classloaderField.setAccessible(true);
        Object storedLoader = classloaderField.get(converterOptions);

        assertSame("The stored classloader must be the one supplied", customLoader, storedLoader);

        // Negative test – passing null must result in an exception (Convention.throwIfNull)
        try {
            builder.classLoader(null);
            fail("Expected an exception when passing null classloader");
        } catch (Exception e) {
            // Convention.throwIfNull typically throws IllegalArgumentException
            assertTrue("Exception should be IllegalArgumentException or NullPointerException",
                    e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }
    }
}
