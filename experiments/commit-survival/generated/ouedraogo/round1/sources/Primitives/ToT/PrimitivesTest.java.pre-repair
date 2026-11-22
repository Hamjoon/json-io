package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class PrimitivesTest {

    /*-------------------- isPrimitive() tests --------------------*/

    @Test
    public void primitiveIntIsRecognized() {
        assertTrue("int primitive should be recognized", Primitives.isPrimitive(int.class));
    }

    @Test
    public void wrapperIntegerIsRecognized() {
        assertTrue("Integer wrapper should be recognized", Primitives.isPrimitive(Integer.class));
    }

    @Test
    public void primitiveCharIsRecognized() {
        assertTrue("char primitive should be recognized", Primitives.isPrimitive(char.class));
    }

    @Test
    public void wrapperCharacterIsRecognized() {
        assertTrue("Character wrapper should be recognized", Primitives.isPrimitive(Character.class));
    }

    @Test
    public void primitiveBooleanIsRecognized() {
        assertTrue("boolean primitive should be recognized", Primitives.isPrimitive(boolean.class));
    }

    @Test
    public void wrapperBooleanIsRecognized() {
        assertTrue("Boolean wrapper should be recognized", Primitives.isPrimitive(Boolean.class));
    }

    @Test
    public void nonPrimitiveStringIsNotRecognized() {
        assertFalse("String is not a Java primitive nor a wrapper", Primitives.isPrimitive(String.class));
    }

    @Test
    public void arrayOfPrimitivesIsNotRecognized() {
        assertFalse("int[] is not a primitive nor a wrapper", Primitives.isPrimitive(int[].class));
    }

    @Test
    public void nullArgumentThrowsNPE() {
        try {
            Primitives.isPrimitive(null);
            fail("Calling isPrimitive(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }

    /*-------------------- isNativeJsonType() tests --------------------*/

    @Test
    public void nativeJsonLongClassIsRecognized() {
        assertTrue("Long.class should be a native JSON type", Primitives.isNativeJsonType(Long.class));
    }

    @Test
    public void nativeJsonLongPrimitiveIsRecognized() {
        assertTrue("long.class should be a native JSON type", Primitives.isNativeJsonType(long.class));
    }

    @Test
    public void nativeJsonDoubleClassIsRecognized() {
        assertTrue("Double.class should be a native JSON type", Primitives.isNativeJsonType(Double.class));
    }

    @Test
    public void nativeJsonDoublePrimitiveIsRecognized() {
        assertTrue("double.class should be a native JSON type", Primitives.isNativeJsonType(double.class));
    }

    @Test
    public void nativeJsonStringClassIsRecognized() {
        assertTrue("String.class should be a native JSON type", Primitives.isNativeJsonType(String.class));
    }

    @Test
    public void nativeJsonBooleanClassIsRecognized() {
        assertTrue("Boolean.class should be a native JSON type", Primitives.isNativeJsonType(Boolean.class));
    }

    @Test
    public void nativeJsonBooleanPrimitiveIsRecognized() {
        assertTrue("boolean.class should be a native JSON type", Primitives.isNativeJsonType(boolean.class));
    }

    @Test
    public void nativeJsonObjectArrayIsRecognized() {
        assertTrue("Object[].class should be a native JSON type", Primitives.isNativeJsonType(Object[].class));
    }

    @Test
    public void nonNativeJsonIntegerClassIsNotRecognized() {
        // Integer is a wrapper but not listed in NATIVE_JSON_TYPES
        assertFalse("Integer.class should NOT be a native JSON type", Primitives.isNativeJsonType(Integer.class));
    }

    @Test
    public void nonNativeJsonFloatPrimitiveIsNotRecognized() {
        assertFalse("float.class should NOT be a native JSON type", Primitives.isNativeJsonType(float.class));
    }

    @Test
    public void nonNativeJsonCustomClassIsNotRecognized() {
        class Custom {}
        assertFalse("Custom class should NOT be a native JSON type", Primitives.isNativeJsonType(Custom.class));
    }

    @Test
    public void nullArgumentForNativeJsonReturnsFalse() {
        // NATIVE_JSON_TYPES.contains(null) returns false, no NPE is thrown
        assertFalse("null argument should return false for isNativeJsonType", Primitives.isNativeJsonType(null));
    }
}
