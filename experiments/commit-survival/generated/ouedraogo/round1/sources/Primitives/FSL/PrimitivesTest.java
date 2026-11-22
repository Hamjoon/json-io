package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

public class PrimitivesTest {

    /* -------------------------------------------------
     *  Tests for Primitives.isPrimitive(...)
     * ------------------------------------------------- */

    @Test
    public void testIsPrimitive_WithJavaPrimitives() {
        assertTrue(Primitives.isPrimitive(boolean.class));
        assertTrue(Primitives.isPrimitive(byte.class));
        assertTrue(Primitives.isPrimitive(short.class));
        assertTrue(Primitives.isPrimitive(int.class));
        assertTrue(Primitives.isPrimitive(long.class));
        assertTrue(Primitives.isPrimitive(float.class));
        assertTrue(Primitives.isPrimitive(double.class));
        assertTrue(Primitives.isPrimitive(char.class));
    }

    @Test
    public void testIsPrimitive_WithWrapperClasses() {
        assertTrue(Primitives.isPrimitive(Boolean.class));
        assertTrue(Primitives.isPrimitive(Byte.class));
        assertTrue(Primitives.isPrimitive(Short.class));
        assertTrue(Primitives.isPrimitive(Integer.class));
        assertTrue(Primitives.isPrimitive(Long.class));
        assertTrue(Primitives.isPrimitive(Float.class));
        assertTrue(Primitives.isPrimitive(Double.class));
        assertTrue(Primitives.isPrimitive(Character.class));
    }

    @Test
    public void testIsPrimitive_WithNonPrimitiveClasses() {
        assertFalse(Primitives.isPrimitive(String.class));
        assertFalse(Primitives.isPrimitive(Object.class));
        assertFalse(Primitives.isPrimitive(void.class));
        assertFalse(Primitives.isPrimitive(Void.class));
        assertFalse(Primitives.isPrimitive(int[].class));
        assertFalse(Primitives.isPrimitive(Object[].class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsPrimitive_WithNullThrowsNPE() {
        Primitives.isPrimitive(null);
    }

    /* -------------------------------------------------
     *  Tests for Primitives.isNativeJsonType(...)
     * ------------------------------------------------- */

    @Test
    public void testIsNativeJsonType_WithSupportedTypes() {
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
    public void testIsNativeJsonType_WithUnsupportedTypes() {
        assertFalse(Primitives.isNativeJsonType(Integer.class));
        assertFalse(Primitives.isNativeJsonType(int.class));
        assertFalse(Primitives.isNativeJsonType(Float.class));
        assertFalse(Primitives.isNativeJsonType(float.class));
        assertFalse(Primitives.isNativeJsonType(Character.class));
        assertFalse(Primitives.isNativeJsonType(char.class));
        assertFalse(Primitives.isNativeJsonType(Object.class));
        assertFalse(Primitives.isNativeJsonType(int[].class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsNativeJsonType_WithNullThrowsNPE() {
        Primitives.isNativeJsonType(null);
    }

    /* -------------------------------------------------
     *  Miscellaneous sanity checks
     * ------------------------------------------------- */

    @Test
    public void testPrivateConstructor_IsNotInstantiableViaPublicAPI() throws Exception {
        Constructor<Primitives> ctor = Primitives.class.getDeclaredConstructor();
        assertTrue("Constructor must be private", Modifier.isPrivate(ctor.getModifiers()));
        ctor.setAccessible(true);
        Primitives instance = ctor.newInstance();
        assertNotNull("Instance created via reflection should not be null", instance);
    }
}
