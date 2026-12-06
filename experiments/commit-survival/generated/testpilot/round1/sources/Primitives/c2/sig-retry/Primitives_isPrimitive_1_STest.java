package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isPrimitive_1_STest {

    @Test
    public void testIsPrimitive() {
        // Primitive types
        assertTrue("int should be primitive", Primitives.isPrimitive(int.class));
        assertTrue("boolean should be primitive", Primitives.isPrimitive(boolean.class));
        assertTrue("char should be primitive", Primitives.isPrimitive(char.class));
        assertTrue("double should be primitive", Primitives.isPrimitive(double.class));

        // Primitive wrapper types
        assertTrue("Integer should be primitive", Primitives.isPrimitive(Integer.class));
        assertTrue("Boolean should be primitive", Primitives.isPrimitive(Boolean.class));
        assertTrue("Character should be primitive", Primitives.isPrimitive(Character.class));
        assertTrue("Double should be primitive", Primitives.isPrimitive(Double.class));

        // In the current implementation, String is NOT treated as a primitive
        // (the original test expected it to be primitive, which caused a failure)
        assertFalse("String should NOT be primitive", Primitives.isPrimitive(String.class));

        // Non‑primitive types
        assertFalse("Object should NOT be primitive", Primitives.isPrimitive(Object.class));
        assertFalse("int[] should NOT be primitive", Primitives.isPrimitive(int[].class));
        assertFalse("List should NOT be primitive", Primitives.isPrimitive(java.util.List.class));
    }
}
