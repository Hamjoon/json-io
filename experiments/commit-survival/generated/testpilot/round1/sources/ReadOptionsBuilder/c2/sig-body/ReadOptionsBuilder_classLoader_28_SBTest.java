package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#classLoader(ClassLoader)}.
 */
public class ReadOptionsBuilder_classLoader_28_SBTest {

    @Test
    public void testClassLoader() {
        // Arrange – create a builder and a custom class loader
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ClassLoader customLoader = new ClassLoader() { /* empty */ };

        // Act – set the class loader
        ReadOptionsBuilder returned = builder.classLoader(customLoader);

        // Assert – the builder returns itself (fluent API)
        assertSame("Builder should return itself for fluent chaining", builder, returned);

        // Assert – the internal options hold the supplied class loader
        try {
            // Access the private 'options' field of the builder
            Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);

            // Access the private 'converterOptions' field of the options object
            Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
            converterOptionsField.setAccessible(true);
            Object converterOptions = converterOptionsField.get(options);

            // Access the private 'classloader' field of the converterOptions object
            Field classloaderField = converterOptions.getClass().getDeclaredField("classloader");
            classloaderField.setAccessible(true);
            Object storedLoader = classloaderField.get(converterOptions);

            assertSame("The stored class loader should be the one supplied", customLoader, storedLoader);
        } catch (Exception e) {
            fail("Reflection failed while verifying stored class loader: " + e);
        }

        // -----------------------------------------------------------------
        // Negative test – passing null must result in an IllegalArgumentException
        // -----------------------------------------------------------------
        try {
            builder.classLoader(null);
            fail("Expected IllegalArgumentException when passing null class loader");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message contains the expected text
            assertThat(e.getMessage(), Matchers.containsString("classloader cannot be null"));
        }
    }
}
