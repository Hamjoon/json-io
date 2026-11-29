package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_isPrimitive_19_SBTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types should return false (MetaUtils treats only wrapper types as "primitive")
        assertFalse(MetaUtils.isPrimitive(boolean.class));
        assertFalse(MetaUtils.isPrimitive(byte.class));
        assertFalse(MetaUtils.isPrimitive(char.class));
        assertFalse(MetaUtils.isPrimitive(short.class));
        assertFalse(MetaUtils.isPrimitive(int.class));
        assertFalse(MetaUtils.isPrimitive(long.class));
        assertFalse(MetaUtils.isPrimitive(float.class));
        assertFalse(MetaUtils.isPrimitive(double.class));
        assertFalse(MetaUtils.isPrimitive(void.class));

        // Wrapper types and other classes that MetaUtils considers "primitive" should return true
        assertTrue(MetaUtils.isPrimitive(Boolean.class));
        assertTrue(MetaUtils.isPrimitive(Byte.class));
        assertTrue(MetaUtils.isPrimitive(Character.class));
        assertTrue(MetaUtils.isPrimitive(Short.class));
        assertTrue(MetaUtils.isPrimitive(Integer.class));
        assertTrue(MetaUtils.isPrimitive(Long.class));
        assertTrue(MetaUtils.isPrimitive(Float.class));
        assertTrue(MetaUtils.isPrimitive(Double.class));
        assertTrue(MetaUtils.isPrimitive(Void.class));

        // Non‑primitive types should return false
        assertFalse(MetaUtils.isPrimitive(String.class));
        assertFalse(MetaUtils.isPrimitive(Object.class));
    }
}
