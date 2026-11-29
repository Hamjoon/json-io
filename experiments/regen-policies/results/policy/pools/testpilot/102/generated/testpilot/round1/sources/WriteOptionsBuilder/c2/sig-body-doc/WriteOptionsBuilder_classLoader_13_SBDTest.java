package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link WriteOptionsBuilder#classLoader(ClassLoader)}.
 */
public class WriteOptionsBuilder_classLoader_13_SBDTest {

    @Test
    public void testClassLoader() {
        // Arrange: create a mock ClassLoader
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);

        // Act: set the class loader on the builder and build the options
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.classLoader(mockLoader);
        WriteOptions options = builder.build();

        // Assert: the options should contain the same ClassLoader instance
        assertSame("The class loader set on the builder should be propagated to WriteOptions",
                mockLoader, options.getClassLoader());
    }
}
