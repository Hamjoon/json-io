package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Date;

import static org.junit.Assert.*;

public class Primitives_isNativeJsonType_2_SBDTest {

    @Test
    public void testIsNativeJsonType() {
        // Positive – types that json‑io treats as native JSON types
        assertTrue(Primitives.isNativeJsonType(Boolean.class));
        assertTrue(Primitives.isNativeJsonType(Byte.class));
        assertTrue(Primitives.isNativeJsonType(Short.class));
        assertTrue(Primitives.isNativeJsonType(Integer.class));
        assertTrue(Primitives.isNativeJsonType(Long.class));
        assertTrue(Primitives.isNativeJsonType(Float.class));
        assertTrue(Primitives.isNativeJsonType(Double.class));
        assertTrue(Primitives.isNativeJsonType(Character.class));
        assertTrue(Primitives.isNativeJsonType(String.class));

        // Negative – primitive types themselves are **not** considered native JSON types
        // (json‑io handles them via their wrapper equivalents)
        assertFalse(Primitives.isNativeJsonType(boolean.class));
        assertFalse(Primitives.isNativeJsonType(byte.class));
        assertFalse(Primitives.isNativeJsonType(short.class));
        assertFalse(Primitives.isNativeJsonType(int.class));
        assertFalse(Primitives.isNativeJsonType(long.class));
        assertFalse(Primitives.isNativeJsonType(float.class));
        assertFalse(Primitives.isNativeJsonType(double.class));
        assertFalse(Primitives.isNativeJsonType(char.class));
        assertFalse(Primitives.isNativeJsonType(void.class));

        // Other non‑JSON native types
        assertFalse(Primitives.isNativeJsonType(Object.class));
        assertFalse(Primitives.isNativeJsonType(Void.class));
        assertFalse(Primitives.isNativeJsonType(Date.class));
        assertFalse(Primitives.isNativeJsonType(BigDecimal.class));
    }
}
