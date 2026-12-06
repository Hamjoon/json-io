package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_isPrimitive_19_SDTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types – should be reported as primitive
        Class<?>[] primitives = {
                int.class, long.class, short.class, byte.class,
                double.class, float.class, boolean.class, char.class, void.class
        };
        for (Class<?> c : primitives) {
            assertTrue("Expected primitive type to be recognised: " + c, MetaUtils.isPrimitive(c));
        }

        // Primitive wrapper types – Json‑io treats these as primitive as well
        Class<?>[] wrappers = {
                Integer.class, Long.class, Short.class, Byte.class,
                Double.class, Float.class, Boolean.class, Character.class, Void.class
        };
        for (Class<?> c : wrappers) {
            assertTrue("Expected wrapper type to be recognised as primitive: " + c, MetaUtils.isPrimitive(c));
        }

        // Non‑primitive types – should be reported as non‑primitive
        assertFalse("java.util.Date should not be primitive", MetaUtils.isPrimitive(java.util.Date.class));
        assertFalse("java.lang.Object should not be primitive", MetaUtils.isPrimitive(Object.class));
        assertFalse("Custom class should not be primitive", MetaUtils.isPrimitive(MetaUtils_isPrimitive_19_SDTest.class));
    }
}
