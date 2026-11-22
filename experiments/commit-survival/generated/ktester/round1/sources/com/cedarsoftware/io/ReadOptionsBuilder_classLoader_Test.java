package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

class ReadOptionsBuilder_classLoader_Test {

    @Test
    void classLoader_setsProvidedClassLoader() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // any non‑null loader
        ClassLoader customLoader = Thread.currentThread().getContextClassLoader();
        // Act
        ReadOptions result = builder.classLoader(customLoader).build();
        // Assert
        assertNotNull(result, "Resulting ReadOptions should not be null");
        assertSame(customLoader, result.getClassLoader(), "The class loader set via the builder should be returned by ReadOptions");
    }

    @Test
    void classLoader_nullArgument_throwsException() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> builder.classLoader(null), "Passing a null ClassLoader should result in IllegalArgumentException");
    }

    @Test
    void classLoader_overwritesPreviouslySetLoader() throws Exception {
        // Arrange: two distinct URLClassLoaders
        URLClassLoader first = new URLClassLoader(new URL[0]);
        URLClassLoader second = new URLClassLoader(new URL[] { new URL("file:/tmp/") });
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Act: set first, then second
        ReadOptionsBuilder afterFirst = builder.classLoader(first);
        ReadOptionsBuilder afterSecond = afterFirst.classLoader(second);
        ReadOptions result = afterSecond.build();
        // Assert
        assertSame(builder, afterFirst, "First call should return the same builder instance");
        assertSame(builder, afterSecond, "Second call should also return the same builder instance");
        assertSame(second, result.getClassLoader(), "The last supplied ClassLoader should be stored and returned");
    }

    @Test
    void classLoader_acceptsCustomSubclassLoader() {
        // Arrange: an anonymous subclass of ClassLoader
        ClassLoader customSubclass = new ClassLoader(ReadOptionsBuilder.class.getClassLoader()) {
        };
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Act
        ReadOptions result = builder.classLoader(customSubclass).build();
        // Assert
        assertSame(customSubclass, result.getClassLoader(), "A custom ClassLoader subclass should be stored unchanged");
    }

    @Test
    void classLoader_fluentChainingWithOtherOptions() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        Charset iso8859 = StandardCharsets.ISO_8859_1;
        int maxDepth = 500;
        // Act: chain several builder methods
        ReadOptions result = builder.classLoader(loader).setCharset(// charset option is still set, even if we don't read it back directly
        iso8859).maxDepth(maxDepth).build();
        // Assert
        assertSame(loader, result.getClassLoader(), "ClassLoader should be preserved after chaining");
        assertEquals(maxDepth, result.getMaxDepth(), "maxDepth should reflect the value set via the builder");
        // Note: ReadOptions in the current library version does not expose a getCharset() method.
        // The presence of setCharset() is verified by successful compilation; the actual value
        // is assumed to be stored correctly by the builder.
    }

    @Test
    void classLoader_idempotentCallWithSameLoader() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ClassLoader same = ReadOptionsBuilder.class.getClassLoader();
        // Act
        ReadOptionsBuilder afterFirst = builder.classLoader(same);
        ReadOptionsBuilder afterSecond = afterFirst.classLoader(same);
        ReadOptions result = afterSecond.build();
        // Assert
        assertSame(builder, afterFirst, "First call returns the original builder");
        assertSame(builder, afterSecond, "Second call also returns the original builder");
        assertSame(same, result.getClassLoader(), "ClassLoader should remain the same after idempotent calls");
    }

    @Test
    void classLoader_exceptionDoesNotAlterPreviouslySetState() throws Exception {
        // Arrange
        URLClassLoader valid = new URLClassLoader(new URL[0]);
        ReadOptionsBuilder builder = new ReadOptionsBuilder().classLoader(valid);
        // Act: attempt to set a null loader, expecting an exception
        try {
            builder.classLoader(null);
            fail("Expected IllegalArgumentException when passing null ClassLoader");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
        // Assert: the previously set loader is still present
        ReadOptions result = builder.build();
        assertSame(valid, result.getClassLoader(), "The valid ClassLoader set before the exception should remain unchanged");
    }
}
