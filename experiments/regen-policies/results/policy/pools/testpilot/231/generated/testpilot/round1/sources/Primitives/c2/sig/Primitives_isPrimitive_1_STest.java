package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isPrimitive_1_STest {

    @Test
    public void testIsPrimitive() {
        // Primitive types should be reported as primitive
        assertTrue("int should be primitive", Primitives.isPrimitive(int.class));
        assertTrue("boolean should be primitive", Primitives.isPrimitive(boolean.class));
        assertTrue("double should be primitive", Primitives.isPrimitive(double.class));
        assertTrue("char should be primitive", Primitives.isPrimitive(char.class));
        assertTrue("long should be primitive", Primitives.isPrimitive(long.class));
        assertTrue("float should be primitive", Primitives.isPrimitive(float.class));
        assertTrue("short should be primitive", Primitives.isPrimitive(short.class));
        assertTrue("byte should be primitive", Primitives.isPrimitive(byte.class));
        assertTrue("void should be primitive", Primitives.isPrimitive(void.class));

        // Non‑primitive types should not be reported as primitive
        assertFalse("Object should not be primitive", Primitives.isPrimitive(Object.class));
        assertFalse("String should not be primitive", Primitives.isPrimitive(String.class));
        assertFalse("Array type should not be primitive", Primitives.isPrimitive(int[].class));
    }
}
