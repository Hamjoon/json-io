package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

// Mockito not strictly required but kept from template
@ExtendWith(MockitoExtension.class)
class Primitives_isNativeJsonType_Test {

    /**
     * Holds a reference to the mutable Set used by {@link Primitives#isNativeJsonType(Class)}.
     */
    private static Set<Class<?>> nativeJsonTypesSet;

    /**
     * Simple user‑defined class used in the {@code isNativeJsonType_additional} test group.
     */
    static class Dummy {
        // No members required; existence of the class is sufficient for the test.
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Obtain the package‑private static final Set via reflection once for the whole suite.
        try {
            Field field = Primitives.class.getDeclaredField("NATIVE_JSON_TYPES");
            field.setAccessible(true);
            // The field is static, so pass null for the instance.
            @SuppressWarnings("unchecked")
            Set<Class<?>> set = (Set<Class<?>>) field.get(null);
            nativeJsonTypesSet = set;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access Primitives.NATIVE_JSON_TYPES", e);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        nativeJsonTypesSet.clear();
        // Populate with a couple of known types for the positive test cases.
        nativeJsonTypesSet.add(String.class);
        nativeJsonTypesSet.add(Integer.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test to avoid cross‑test contamination.
        nativeJsonTypesSet.clear();
    }

    private static Stream<Arguments> basicCasesProvider() {
        return Stream.of(// Returns true when the provided class is present in the NATIVE_JSON_TYPES set.
        Arguments.of(String.class, true), // Returns false when the provided class is NOT present in the set.
        Arguments.of(Integer.class, false), // Returns false (does not throw) when the input parameter is null.
        Arguments.of(null, false), // Ensures that subclass relationships are not considered; only exact class matches return true.
        Arguments.of(java.util.ArrayList.class, false));
    }

    private static Stream<Arguments> additionalCasesProvider() {
        return Stream.of(// Primitive types (e.g., int) are not stored in NATIVE_JSON_TYPES, therefore false.
        Arguments.of(int.class, false), // Array classes are not considered native JSON types; false for String[].class.
        Arguments.of(String[].class, false), // After dynamically adding java.util.Map.class to NATIVE_JSON_TYPES, true.
        Arguments.of(java.util.Map.class, true), // A user‑defined class (Dummy) added at runtime; true.
        Arguments.of(Dummy.class, true), // Boolean wrapper is not part of the default set; false.
        Arguments.of(Boolean.class, false));
    }

    @Test
    void returnsTrueWhenClassIsRegisteredAsNativeJsonType() {
        assertTrue(Primitives.isNativeJsonType(String.class), "String.class should be reported as a native JSON type");
        assertTrue(Primitives.isNativeJsonType(Integer.class), "Integer.class should be reported as a native JSON type");
    }

    @Test
    void returnsFalseWhenClassIsNotRegisteredAsNativeJsonType() {
        assertFalse(Primitives.isNativeJsonType(Double.class), "Double.class has not been added to the native JSON types set");
        assertFalse(Primitives.isNativeJsonType(Object.class), "Object.class has not been added to the native JSON types set");
    }

    @Test
    void returnsFalseWhenArgumentIsNull() {
        assertFalse(Primitives.isNativeJsonType(null), "Null argument should safely return false");
    }

    /**
     * Parameterized test covering the basic {@code isNativeJsonType} scenarios.
     *
     * <ul>
     *   <li>String.class – present in the set → true</li>
     *   <li>Integer.class – NOT present (removed for this case) → false</li>
     *   <li>null – should safely return false</li>
     *   <li>ArrayList.class – not present → false (ensures no subclass matching)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: isNativeJsonType({0}) == {1}")
    @MethodSource("basicCasesProvider")
    void testBasicIsNativeJsonType(Class<?> input, boolean expected) {
        // Re‑configure the set for each case.
        nativeJsonTypesSet.clear();
        // always present for these tests
        nativeJsonTypesSet.add(String.class);
        // For the Integer‑false case we deliberately do NOT add Integer.class.
        if (expected && input != null && input != String.class) {
            nativeJsonTypesSet.add(input);
        }
        assertEquals(expected, Primitives.isNativeJsonType(input), () -> "Expected " + expected + " for class " + input);
    }

    /**
     * Parameterized test covering the additional edge‑case scenarios.
     *
     * <ul>
     *   <li>int.class – primitive types are never stored → false</li>
     *   <li>String[].class – array types are not native JSON types → false</li>
     *   <li>Map.class – added dynamically in the test → true</li>
     *   <li>Dummy.class – user‑defined class added at runtime → true</li>
     *   <li>Boolean.class – wrapper not in default set → false</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: isNativeJsonType({0}) == {1}")
    @MethodSource("additionalCasesProvider")
    void testAdditionalIsNativeJsonType(Class<?> input, boolean expected) {
        // Start from a clean set.
        nativeJsonTypesSet.clear();
        // Dynamically add classes that are supposed to return true.
        if (expected && input != null) {
            nativeJsonTypesSet.add(input);
        }
        assertEquals(expected, Primitives.isNativeJsonType(input), () -> "Expected " + expected + " for class " + input);
    }
}
