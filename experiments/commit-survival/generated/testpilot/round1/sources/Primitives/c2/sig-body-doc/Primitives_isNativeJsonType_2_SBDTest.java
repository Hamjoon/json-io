package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isNativeJsonType_2_SBDTest {

    @Test
    public void testIsNativeJsonType() {
        // Positive (should be true)
        assertTrue(Primitives.isNativeJsonType(boolean.class));
        assertTrue(Primitives.isNativeJsonType(Boolean.class));
        assertTrue(Primitives.isNativeJsonType(byte.class));
        assertTrue(Primitives.isNativeJsonType(Byte.class));
        assertTrue(Primitives.isNativeJsonType(short.class));
        assertTrue(Primitives.isNativeJsonType(Short.class));
        assertTrue(Primitives.isNativeJsonType(int.class));
        assertTrue(Primitives.isNativeJsonType(Integer.class));
        assertTrue(Primitives.isNativeJsonType(long.class));
        assertTrue(Primitives.isNativeJsonType(Long.class));
        assertTrue(Primitives.isNativeJsonType(float.class));
        assertTrue(Primitives.isNativeJsonType(Float.class));
        assertTrue(Primitives.isNativeJsonType(double.class));
        assertTrue(Primitives.isNativeJsonType(Double.class));
        assertTrue(Primitives.isNativeJsonType(char.class));
        assertTrue(Primitives.isNativeJsonType(Character.class));
        assertTrue(Primitives.isNativeJsonType(String.class));

        // Negative (should be false)
        assertFalse(Primitives.isNativeJsonType(Object.class));
        assertFalse(Primitives.isNativeJsonType(void.class));
        assertFalse(Primitives.isNativeJsonType(Void.class));
        assertFalse(Primitives.isNativeJsonType(java.util.Date.class));
        assertFalse(Primitives.isNativeJsonType(java.math.BigDecimal.class));
    }
}
