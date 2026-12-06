package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isPrimitive_1_SDTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types
        assertTrue("int should be primitive", Primitives.isPrimitive(int.class));
        assertTrue("boolean should be primitive", Primitives.isPrimitive(boolean.class));
        assertTrue("double should be primitive", Primitives.isPrimitive(double.class));
        assertTrue("char should be primitive", Primitives.isPrimitive(char.class));

        // Wrapper types (treated as primitives by the method)
        assertTrue("Integer should be primitive", Primitives.isPrimitive(Integer.class));
        assertTrue("Boolean should be primitive", Primitives.isPrimitive(Boolean.class));
        assertTrue("Double should be primitive", Primitives.isPrimitive(Double.class));
        assertTrue("Character should be primitive", Primitives.isPrimitive(Character.class));

        // Non‑primitive types
        assertFalse("String should NOT be primitive", Primitives.isPrimitive(String.class));
        assertFalse("Object should NOT be primitive", Primitives.isPrimitive(Object.class));
        assertFalse("List should NOT be primitive", Primitives.isPrimitive(java.util.List.class));
    }
}
