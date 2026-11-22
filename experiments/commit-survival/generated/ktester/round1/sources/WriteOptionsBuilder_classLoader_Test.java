package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import com.cedarsoftware.util.ClassUtilities;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_classLoader_Test {

    /* -------------------------------------------------------------
     * 4. Custom subclass of ClassLoader
     * ------------------------------------------------------------- */
    private static class MyClassLoader extends ClassLoader {
        // No extra behaviour needed for the test
    }

    /* -------------------------------------------------------------
     * Helper utilities
     * ------------------------------------------------------------- */
    private static ClassLoader getClassLoaderFromOptions(WriteOptions options) throws Exception {
        // WriteOptions does not expose getClassLoader, but the concrete
        // implementation (DefaultWriteOptions) does. Use reflection.
        Method m = options.getClass().getMethod("getClassLoader");
        return (ClassLoader) m.invoke(options);
    }

    private static boolean getPrettyPrintFromOptions(WriteOptions options) throws Exception {
        Method m = options.getClass().getMethod("isPrettyPrint");
        return (boolean) m.invoke(options);
    }

    private static boolean getShortMetaKeysFromOptions(WriteOptions options) throws Exception {
        Method m = options.getClass().getMethod("isShortMetaKeys");
        return (boolean) m.invoke(options);
    }

    /* -------------------------------------------------------------
     * 6. Parameterized test covering several simple scenarios
     * ------------------------------------------------------------- */
    private static Stream<Arguments> classLoaderScenarios() {
        URLClassLoader urlLoader = new URLClassLoader(new URL[0]);
        MyClassLoader myLoader = new MyClassLoader();
        return Stream.of(Arguments.of("nullExplicit", null, null), Arguments.of("urlLoader", urlLoader, urlLoader), Arguments.of("myLoader", myLoader, myLoader), Arguments.of("defaultExplicit", ClassUtilities.getClassLoader(), ClassUtilities.getClassLoader()));
    }

    @Test
    @DisplayName("classLoader(ClassLoader) should store the provided ClassLoader")
    void classLoader_isStored() throws Exception {
        // GIVEN
        ClassLoader mockLoader = mock(ClassLoader.class);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // WHEN
        builder.classLoader(mockLoader);
        WriteOptions built = builder.build();
        // THEN – use reflection to obtain the getter that is not part of the public API
        Method getClassLoader = built.getClass().getMethod("getClassLoader");
        ClassLoader actual = (ClassLoader) getClassLoader.invoke(built);
        assertSame(mockLoader, actual, "The class loader set in the builder must be returned by the built options");
    }

    @Test
    @DisplayName("classLoader(null) should allow a null ClassLoader")
    void classLoader_nullIsAccepted() throws Exception {
        // GIVEN
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // WHEN
        builder.classLoader(null);
        WriteOptions built = builder.build();
        // THEN
        Method getClassLoader = built.getClass().getMethod("getClassLoader");
        ClassLoader actual = (ClassLoader) getClassLoader.invoke(built);
        assertNull(actual, "A null class loader should be stored and returned");
    }

    @Test
    @DisplayName("classLoader(custom URLClassLoader) stores the instance")
    void classLoader_customUrlClassLoaderIsStored() throws Exception {
        URLClassLoader custom = new URLClassLoader(new URL[0]);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.classLoader(custom);
        WriteOptions built = builder.build();
        assertSame(custom, getClassLoaderFromOptions(built), "The same URLClassLoader instance must be returned");
    }

    @Test
    @DisplayName("When classLoader() is never called, default ClassLoader is used")
    void classLoader_defaultWhenNeverCalled() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions built = builder.build();
        ClassLoader expected = ClassUtilities.getClassLoader();
        assertSame(expected, getClassLoaderFromOptions(built), "Default ClassLoader should be used when method is never invoked");
    }

    @Test
    @DisplayName("Fluent API: classLoader returns the same builder instance")
    void classLoader_returnsSameBuilder() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.classLoader(mock(ClassLoader.class));
        assertSame(builder, returned, "Method should return the same builder for chaining");
    }

    /* -------------------------------------------------------------
     * 2. Overriding behavior – multiple calls
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Subsequent classLoader call overrides previous value")
    void classLoader_subsequentOverride() throws Exception {
        URLClassLoader first = new URLClassLoader(new URL[0]);
        URLClassLoader second = new URLClassLoader(new URL[0]);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.classLoader(first).classLoader(second);
        WriteOptions built = builder.build();
        assertSame(second, getClassLoaderFromOptions(built), "The last supplied ClassLoader must win");
    }

    @Test
    @DisplayName("Calling classLoader(null) then non‑null overrides the null")
    void classLoader_nullThenNonNullOverrides() throws Exception {
        URLClassLoader nonNull = new URLClassLoader(new URL[0]);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.classLoader(null).classLoader(nonNull);
        WriteOptions built = builder.build();
        assertSame(nonNull, getClassLoaderFromOptions(built), "Non‑null loader should override previous null assignment");
    }

    @Test
    @DisplayName("Calling classLoader(non‑null) then null results in null")
    void classLoader_nonNullThenNullResultsInNull() throws Exception {
        URLClassLoader nonNull = new URLClassLoader(new URL[0]);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.classLoader(nonNull).classLoader(null);
        WriteOptions built = builder.build();
        assertNull(getClassLoaderFromOptions(built), "Null assignment should clear previously set ClassLoader");
    }

    @Test
    @DisplayName("Explicitly passing the default ClassLoader works like the implicit default")
    void classLoader_explicitDefault() throws Exception {
        ClassLoader defaultLoader = ClassUtilities.getClassLoader();
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.classLoader(defaultLoader);
        WriteOptions built = builder.build();
        assertSame(defaultLoader, getClassLoaderFromOptions(built), "Explicit default loader must be stored unchanged");
    }

    /* -------------------------------------------------------------
     * 3. Builder reusability – each build captures current state
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Each build call captures the ClassLoader at that moment")
    void classLoader_builderReusability() throws Exception {
        URLClassLoader first = new URLClassLoader(new URL[0]);
        URLClassLoader second = new URLClassLoader(new URL[0]);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // First build with first loader
        builder.classLoader(first);
        WriteOptions firstBuilt = builder.build();
        // Change loader and build again
        builder.classLoader(second);
        WriteOptions secondBuilt = builder.build();
        assertSame(first, getClassLoaderFromOptions(firstBuilt), "First built options must retain first loader");
        assertSame(second, getClassLoaderFromOptions(secondBuilt), "Second built options must retain second loader");
    }

    @Test
    @DisplayName("User‑defined ClassLoader subclass is stored unchanged")
    void classLoader_customSubclassIsStored() throws Exception {
        MyClassLoader myLoader = new MyClassLoader();
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.classLoader(myLoader);
        WriteOptions built = builder.build();
        assertSame(myLoader, getClassLoaderFromOptions(built), "Custom subclass instance must be returned unchanged");
    }

    /* -------------------------------------------------------------
     * 5. Ensure unrelated options stay at their defaults
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Setting ClassLoader does not modify other default options")
    void classLoader_doesNotAffectOtherOptions() throws Exception {
        URLClassLoader custom = new URLClassLoader(new URL[0]);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.classLoader(custom);
        WriteOptions built = builder.build();
        assertFalse(getPrettyPrintFromOptions(built), "prettyPrint should remain false (default)");
        assertFalse(getShortMetaKeysFromOptions(built), "shortMetaKeys should remain false (default)");
        assertSame(custom, getClassLoaderFromOptions(built), "Custom ClassLoader must still be stored");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("classLoaderScenarios")
    @DisplayName("Parameterized: verify classLoader stores the supplied value")
    void parameterized_classLoaderStoresValue(String label, ClassLoader supplied, ClassLoader expected) throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Only call classLoader when the test case is not the "default implicit" case.
        if (!"defaultImplicit".equals(label)) {
            builder.classLoader(supplied);
        }
        WriteOptions built = builder.build();
        assertSame(expected, getClassLoaderFromOptions(built), "Builder should store the expected ClassLoader for case: " + label);
    }
}