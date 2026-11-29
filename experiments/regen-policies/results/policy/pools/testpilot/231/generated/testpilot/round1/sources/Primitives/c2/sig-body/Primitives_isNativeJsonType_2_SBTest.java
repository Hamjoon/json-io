package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isNativeJsonType_2_SBTest {

    @Test
    public void testIsNativeJsonType() {
        // Positive cases – classes that are expected to be recognised as native JSON types
        assertTrue("String should be a native JSON type", Primitives.isNativeJsonType(String.class));
        assertTrue("Integer should be a native JSON type", Primitives.isNativeJsonType(Integer.class));
        assertTrue("Long should be a native JSON type", Primitives.isNativeJsonType(Long.class));
        assertTrue("Double should be a native JSON type", Primitives.isNativeJsonType(Double.class));
        assertTrue("Float should be a native JSON type", Primitives.isNativeJsonType(Float.class));
        assertTrue("Boolean should be a native JSON type", Primitives.isNativeJsonType(Boolean.class));

        // Negative cases – classes that are NOT native JSON types
        assertFalse("int primitive should NOT be a native JSON type", Primitives.isNativeJsonType(int.class));
        assertFalse("char primitive should NOT be a native JSON type", Primitives.isNativeJsonType(char.class));
        assertFalse("Character wrapper should NOT be a native JSON type", Primitives.isNativeJsonType(Character.class));
        assertFalse("Object should NOT be a native JSON type", Primitives.isNativeJsonType(Object.class));
        assertFalse("java.util.Date should NOT be a native JSON type", Primitives.isNativeJsonType(java.util.Date.class));
    }
}
