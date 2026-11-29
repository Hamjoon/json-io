package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_isPrimitive_19_SBDTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types – should return true
        assertTrue(MetaUtils.isPrimitive(boolean.class));
        assertTrue(MetaUtils.isPrimitive(byte.class));
        assertTrue(MetaUtils.isPrimitive(char.class));
        assertTrue(MetaUtils.isPrimitive(short.class));
        assertTrue(MetaUtils.isPrimitive(int.class));
        assertTrue(MetaUtils.isPrimitive(long.class));
        assertTrue(MetaUtils.isPrimitive(float.class));
        assertTrue(MetaUtils.isPrimitive(double.class));
        assertTrue(MetaUtils.isPrimitive(void.class));

        // Non‑primitive types – should return false
        assertFalse(MetaUtils.isPrimitive(Boolean.class));
        assertFalse(MetaUtils.isPrimitive(Byte.class));
        assertFalse(MetaUtils.isPrimitive(Character.class));
        assertFalse(MetaUtils.isPrimitive(Short.class));
        assertFalse(MetaUtils.isPrimitive(Integer.class));
        assertFalse(MetaUtils.isPrimitive(Long.class));
        assertFalse(MetaUtils.isPrimitive(Float.class));
        assertFalse(MetaUtils.isPrimitive(Double.class));
        assertFalse(MetaUtils.isPrimitive(String.class));
        assertFalse(MetaUtils.isPrimitive(Object.class));
        assertFalse(MetaUtils.isPrimitive(int[].class));
        // Note: void[] is not a legal Java type, so the corresponding assertion has been removed.

        // Null argument – should throw NPE (consistent with Guava's Primitives.isPrimitive)
        try {
            MetaUtils.isPrimitive(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
