package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_isPrimitive_19_SBDTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types – should be true
        assertTrue(MetaUtils.isPrimitive(boolean.class));
        assertTrue(MetaUtils.isPrimitive(byte.class));
        assertTrue(MetaUtils.isPrimitive(char.class));
        assertTrue(MetaUtils.isPrimitive(short.class));
        assertTrue(MetaUtils.isPrimitive(int.class));
        assertTrue(MetaUtils.isPrimitive(long.class));
        assertTrue(MetaUtils.isPrimitive(float.class));
        assertTrue(MetaUtils.isPrimitive(double.class));
        // void is considered a primitive by Guava's Primitives utility
        assertTrue(MetaUtils.isPrimitive(void.class));

        // Wrapper types – should be false
        assertFalse(MetaUtils.isPrimitive(Boolean.class));
        assertFalse(MetaUtils.isPrimitive(Byte.class));
        assertFalse(MetaUtils.isPrimitive(Character.class));
        assertFalse(MetaUtils.isPrimitive(Short.class));
        assertFalse(MetaUtils.isPrimitive(Integer.class));
        assertFalse(MetaUtils.isPrimitive(Long.class));
        assertFalse(MetaUtils.isPrimitive(Float.class));
        assertFalse(MetaUtils.isPrimitive(Double.class));
        assertFalse(MetaUtils.isPrimitive(Void.class));

        // Non‑primitive reference types – should be false
        assertFalse(MetaUtils.isPrimitive(String.class));
        assertFalse(MetaUtils.isPrimitive(Object.class));
        assertFalse(MetaUtils.isPrimitive(int[].class));
        // void[] is not a legal type literal; use Void[] instead to test an array of a non‑primitive reference type
        assertFalse(MetaUtils.isPrimitive(Void[].class));
    }
}
