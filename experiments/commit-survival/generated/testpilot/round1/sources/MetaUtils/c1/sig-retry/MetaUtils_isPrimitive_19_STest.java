package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_isPrimitive_19_STest {

    @Test
    public void testIsPrimitive() {
        // Positive cases – primitive types and their common wrapper / well‑known “primitive‑like” types
        assertTrue("int should be primitive", MetaUtils.isPrimitive(int.class));
        assertTrue("Integer should be considered primitive", MetaUtils.isPrimitive(Integer.class));
        assertTrue("boolean should be primitive", MetaUtils.isPrimitive(boolean.class));
        assertTrue("Boolean should be considered primitive", MetaUtils.isPrimitive(Boolean.class));
        assertTrue("char should be primitive", MetaUtils.isPrimitive(char.class));
        assertTrue("Character should be considered primitive", MetaUtils.isPrimitive(Character.class));
        assertTrue("double should be primitive", MetaUtils.isPrimitive(double.class));
        assertTrue("Double should be considered primitive", MetaUtils.isPrimitive(Double.class));
        assertTrue("void should be primitive", MetaUtils.isPrimitive(void.class));

        // String is not treated as a primitive by MetaUtils, so we expect false
        assertFalse("String should NOT be considered primitive", MetaUtils.isPrimitive(String.class));

        // Negative cases – non‑primitive types
        assertFalse("Object should not be primitive", MetaUtils.isPrimitive(Object.class));
        assertFalse("int[] should not be primitive", MetaUtils.isPrimitive(int[].class));
        assertFalse("Void[] should not be primitive", MetaUtils.isPrimitive(Void[].class));

        // Null handling – should safely return false rather than throwing NPE
        assertFalse("null should not be primitive", MetaUtils.isPrimitive(null));
    }
}
