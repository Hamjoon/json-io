package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isNativeJsonType_2_SBTest {

    @Test
    public void testIsNativeJsonType() {
        // Positive cases – types that are defined as native JSON types in Primitives
        assertTrue("String should be a native JSON type", Primitives.isNativeJsonType(String.class));
        assertTrue("Integer should be a native JSON type", Primitives.isNativeJsonType(Integer.class));
        assertTrue("Long should be a native JSON type", Primitives.isNativeJsonType(Long.class));
        assertTrue("Double should be a native JSON type", Primitives.isNativeJsonType(Double.class));
        assertTrue("Boolean should be a native JSON type", Primitives.isNativeJsonType(Boolean.class));
        assertTrue("Character should be a native JSON type", Primitives.isNativeJsonType(Character.class));

        // Negative cases – types that are NOT native JSON types
        assertFalse("Object should NOT be a native JSON type", Primitives.isNativeJsonType(Object.class));
        assertFalse("java.util.Date should NOT be a native JSON type (if not listed)", Primitives.isNativeJsonType(java.util.Date.class));
        assertFalse("java.util.List should NOT be a native JSON type", Primitives.isNativeJsonType(java.util.List.class));
        assertFalse("Custom class should NOT be a native JSON type", Primitives.isNativeJsonType(Primitives_isNativeJsonType_2_SBTest.class));
    }
}
