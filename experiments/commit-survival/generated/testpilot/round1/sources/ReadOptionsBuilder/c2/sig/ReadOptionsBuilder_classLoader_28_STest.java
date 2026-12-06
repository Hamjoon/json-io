package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_classLoader_28_STest {

    @Test
    public void testClassLoader() {
        // Create a distinct ClassLoader instance
        ClassLoader customClassLoader = new ClassLoader() {
            // No additional behavior needed for the test
        };

        // Build the ReadOptions with the custom ClassLoader
        ReadOptions options = new ReadOptionsBuilder()
                .classLoader(customClassLoader)
                .build();

        // Verify that the ReadOptions contains the same ClassLoader instance
        assertSame("The class loader set in the builder should be returned by ReadOptions",
                customClassLoader, options.getClassLoader());
    }
}
