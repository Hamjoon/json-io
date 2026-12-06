package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link Primitives}.
 *
 * <p>The suite follows the collaborative steps described in the prompt:
 * <ol>
 *   <li>List public methods and signatures.</li>
 *   <li>Provide a basic test for each method.</li>
 *   <li>Identify edge‑cases and exception scenarios.</li>
 *   <li>Write tests that target those edge‑cases.</li>
 *   <li>Combine everything into a single test class.</li>
 * </ol>
 *
 * <p>Public methods of {@code Primitives}:
 * <pre>
 *   public static boolean isPrimitive(Class<?> c)
 *   public static boolean isNativeJsonType(Class<?> c)
 * </pre>
 *
 * Both methods are pure static utilities; they throw a {@link NullPointerException}
 * when {@code c} is {@code null} because the implementation dereferences the argument.
 */
public class PrimitivesTest {

    /* ---------------------------------------------------------------------- */
    /* --------------------------- BASIC FUNCTIONALITY ---------------------- */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsPrimitive_withPrimitiveTypes() {
        assertTrue(Primitives.isPrimitive(int.class));
        assertTrue(Primitives.isPrimitive(long.class));
        assertTrue(Primitives.isPrimitive(double.class));
        assertTrue(Primitives.isPrimitive(boolean.class));
        assertTrue(Primitives.isPrimitive(char.class));
        assertTrue(Primitives.isPrimitive(byte.class));
        assertTrue(Primitives.isPrimitive(short.class));
        assertTrue(Primitives.isPrimitive(float.class));
    }

    @Test
    public void testIsPrimitive_withWrapperTypes() {
        assertTrue(Primitives.isPrimitive(Integer.class));
        assertTrue(Primitives.isPrimitive(Long.class));
        assertTrue(Primitives.isPrimitive(Double.class));
        assertTrue(Primitives.isPrimitive(Boolean.class));
        assertTrue(Primitives.isPrimitive(Character.class));
        assertTrue(Primitives.isPrimitive(Byte.class));
        assertTrue(Primitives.isPrimitive(Short.class));
        assertTrue(Primitives.isPrimitive(Float.class));
    }

    @Test
    public void testIsPrimitive_withNonPrimitiveTypes() {
        assertFalse(Primitives.isPrimitive(String.class));
        assertFalse(Primitives.isPrimitive(Object.class));
        assertFalse(Primitives.isPrimitive(Object[].class));
        assertFalse(Primitives.isPrimitive(java.util.Date.class));
    }

    @Test
    public void testIsNativeJsonType_withSupportedTypes() {
        // Primitive wrappers (or primitives) that are considered native JSON types
        assertTrue(Primitives.isNativeJsonType(Long.class));
        assertTrue(Primitives.isNativeJsonType(long.class));
        assertTrue(Primitives.isNativeJsonType(Double.class));
        assertTrue(Primitives.isNativeJsonType(double.class));
        assertTrue(Primitives.isNativeJsonType(String.class));
        assertTrue(Primitives.isNativeJsonType(Boolean.class));
        assertTrue(Primitives.isNativeJsonType(boolean.class));
        assertTrue(Primitives.isNativeJsonType(Object[].class));
    }

    @Test
    public void testIsNativeJsonType_withUnsupportedTypes() {
        assertFalse(Primitives.isNativeJsonType(Integer.class));
        assertFalse(Primitives.isNativeJsonType(int.class));
        assertFalse(Primitives.isNativeJsonType(Float.class));
        assertFalse(Primitives.isNativeJsonType(float.class));
        assertFalse(Primitives.isNativeJsonType(Character.class));
        assertFalse(Primitives.isNativeJsonType(char.class));
        assertFalse(Primitives.isNativeJsonType(Byte.class));
        assertFalse(Primitives.isNativeJsonType(byte.class));
        assertFalse(Primitives.isNativeJsonType(Short.class));
        assertFalse(Primitives.isNativeJsonType(short.class));
        assertFalse(Primitives.isNativeJsonType(Object.class));
        assertFalse(Primitives.isNativeJsonType(java.util.Date.class));
    }

    /* ---------------------------------------------------------------------- */
    /* --------------------------- EDGE CASES -------------------------------- */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testIsPrimitive_nullArgument() {
        Primitives.isPrimitive(null);
    }

    @Test(expected = NullPointerException.class)
    public void testIsNativeJsonType_nullArgument() {
        Primitives.isNativeJsonType(null);
    }

    @Test
    public void testIsPrimitive_withArrayClass() {
        // Array classes are not primitives nor wrappers
        assertFalse(Primitives.isPrimitive(int[].class));
        assertFalse(Primitives.isPrimitive(String[].class));
    }

    @Test
    public void testIsNativeJsonType_withArrayClass() {
        // Only Object[] is explicitly allowed; other array types are not.
        assertTrue(Primitives.isNativeJsonType(Object[].class));
        assertFalse(Primitives.isNativeJsonType(int[].class));
        assertFalse(Primitives.isNativeJsonType(String[].class));
    }

    @Test
    public void testIsPrimitive_withEnumClass() {
        // Enums are not primitives nor wrappers.
        assertFalse(Primitives.isPrimitive(TestEnum.class));
    }

    @Test
    public void testIsNativeJsonType_withEnumClass() {
        // Enums are not part of the native JSON type set.
        assertFalse(Primitives.isNativeJsonType(TestEnum.class));
    }

    /* ---------------------------------------------------------------------- */
    /* --------------------------- SUPPORTING TYPES ------------------------ */
    /* ---------------------------------------------------------------------- */

    // Simple enum used for the enum‑related edge‑case tests.
    private enum TestEnum { ONE, TWO }
}
