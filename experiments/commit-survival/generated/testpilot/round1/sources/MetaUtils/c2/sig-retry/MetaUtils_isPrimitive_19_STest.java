package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_isPrimitive_19_STest {

    @Test
    public void testIsPrimitive() {
        // Primitive types – should return true
        assertTrue("int should be primitive", MetaUtils.isPrimitive(int.class));
        assertTrue("boolean should be primitive", MetaUtils.isPrimitive(boolean.class));
        assertTrue("char should be primitive", MetaUtils.isPrimitive(char.class));
        assertTrue("byte should be primitive", MetaUtils.isPrimitive(byte.class));
        assertTrue("short should be primitive", MetaUtils.isPrimitive(short.class));
        assertTrue("long should be primitive", MetaUtils.isPrimitive(long.class));
        assertTrue("float should be primitive", MetaUtils.isPrimitive(float.class));
        assertTrue("double should be primitive", MetaUtils.isPrimitive(double.class));
        assertTrue("void should be primitive", MetaUtils.isPrimitive(void.class));

        // Wrapper types – MetaUtils treats them as primitive, so they should return true
        assertTrue("Integer should be considered primitive", MetaUtils.isPrimitive(Integer.class));
        assertTrue("Boolean should be considered primitive", MetaUtils.isPrimitive(Boolean.class));
        assertTrue("Character should be considered primitive", MetaUtils.isPrimitive(Character.class));

        // Non‑primitive reference types – should return false
        assertFalse("String should not be primitive", MetaUtils.isPrimitive(String.class));
        assertFalse("Object should not be primitive", MetaUtils.isPrimitive(Object.class));
        assertFalse("Array type should not be primitive", MetaUtils.isPrimitive(int[].class));
        assertFalse("Custom class should not be primitive", MetaUtils.isPrimitive(MetaUtils_isPrimitive_19_STest.class));
    }
}
