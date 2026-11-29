package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isPrimitive_1_SBTest {

    @Test
    public void testIsPrimitive() {
        // primitive types
        assertTrue("int should be primitive", Primitives.isPrimitive(int.class));
        assertTrue("boolean should be primitive", Primitives.isPrimitive(boolean.class));
        assertTrue("void should be primitive", Primitives.isPrimitive(void.class));

        // primitive wrapper types
        assertTrue("Integer should be considered primitive", Primitives.isPrimitive(Integer.class));
        assertTrue("Boolean should be considered primitive", Primitives.isPrimitive(Boolean.class));

        // Void is NOT considered a primitive by Primitives.isPrimitive()
        assertFalse("Void should NOT be considered primitive", Primitives.isPrimitive(Void.class));

        // non‑primitive, non‑wrapper types
        assertFalse("String should NOT be primitive", Primitives.isPrimitive(String.class));
        assertFalse("Object should NOT be primitive", Primitives.isPrimitive(Object.class));
        assertFalse("int[] should NOT be primitive", Primitives.isPrimitive(int[].class));
    }
}
