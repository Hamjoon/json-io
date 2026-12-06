package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_classLoader_29_STest {

    @Test
    public void testClassLoader() {
        // Arrange: create a distinct ClassLoader instance
        ClassLoader customLoader = new URLClassLoader(new URL[0], null);

        // Act: configure the builder with the custom ClassLoader and build the options
        ReadOptions options = new ReadOptionsBuilder()
                .classLoader(customLoader)
                .build();

        // Assert: the resulting ReadOptions must contain the same ClassLoader instance
        assertNotNull("ReadOptions should not be null", options);
        assertSame("ClassLoader set via builder should be returned by ReadOptions",
                customLoader, options.getClassLoader());
    }
}
