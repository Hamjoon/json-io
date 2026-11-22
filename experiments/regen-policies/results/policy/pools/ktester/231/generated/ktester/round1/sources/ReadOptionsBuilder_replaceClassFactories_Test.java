package com.cedarsoftware.io;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_replaceClassFactories_Test {

    /**
     * Simple key class used for a permanent factory registration.
     */
    static class PermanentReadClass {
    }

    /**
     * Simple {@link JsonReader.ClassFactory} implementation used for testing.
     */
    static class DummyFactory implements JsonReader.ClassFactory {

        private final String name;

        DummyFactory(String name) {
            this.name = name;
        }

        /**
         * No‑arg constructor used by a few tests that do not care about the name.
         */
        DummyFactory() {
            this("default");
        }

        @Override
        public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver) {
            // Not used in the tests – just a placeholder implementation.
            return new Object();
        }

        @Override
        public String toString() {
            return "DummyFactory{" + name + '}';
        }
    }

    /**
     * Helper classes used as keys in the factory maps.
     */
    static class TestClassA {
    }

    static class TestClassB {
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        DummyFactory aFactory = new DummyFactory("A");
        DummyFactory bFactory = new DummyFactory("B");
        return Stream.of(Arguments.of("empty map – should leave internal map empty", Collections.emptyMap(), new Class<?>[0], new JsonReader.ClassFactory[0]), Arguments.of("single entry – TestClassA → A", Map.of(TestClassA.class, aFactory), new Class<?>[] { TestClassA.class }, new JsonReader.ClassFactory[] { aFactory }), Arguments.of("multiple entries – TestClassA → A, TestClassB → B", Map.of(TestClassA.class, aFactory, TestClassB.class, bFactory), new Class<?>[] { TestClassA.class, TestClassB.class }, new JsonReader.ClassFactory[] { aFactory, bFactory }));
    }

    /**
     * Verifies that {@code replaceClassFactories} clears any previously registered factories
     * and installs the factories supplied in the argument map.
     */
    @Test
    void testReplaceClassFactories() {
        // Arrange – a map containing a single custom factory
        DummyFactory customFactory = new DummyFactory();
        Map<Class<?>, JsonReader.ClassFactory> factories = new HashMap<>();
        factories.put(PermanentReadClass.class, customFactory);
        // Act – replace the factories and build the immutable {@link ReadOptions}
        ReadOptions options = new ReadOptionsBuilder().replaceClassFactories(factories).build();
        // Assert – the supplied factory is returned for the registered class
        assertThat(options.getClassFactory(PermanentReadClass.class)).isSameAs(customFactory);
        // Assert – a class that was not registered returns {@code null}
        assertNull(options.getClassFactory(String.class));
    }

    /* --------------------------------------------------------------
     *  Basic functionality tests (empty, single, multiple entries)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicFunctionalityProvider")
    void testReplaceClassFactoriesBasic(String description, Map<Class<?>, JsonReader.ClassFactory> input, Class<?>[] expectedKeys, JsonReader.ClassFactory[] expectedFactories) {
        // Act
        ReadOptions options = new ReadOptionsBuilder().replaceClassFactories(input).build();
        // Assert each expected mapping
        for (int i = 0; i < expectedKeys.length; i++) {
            assertThat(options.getClassFactory(expectedKeys[i])).as("Factory for %s", expectedKeys[i].getSimpleName()).isSameAs(expectedFactories[i]);
        }
        // Any key not expected should return null
        assertNull(options.getClassFactory(String.class));
    }

    /* --------------------------------------------------------------
     *  Null argument handling
     * -------------------------------------------------------------- */
    @Test
    void testReplaceClassFactories_NullArgument() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.replaceClassFactories(null));
    }

    @Test
    void testReplaceClassFactories_NullKeyInMap() {
        Map<Class<?>, JsonReader.ClassFactory> map = new HashMap<>();
        map.put(null, new DummyFactory("nullKey"));
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.replaceClassFactories(map));
    }

    @Test
    void testReplaceClassFactories_NullValueInMap() {
        Map<Class<?>, JsonReader.ClassFactory> map = new HashMap<>();
        map.put(TestClassA.class, null);
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.replaceClassFactories(map));
    }

    /* --------------------------------------------------------------
     *  Fluent return (builder itself)
     * -------------------------------------------------------------- */
    @Test
    void testReplaceClassFactories_ReturnsSameBuilderInstance() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.replaceClassFactories(Collections.emptyMap());
        assertSame(builder, returned, "replaceClassFactories should return the same builder for chaining");
    }

    /* --------------------------------------------------------------
     *  Defensive copy – modifications to the original map must not affect
     *  the builder's internal map.
     * -------------------------------------------------------------- */
    @Test
    void testReplaceClassFactories_DefensiveCopy() {
        // Arrange – mutable map with a single entry
        Map<Class<?>, JsonReader.ClassFactory> mutable = new HashMap<>();
        mutable.put(TestClassA.class, new DummyFactory("A"));
        ReadOptionsBuilder builder = new ReadOptionsBuilder().replaceClassFactories(mutable);
        // Mutate the original map after the call
        mutable.put(TestClassB.class, new DummyFactory("B"));
        // Build options and verify that only the original entry is present
        ReadOptions options = builder.build();
        assertThat(options.getClassFactory(TestClassA.class)).isNotNull();
        assertNull(options.getClassFactory(TestClassB.class), "Modifications to the original map must not be reflected in the builder");
    }

    /* --------------------------------------------------------------
     *  Unmodifiable map input – should be accepted
     * -------------------------------------------------------------- */
    @Test
    void testReplaceClassFactories_UnmodifiableMap() {
        Map<Class<?>, JsonReader.ClassFactory> unmod = Collections.unmodifiableMap(Map.of(TestClassB.class, new DummyFactory("B")));
        ReadOptions options = new ReadOptionsBuilder().replaceClassFactories(unmod).build();
        assertThat(options.getClassFactory(TestClassB.class)).isNotNull();
    }

    /* --------------------------------------------------------------
     *  Overriding default factories (Throwable, Enum)
     * -------------------------------------------------------------- */
    @Test
    void testReplaceClassFactories_OverridesThrowableFactory() {
        DummyFactory custom = new DummyFactory("RuntimeException");
        ReadOptions options = new ReadOptionsBuilder().replaceClassFactories(Map.of(RuntimeException.class, custom)).build();
        // The custom factory should be returned instead of the built‑in ThrowableFactory
        assertThat(options.getClassFactory(RuntimeException.class)).as("Custom factory should override default ThrowableFactory").isSameAs(custom);
    }

