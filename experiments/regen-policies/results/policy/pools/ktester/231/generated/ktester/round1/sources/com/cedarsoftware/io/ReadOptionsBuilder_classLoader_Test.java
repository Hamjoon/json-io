package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URL;
import java.net.URLClassLoader;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_classLoader_Test {

    /**
     * Provide a variety of non‑null ClassLoader implementations:
     * 1. The current thread's context ClassLoader.
     * 2. An empty URLClassLoader.
     * 3. An anonymous subclass of ClassLoader.
     */
    static Stream<ClassLoader> nonNullClassLoaders() {
        ClassLoader context = Thread.currentThread().getContextClassLoader();
        ClassLoader urlLoader = new URLClassLoader(new URL[0], context);
        ClassLoader anonymous = new ClassLoader() {

            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                return super.loadClass(name);
            }
        };
        return Stream.of(context, urlLoader, anonymous);
    }

    @Test
    void classLoaderIsSetCorrectly() {
        // Arrange – create a distinct ClassLoader instance
        ClassLoader customLoader = new URLClassLoader(new URL[0], getClass().getClassLoader());
        // Act – configure the builder with the custom loader and build the options
        ReadOptions options = new ReadOptionsBuilder().classLoader(customLoader).build();
        // Assert – the resulting ReadOptions should return the same loader
        assertSame(customLoader, options.getClassLoader(), "ReadOptions should expose the ClassLoader that was set via the builder");
    }

    @Test
    void classLoaderRejectsNullArgument() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new ReadOptionsBuilder().classLoader(null), "Passing a null ClassLoader must result in an IllegalArgumentException");
        assertTrue(ex.getMessage().contains("classloader cannot be null"), "Exception message should indicate the null ClassLoader is not allowed");
    }

    /**
     * Verify that a non‑null ClassLoader is accepted, stored in the underlying
     * DefaultConverterOptions, and that the builder returns itself for method‑chaining.
     */
    @ParameterizedTest
    @MethodSource("nonNullClassLoaders")
    void classLoaderIsAcceptedAndChained(ClassLoader loader) {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Act
        ReadOptionsBuilder returned = builder.classLoader(loader);
        ReadOptions options = builder.build();
        // Assert
        // Builder should return the same instance to allow chaining
        assertSame(builder, returned, "classLoader should return the same builder instance");
        // The built ReadOptions must expose the exact ClassLoader we set
        assertSame(loader, options.getClassLoader(), "ReadOptions should expose the ClassLoader that was set via the builder");
    }

    /**
     * Ensure that a later call to {@code classLoader(..)} replaces the previously
     * stored ClassLoader rather than appending or ignoring it.
     */
    @Test
    void laterClassLoaderOverridesEarlierOne() {
        ClassLoader first = Thread.currentThread().getContextClassLoader();
        ClassLoader second = new URLClassLoader(new URL[0], first);
        ReadOptionsBuilder builder = new ReadOptionsBuilder().classLoader(// first assignment
        first).classLoader(// override with second
        second);
        ReadOptions options = builder.build();
        assertSame(second, options.getClassLoader(), "The second ClassLoader should replace the first one in the built options");
    }

    /**
     * Verify that an anonymous subclass of {@link ClassLoader} is accepted and
     * stored without alteration.
     */
    @Test
    void acceptsAnonymousClassLoaderSubclass() {
        ClassLoader custom = new ClassLoader() {

            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                return super.loadClass(name);
            }
        };
        ReadOptions options = new ReadOptionsBuilder().classLoader(custom).build();
        assertSame(custom, options.getClassLoader(), "ReadOptions should return the exact custom anonymous ClassLoader instance supplied");
    }
}
