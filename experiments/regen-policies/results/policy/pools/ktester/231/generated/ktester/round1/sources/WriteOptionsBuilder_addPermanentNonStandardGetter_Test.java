package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentNonStandardGetter_Test {

    /**
     * Holds a reference to the private static map inside WriteOptionsBuilder so we can clean it up after each test.
     */
    private static Map<Class<?>, Map<String, String>> baseNonStandardGettersMap;

    /**
     * Simple class used in the basic‑functionality tests.
     */
    public static class Foo {
        // No getters – we only care about the map state.
    }

    /**
     * A class that has a public field but **no** standard getter.
     */
    public static class NoStandardGetter {

        public int value;

        public int obtainValue() {
            // custom getter we will register
            return value;
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Use reflection to obtain the private static field BASE_NONSTANDARD_GETTERS.
        Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        f.setAccessible(true);
        //noinspection unchecked
        baseNonStandardGettersMap = (Map<Class<?>, Map<String, String>>) f.get(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Remove any entry we may have added for NoStandardGetter to avoid side‑effects on other tests.
        baseNonStandardGettersMap.remove(NoStandardGetter.class);
        // Ensure that any entry added for Foo (or NoStandardGetter from the other test) is removed.
        baseNonStandardGettersMap.remove(Foo.class);
        baseNonStandardGettersMap.remove(NoStandardGetter.class);
    }

    /**
     * Supplies the arguments for {@link #testAddPermanentNonStandardGetter_BasicFunctionality}.
     */
    private static Stream<Arguments> basicFunctionalityProvider() {
        // 1️⃣ First insertion – map should contain exactly one entry.
        Arguments first = Arguments.of("First insertion creates inner map and stores field/method pair", Foo.class, "bar", "getBar", (java.util.function.Consumer<Map<String, String>>) inner -> {
            assertEquals(1, inner.size(), "Inner map should contain exactly one entry");
            assertEquals("getBar", inner.get("bar"), "Stored method name must match");
        });
        // 2️⃣ Second insertion for same class – map should now have two entries.
        Arguments second = Arguments.of("Second insertion adds another field to the same class", Foo.class, "baz", "getBaz", (java.util.function.Consumer<Map<String, String>>) inner -> {
            assertEquals(2, inner.size(), "Inner map should contain two entries");
            assertEquals("getBar", inner.get("bar"), "Existing entry must stay unchanged");
            assertEquals("getBaz", inner.get("baz"), "New entry must be stored");
        });
        // 3️⃣ Overwrite existing field – value should be replaced.
        Arguments overwrite = Arguments.of("Overwriting an existing field replaces its method name", Foo.class, "bar", "retrieveBar", (java.util.function.Consumer<Map<String, String>>) inner -> {
            assertEquals(2, inner.size(), "Inner map size should stay the same after overwrite");
            assertEquals("retrieveBar", inner.get("bar"), "Method name must be overwritten");
            assertEquals("getBaz", inner.get("baz"), "Other entries must remain untouched");
        });
        // The order matters: first add "bar", then "baz", then overwrite "bar".
        return Stream.of(first, second, overwrite);
    }

    /**
     * Supplies the arguments for {@link #testAddPermanentNonStandardGetter_NullHandling}.
     */
    private static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(Arguments.of("Null class reference should cause NPE", null, "someField", "someMethod"), Arguments.of("Null field name should cause NPE", Foo.class, null, "someMethod"), Arguments.of("Null method name should cause NPE", Foo.class, "someField", null));
    }

    @Test
    void testAddPermanentNonStandardGetterChangesAccessorFromFieldToMethod() {
        // 1️⃣  Build options **before** registering the non‑standard getter.
        WriteOptions before = new WriteOptionsBuilder().build();
        Accessor preAccessor = before.getAccessorsForClass(NoStandardGetter.class).stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow(() -> new AssertionError("Accessor for 'value' not found"));
        // Because there is no standard getter, the accessor should be a direct field accessor.
        assertFalse(preAccessor.isMethod(), "Before registration the accessor should be a field");
        // 2️⃣  Register the permanent non‑standard getter.
        WriteOptionsBuilder.addPermanentNonStandardGetter(NoStandardGetter.class, "value", "obtainValue");
        // 3️⃣  Build options **after** the registration.
        WriteOptions after = new WriteOptionsBuilder().build();
        Accessor postAccessor = after.getAccessorsForClass(NoStandardGetter.class).stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow(() -> new AssertionError("Accessor for 'value' not found after registration"));
        // The accessor should now be a method accessor (i.e., isMethod == true).
        assertTrue(postAccessor.isMethod(), "After registration the accessor should be a method (non‑standard getter)");
    }

    /**
     * Parameterized test covering the three basic scenarios:
     *   1️⃣ first insertion for a class,
     *   2️⃣ second insertion for the same class,
     *   3️⃣ overwriting an existing field entry.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicFunctionalityProvider")
    void testAddPermanentNonStandardGetter_BasicFunctionality(String description, Class<?> clazz, String field, String methodName, java.util.function.Consumer<Map<String, String>> postAssert) {
        // Act – register the non‑standard getter.
        WriteOptionsBuilder.addPermanentNonStandardGetter(clazz, field, methodName);
        // Retrieve the inner map for assertions.
        Map<String, String> inner = baseNonStandardGettersMap.get(clazz);
        assertNotNull(inner, "Inner map for class should exist after registration");
        // Apply the scenario‑specific assertions.
        postAssert.accept(inner);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullHandlingProvider")
    void testAddPermanentNonStandardGetter_NullHandling(String description, Class<?> clazz, String field, String methodName) {
        // The method is expected to throw NullPointerException for any null argument.
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentNonStandardGetter(clazz, field, methodName), description);
    }
}