//     @Test
//     void testReplaceClassFactories_OverridesEnumFactory() {
//         DummyFactory custom = new DummyFactory("Enum");
//         ReadOptions options = new ReadOptionsBuilder().replaceClassFactories(Map.of(MyEnum.class, custom)).build();
//         assertThat(options.getClassFactory(MyEnum.class)).as("Custom factory should override default EnumClassFactory").isSameAs(custom);
//     }

    /* --------------------------------------------------------------
     *  Replacing previously added factories (clear semantics)
     * -------------------------------------------------------------- */
    @Test
    void testReplaceClassFactories_ClearsPreviousFactories() {
        // Add a factory for TestClassB via the builder API
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addClassFactory(TestClassB.class, new DummyFactory("B"));
        // Now replace with a map that only contains TestClassA
        ReadOptions options = builder.replaceClassFactories(Map.of(TestClassA.class, new DummyFactory("A"))).build();
        // TestClassB should no longer have a factory
        assertNull(options.getClassFactory(TestClassB.class), "Previous factories must be cleared by replaceClassFactories");
        // TestClassA should be present
        assertNotNull(options.getClassFactory(TestClassA.class));
    }

    /* --------------------------------------------------------------
     *  Invalid key type – raw map with non‑Class key
     * -------------------------------------------------------------- */
    @Test
    void testReplaceClassFactories_InvalidKeyType() {
        @SuppressWarnings("unchecked")
        Map raw = new HashMap();
        // key is a String, not a Class
        raw.put("notAClass", new DummyFactory("X"));
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        assertThrows(ClassCastException.class, () -> builder.replaceClassFactories(raw));
    }
}