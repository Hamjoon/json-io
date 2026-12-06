package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isPrimitive_1_SDTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types
        assertTrue("int should be primitive", Primitives.isPrimitive(int.class));
        assertTrue("long should be primitive", Primitives.isPrimitive(long.class));
        assertTrue("boolean should be primitive", Primitives.isPrimitive(boolean.class));
        assertTrue("double should be primitive", Primitives.isPrimitive(double.class));
        assertTrue("char should be primitive", Primitives.isPrimitive(char.class));
        assertTrue("byte should be primitive", Primitives.isPrimitive(byte.class));
        assertTrue("short should be primitive", Primitives.isPrimitive(short.class));
        assertTrue("float should be primitive", Primitives.isPrimitive(float.class));

        // Wrapper types – considered primitive by the method
        assertTrue("Integer should be primitive", Primitives.isPrimitive(Integer.class));
        assertTrue("Long should be primitive", Primitives.isPrimitive(Long.class));
        assertTrue("Boolean should be primitive", Primitives.isPrimitive(Boolean.class));
        assertTrue("Double should be primitive", Primitives.isPrimitive(Double.class));
        assertTrue("Character should be primitive", Primitives.isPrimitive(Character.class));
        assertTrue("Byte should be primitive", Primitives.isPrimitive(Byte.class));
        assertTrue("Short should be primitive", Primitives.isPrimitive(Short.class));
        assertTrue("Float should be primitive", Primitives.isPrimitive(Float.class));
        // Void is not considered a primitive type by Primitives.isPrimitive
        assertFalse("Void should NOT be primitive", Primitives.isPrimitive(Void.class));

        // Non‑primitive types
        assertFalse("String should NOT be primitive", Primitives.isPrimitive(String.class));
        assertFalse("Object should NOT be primitive", Primitives.isPrimitive(Object.class));
        assertFalse("Array type should NOT be primitive", Primitives.isPrimitive(int[].class));
        assertFalse("Enum type should NOT be primitive", Primitives.isPrimitive(Thread.State.class));
    }
}
