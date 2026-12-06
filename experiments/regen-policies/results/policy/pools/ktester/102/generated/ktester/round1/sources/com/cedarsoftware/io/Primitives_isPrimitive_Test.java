package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Primitives_isPrimitive_Test {

    /**
     * Holds a reference to the mutable {@code PRIMITIVE_WRAPPERS} set.
     */
    private static Set<Class<?>> primitiveWrappers;

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Access the package‑private static field via reflection.
        Field field = Primitives.class.getDeclaredField("PRIMITIVE_WRAPPERS");
        field.setAccessible(true);
        // The field is static, so the instance argument is {@code null}.
        // The cast is safe because we know the exact type.
        primitiveWrappers = (Set<Class<?>>) field.get(null);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        primitiveWrappers.clear();
        // Populate the set with the standard Java wrapper types that the library
        // expects to treat as primitives.
        primitiveWrappers.add(Boolean.class);
        primitiveWrappers.add(Byte.class);
        primitiveWrappers.add(Character.class);
        primitiveWrappers.add(Short.class);
        primitiveWrappers.add(Integer.class);
        primitiveWrappers.add(Long.class);
        primitiveWrappers.add(Float.class);
        primitiveWrappers.add(Double.class);
        primitiveWrappers.add(Void.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up for safety; not strictly required because @BeforeEach clears it.
        primitiveWrappers.clear();
    }

    /**
     * Primitive Java types – always expected to be {@code true}.
     */
    private static Stream<Arguments> primitiveTypesProvider() {
        return Stream.of(Arguments.of(int.class, true, "int primitive"), Arguments.of(boolean.class, true, "boolean primitive"), Arguments.of(byte.class, true, "byte primitive"), Arguments.of(char.class, true, "char primitive"), Arguments.of(short.class, true, "short primitive"), Arguments.of(long.class, true, "long primitive"), Arguments.of(float.class, true, "float primitive"), Arguments.of(double.class, true, "double primitive"), Arguments.of(void.class, true, "void primitive"));
    }

    /**
     * Wrapper classes – the expected result depends on whether the wrapper is
     * present in {@code PRIMITIVE_WRAPPERS}.
     */
    private static Stream<Arguments> wrapperTypesProvider() {
        return Stream.of(// Present in the set → true
        Arguments.of(Integer.class, true, true, "Integer wrapper present"), Arguments.of(Boolean.class, true, true, "Boolean wrapper present"), // Not present in the set → false
        Arguments.of(Integer.class, false, false, "Integer wrapper absent"), Arguments.of(Boolean.class, false, false, "Boolean wrapper absent"));
    }

    /**
     * Types that are neither primitives nor registered wrappers – always {@code false}.
     */
    private static Stream<Arguments> nonPrimitiveProvider() {
        return Stream.of(Arguments.of(String.class, false, "String is not primitive nor wrapper"), Arguments.of(Object.class, false, "Object is not primitive nor wrapper"), Arguments.of(java.util.Date.class, false, "Date is not primitive nor wrapper"), Arguments.of(int[].class, false, "Array of primitives is not a primitive type"));
    }

    /**
     * Edge‑case scenarios (void, Void wrapper with/without registration, null).
     */
    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(// void primitive – always true
        Arguments.of(void.class, true, true, "void primitive"), // Void wrapper present → true
        Arguments.of(Void.class, true, true, "Void wrapper present"), // Void wrapper absent → false
        Arguments.of(Void.class, false, false, "Void wrapper absent"));
    }

    @Test
    void primitiveTypesShouldReturnTrue() {
        assertTrue(Primitives.isPrimitive(int.class), "int primitive should be recognised");
        assertTrue(Primitives.isPrimitive(boolean.class), "boolean primitive should be recognised");
        assertTrue(Primitives.isPrimitive(byte.class), "byte primitive should be recognised");
        assertTrue(Primitives.isPrimitive(char.class), "char primitive should be recognised");
        assertTrue(Primitives.isPrimitive(short.class), "short primitive should be recognised");
        assertTrue(Primitives.isPrimitive(long.class), "long primitive should be recognised");
        assertTrue(Primitives.isPrimitive(float.class), "float primitive should be recognised");
        assertTrue(Primitives.isPrimitive(double.class), "double primitive should be recognised");
        assertTrue(Primitives.isPrimitive(void.class), "void primitive should be recognised");
    }

    @Test
    void wrapperTypesShouldReturnTrueWhenPresentInSet() {
        // All wrappers have been added in @BeforeEach, so each should now be recognised.
        assertTrue(Primitives.isPrimitive(Boolean.class), "Boolean wrapper should be recognised");
        assertTrue(Primitives.isPrimitive(Byte.class), "Byte wrapper should be recognised");
        assertTrue(Primitives.isPrimitive(Character.class), "Character wrapper should be recognised");
        assertTrue(Primitives.isPrimitive(Short.class), "Short wrapper should be recognised");
        assertTrue(Primitives.isPrimitive(Integer.class), "Integer wrapper should be recognised");
        assertTrue(Primitives.isPrimitive(Long.class), "Long wrapper should be recognised");
        assertTrue(Primitives.isPrimitive(Float.class), "Float wrapper should be recognised");
        assertTrue(Primitives.isPrimitive(Double.class), "Double wrapper should be recognised");
        assertTrue(Primitives.isPrimitive(Void.class), "Void wrapper should be recognised");
    }

    @Test
    void nonPrimitiveNonWrapperShouldReturnFalse() {
        assertFalse(Primitives.isPrimitive(String.class), "String is not a primitive nor a wrapper");
        assertFalse(Primitives.isPrimitive(Object.class), "Object is not a primitive nor a wrapper");
        assertFalse(Primitives.isPrimitive(java.util.Date.class), "Date is not a primitive nor a wrapper");
    }

    @Test
    void nullArgumentShouldThrowNullPointerException() {
        // The implementation directly calls c.isPrimitive(), so a NPE is expected.
        assertThrows(NullPointerException.class, () -> Primitives.isPrimitive(null));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("wrapperTypesProvider")
    void wrapperTypesShouldRespectSetPresence(Class<?> wrapperClass, boolean presentInSet, boolean expected, String description) {
        // Adjust the wrapper set according to the test case.
        if (presentInSet) {
            primitiveWrappers.add(wrapperClass);
        } else {
            primitiveWrappers.remove(wrapperClass);
        }
        assertEquals(expected, Primitives.isPrimitive(wrapperClass), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("nonPrimitiveProvider")
    void nonPrimitiveTypesShouldReturnFalse(Class<?> clazz, boolean expected, String description) {
        assertEquals(expected, Primitives.isPrimitive(clazz), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("edgeCasesProvider")
    void edgeCasesShouldReturnExpected(Class<?> clazz, boolean presentInSet, boolean expected, String description) {
        // For the Void wrapper we may need to add/remove it from the set.
        if (clazz == Void.class) {
            if (presentInSet) {
                primitiveWrappers.add(Void.class);
            } else {
                primitiveWrappers.remove(Void.class);
            }
        }
        assertEquals(expected, Primitives.isPrimitive(clazz), description);
    }
}
