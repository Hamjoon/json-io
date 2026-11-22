package com.cedarsoftware.io;

// JUnit 4 imports
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

// No external libraries are required; we only use the classes that are part of the
// source code provided (java.lang, java.util, etc.)

/**
 * Comprehensive unit tests for {@link Primitives}.
 *
 * <p>These tests cover:
 * <ul>
 *   <li>All Java primitive types.</li>
 *   <li>All primitive wrapper classes that the library treats as primitives.</li>
 *   <li>Typical non‑primitive classes (e.g., {@link String}, custom class).</li>
 *   <li>Null argument handling (expected {@link NullPointerException}).</li>
 *   <li>All native JSON types defined in {@code NATIVE_JSON_TYPES}.</li>
 *   <li>Classes that are *not* native JSON types.</li>
 * </ul>
 *
 * The test class lives in the same package as {@link Primitives} so it can access
 * the package‑private static fields if needed (although the public API is sufficient
 * for the required coverage).
 */
public class PrimitivesTest {

    /* -------------------------------------------------
     *  Tests for Primitives.isPrimitive(Class<?>)
     * ------------------------------------------------- */

    @Test
    public void testIsPrimitive_WithAllPrimitiveTypes() {
        // Primitive types defined by the JVM
        assertTrue(Primitives.isPrimitive(boolean.class));
        assertTrue(Primitives.isPrimitive(byte.class));
        assertTrue(Primitives.isPrimitive(short.class));
        assertTrue(Primitives.isPrimitive(char.class));
        assertTrue(Primitives.isPrimitive(int.class));
        assertTrue(Primitives.isPrimitive(long.class));
        assertTrue(Primitives.isPrimitive(float.class));
        assertTrue(Primitives.isPrimitive(double.class));
    }

    @Test
    public void testIsPrimitive_WithAllWrapperTypes() {
        // Wrapper classes that the library treats as primitives
        assertTrue(Primitives.isPrimitive(Boolean.class));
        assertTrue(Primitives.isPrimitive(Byte.class));
        assertTrue(Primitives.isPrimitive(Short.class));
        assertTrue(Primitives.isPrimitive(Character.class));
        assertTrue(Primitives.isPrimitive(Integer.class));
        assertTrue(Primitives.isPrimitive(Long.class));
        assertTrue(Primitives.isPrimitive(Float.class));
        assertTrue(Primitives.isPrimitive(Double.class));
    }

    @Test
    public void testIsPrimitive_WithNonPrimitiveClasses() {
        // Regular reference types that are not considered primitives
        assertFalse(Primitives.isPrimitive(String.class));
        assertFalse(Primitives.isPrimitive(Object.class));
        assertFalse(Primitives.isPrimitive(int[].class)); // array of primitives
        assertFalse(Primitives.isPrimitive(Object[].class)); // array of objects
        // A user‑defined class
        class Dummy {}
        assertFalse(Primitives.isPrimitive(Dummy.class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsPrimitive_WithNullArgument() {
        // The implementation directly calls Class.isPrimitive(), which throws NPE on null
        Primitives.isPrimitive(null);
    }

    /* -------------------------------------------------
     *  Tests for Primitives.isNativeJsonType(Class<?>)
     * ------------------------------------------------- */

    @Test
    public void testIsNativeJsonType_WithAllDeclaredNativeTypes() {
        // Primitive wrappers and primitives that are considered “native JSON types”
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
    public void testIsNativeJsonType_WithNonNativeTypes() {
        // Types not present in the NATIVE_JSON_TYPES set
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
        assertFalse(Primitives.isNativeJsonType(int[].class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsNativeJsonType_WithNullArgument() {
        // Same NPE behavior as isPrimitive – the static Set lookup will throw NPE on null.
        Primitives.isNativeJsonType(null);
    }

    /* -------------------------------------------------
     *  Additional sanity checks (optional but helpful)
     * ------------------------------------------------- */

    @Test
    public void testPrimitiveWrapperSetContainsOnlyExpectedClasses() {
        // Verify that the internal set matches the documented wrappers.
        // The test accesses the package‑private field via reflection because it is
        // not part of the public API, but this is acceptable for a thorough unit test.
        try {
            java.lang.reflect.Field field = Primitives.class.getDeclaredField("PRIMITIVE_WRAPPERS");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.Set<Class<?>> wrappers = (java.util.Set<Class<?>>) field.get(null);

            // Expected wrapper classes
            java.util.Set<Class<?>> expected = new java.util.HashSet<>();
            expected.add(Byte.class);
            expected.add(Integer.class);
            expected.add(Long.class);
            expected.add(Double.class);
            expected.add(Character.class);
            expected.add(Float.class);
            expected.add(Boolean.class);
            expected.add(Short.class);

            assertThat(wrappers, is(expected));
        } catch (Exception e) {
            fail("Reflection on PRIMITIVE_WRAPPERS failed: " + e);
        }
    }

    @Test
    public void testNativeJsonTypesSetContainsOnlyExpectedClasses() {
        // Verify that the internal set matches the documented native JSON types.
        try {
            java.lang.reflect.Field field = Primitives.class.getDeclaredField("NATIVE_JSON_TYPES");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.Set<Class<?>> nativeSet = (java.util.Set<Class<?>>) field.get(null);

            java.util.Set<Class<?>> expected = new java.util.HashSet<>();
            expected.add(Long.class);
            expected.add(long.class);
            expected.add(Double.class);
            expected.add(double.class);
            expected.add(String.class);
            expected.add(Boolean.class);
            expected.add(boolean.class);
            expected.add(Object[].class);

            assertThat(nativeSet, is(expected));
        } catch (Exception e) {
            fail("Reflection on NATIVE_JSON_TYPES failed: " + e);
        }
    }
}
