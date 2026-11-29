package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MetaUtils_isPrimitive_19_SBTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types – should return true
        assertTrue("int should be primitive", MetaUtils.isPrimitive(int.class));
        assertTrue("boolean should be primitive", MetaUtils.isPrimitive(boolean.class));
        assertTrue("double should be primitive", MetaUtils.isPrimitive(double.class));
        assertTrue("char should be primitive", MetaUtils.isPrimitive(char.class));
        assertTrue("void should be primitive", MetaUtils.isPrimitive(void.class));

        // Wrapper types – should return false
        assertFalse("Integer wrapper should NOT be primitive", MetaUtils.isPrimitive(Integer.class));
        assertFalse("Boolean wrapper should NOT be primitive", MetaUtils.isPrimitive(Boolean.class));

        // Non‑primitive reference types – should return false
        assertFalse("String should NOT be primitive", MetaUtils.isPrimitive(String.class));
        assertFalse("Object should NOT be primitive", MetaUtils.isPrimitive(Object.class));
        assertFalse("Array type should NOT be primitive", MetaUtils.isPrimitive(int[].class));

        // Null argument – expect NullPointerException
        try {
            MetaUtils.isPrimitive(null);
            fail("Calling isPrimitive(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
