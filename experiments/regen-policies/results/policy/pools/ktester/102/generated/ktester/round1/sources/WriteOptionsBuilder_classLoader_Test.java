package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.net.URL;
import java.net.URLClassLoader;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_classLoader_Test {

    /**
     * Provides a set of {@link ClassLoader} instances together with a description.
     */
    private static Stream<Arguments> provideVariousLoaders() {
        ClassLoader system = ClassLoader.getSystemClassLoader();
        ClassLoader anonymous = new ClassLoader() {

            @Override
            protected Class<?> findClass(String name) throws ClassNotFoundException {
                return super.findClass(name);
            }
        };
        return Stream.of(Arguments.of(new URLClassLoader(new URL[0]), "URLClassLoader"), Arguments.of(system, "SystemClassLoader"), Arguments.of(anonymous, "AnonymousClassLoader"));
    }

    @Test
    void classLoader_isStoredAndReturnedByBuild() {
        // GIVEN a custom class loader
        ClassLoader customLoader = new URLClassLoader(new URL[0]);
        // WHEN the builder is instructed to use this loader and then built
        WriteOptions options = new WriteOptionsBuilder().classLoader(customLoader).build();
        // THEN the resulting WriteOptions reports the same loader
        assertSame(customLoader, options.getClassLoader(), "WriteOptions should return the class loader that was set via the builder");
    }

    @Test
    void classLoader_nullIsHandledCorrectly() {
        // GIVEN a null class loader
        // WHEN the builder receives a null loader and is built
        WriteOptions options = new WriteOptionsBuilder().classLoader(null).build();
        // THEN the resulting WriteOptions reports null for its class loader
        assertNull(options.getClassLoader(), "WriteOptions should return null when the builder is given a null class loader");
    }

    @ParameterizedTest(name = "[{index}] classLoader with {1}")
    @MethodSource("provideVariousLoaders")
    void classLoader_variousLoaders_areStoredAndReturned(ClassLoader loader, String description) {
        // GIVEN a builder and a loader supplied by the test data
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // WHEN the loader is set (fluent chaining is verified)
        WriteOptionsBuilder returned = builder.classLoader(loader);
        assertSame(builder, returned, "classLoader() must return the same builder instance for fluent chaining");
        // AND the builder is built
        WriteOptions options = builder.build();
        // THEN the resulting WriteOptions returns the exact loader that was set
        assertSame(loader, options.getClassLoader(), "WriteOptions should return the same " + description + " that was set via the builder");
    }

    @Test
    void classLoader_nullOverridesPreviouslySetNonNullLoader() {
        // GIVEN a builder with a non‑null loader first
        ClassLoader first = new URLClassLoader(new URL[0]);
        WriteOptionsBuilder builder = new WriteOptionsBuilder().classLoader(first);
        // WHEN the loader is later set to null
        builder.classLoader(null);
        WriteOptions options = builder.build();
        // THEN the final WriteOptions reports null
        assertNull(options.getClassLoader(), "A subsequent call to classLoader(null) should reset the stored loader to null");
    }

    @Test
    void classLoader_secondNonNullOverridesFirstNonNull() {
        // GIVEN two distinct non‑null loaders
        ClassLoader first = new URLClassLoader(new URL[0]);
        // another instance
        ClassLoader second = new URLClassLoader(new URL[0]);
        WriteOptionsBuilder builder = new WriteOptionsBuilder().classLoader(// first call
        first).classLoader(// second call should win
        second);
        WriteOptions options = builder.build();
        // THEN the builder reports the second loader
        assertSame(second, options.getClassLoader(), "The last non‑null class loader supplied should overwrite the previous one");
    }

    @Test
    void classLoader_doesNotDisturbPreviouslySetPrettyPrintOption() {
        // GIVEN a builder where prettyPrint(true) is set before classLoader
        WriteOptionsBuilder builder = new WriteOptionsBuilder().prettyPrint(true);
        // WHEN a class loader is added
        ClassLoader loader = new URLClassLoader(new URL[0]);
        builder.classLoader(loader);
        // AND the builder is built
        WriteOptions options = builder.build();
        // THEN prettyPrint remains true
        assertTrue(options.isPrettyPrint(), "Setting a class loader must not alter other options such as prettyPrint");
        // AND the loader is correctly stored
        assertSame(loader, options.getClassLoader(), "The supplied class loader should still be stored correctly");
    }
}