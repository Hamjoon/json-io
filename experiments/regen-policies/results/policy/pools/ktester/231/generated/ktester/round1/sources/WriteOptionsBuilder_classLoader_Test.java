package com.cedarsoftware.io;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_classLoader_Test {

    private static Stream<Arguments> basicLoaderProvider() {
        return Stream.of(Arguments.of("URLClassLoader with empty URL array", new URLClassLoader(new URL[0])), Arguments.of("Thread context ClassLoader", Thread.currentThread().getContextClassLoader()));
    }

    @Test
    void classLoader_isAppliedToBuiltOptions() {
        // Arrange – create a distinct ClassLoader (a simple anonymous subclass)
        ClassLoader customLoader = new ClassLoader(WriteOptionsBuilder_classLoader_Test.class.getClassLoader()) {
        };
        // Act – build WriteOptions with the custom loader
        WriteOptions opts = new WriteOptionsBuilder().classLoader(customLoader).build();
        // Assert – the resulting WriteOptions should expose the same loader
        assertSame(customLoader, opts.getClassLoader(), "WriteOptions should return the ClassLoader that was supplied to the builder");
    }

    @Test
    void classLoader_defaultsToClassUtilitiesWhenNotSet() {
        // Act – build WriteOptions without touching the classLoader
        WriteOptions defaultOpts = new WriteOptionsBuilder().build();
        // The default loader is defined in DefaultWriteOptions as:
        // ClassUtilities.getClassLoader(WriteOptionsBuilder.DefaultWriteOptions.class)
        ClassLoader expected = ClassUtilities.getClassLoader(WriteOptionsBuilder.DefaultWriteOptions.class);
        // Assert – the default loader matches the one provided by ClassUtilities
        assertSame(expected, defaultOpts.getClassLoader(), "When no classLoader is supplied, the builder should use the default loader from ClassUtilities");
    }

    @Test
    void classLoader_allowsNullValue() {
        // Act – explicitly set a null loader
        WriteOptions opts = new WriteOptionsBuilder().classLoader(null).build();
        // Assert – the getter should return null (the builder does not guard against null)
        assertNull(opts.getClassLoader(), "Explicitly setting a null ClassLoader should result in a null value in the built options");
    }

    /**
     * Basic functionality – verifies that a non‑null loader is stored and that the
     * builder returns itself for chaining.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicLoaderProvider")
    void classLoader_basicFunctionality(String description, ClassLoader loader) {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Verify method chaining
        WriteOptionsBuilder returned = builder.classLoader(loader);
        assertSame(builder, returned, "classLoader should return the same builder instance for chaining");
        // Build and verify the loader is retained
        WriteOptions opts = builder.build();
        assertSame(loader, opts.getClassLoader(), "The WriteOptions should expose the exact ClassLoader instance that was supplied");
    }

    /**
     * Null handling – confirms that passing {@code null} does not throw and the
     * built options contain a {@code null} loader.
     */
    @Test
    void classLoader_nullHandling() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.classLoader(null);
        assertSame(builder, returned, "classLoader(null) should still return the same builder instance");
        WriteOptions opts = builder.build();
        assertNull(opts.getClassLoader(), "The built WriteOptions should contain a null ClassLoader");
    }

    /**
     * Overwrite behavior – a later call to {@code classLoader} should replace the
     * previously stored loader.
     */
    @Test
    void classLoader_overwriteBehavior() {
        ClassLoader first = new URLClassLoader(new URL[0]);
        ClassLoader second = Thread.currentThread().getContextClassLoader();
        WriteOptionsBuilder builder = new WriteOptionsBuilder().classLoader(// first assignment
        first).classLoader(// overwrite
        second);
        // The builder instance must stay the same throughout the chain
        assertSame(builder, builder.classLoader(second), "Each call to classLoader should return the same builder instance");
        WriteOptions opts = builder.build();
        assertSame(second, opts.getClassLoader(), "After overwriting, the final ClassLoader should be the second one supplied");
    }

    /**
     * Custom subclass loader persistence – ensures an anonymous {@link ClassLoader}
     * subclass survives the {@code build()} step.
     */
    @Test
    void classLoader_customSubclassPersistence() {
        ClassLoader custom = new ClassLoader(WriteOptionsBuilder_classLoader_Test.class.getClassLoader()) {

            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                // delegate to parent – this override is just for test identification
                return super.loadClass(name);
            }
        };
        WriteOptions opts = new WriteOptionsBuilder().classLoader(custom).build();
        assertSame(custom, opts.getClassLoader(), "A user‑defined anonymous ClassLoader must be retained in the resulting WriteOptions");
    }

    /**
     * Chaining with other builder methods – verifies that setting other options
     * does not disturb the previously set ClassLoader.
     */
    @Test
    void classLoader_chainingWithOtherMethods() {
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        WriteOptionsBuilder builder = new WriteOptionsBuilder().classLoader(loader).prettyPrint(true).shortMetaKeys(true);
        // Verify each intermediate call returns the same builder instance
        assertSame(builder, builder.prettyPrint(true), "prettyPrint should return the same builder");
        assertSame(builder, builder.shortMetaKeys(true), "shortMetaKeys should return the same builder");
        WriteOptions opts = builder.build();
        assertAll("All chained options should be present", () -> assertSame(loader, opts.getClassLoader(), "ClassLoader should be the one supplied earlier"), () -> assertTrue(opts.isPrettyPrint(), "prettyPrint flag must be true"), () -> assertTrue(opts.isShortMetaKeys(), "shortMetaKeys flag must be true"));
    }
}