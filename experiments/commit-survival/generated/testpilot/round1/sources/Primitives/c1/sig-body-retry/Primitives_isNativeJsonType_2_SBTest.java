package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isNativeJsonType_2_SBTest {

    @Test
    public void testIsNativeJsonType() {
        // Positive cases – types that are defined as native JSON types in Primitives
        assertTrue("String should be a native JSON type", Primitives.isNativeJsonType(String.class));
        assertTrue("int primitive should be a native JSON type", Primitives.isNativeJsonType(int.class));
        assertTrue("long primitive should be a native JSON type", Primitives.isNativeJsonType(long.class));
        assertTrue("double primitive should be a native JSON type", Primitives.isNativeJsonType(double.class));
        assertTrue("boolean primitive should be a native JSON type", Primitives.isNativeJsonType(boolean.class));
        assertTrue("char primitive should be a native JSON type", Primitives.isNativeJsonType(char.class));

        // Negative cases – types that are NOT native JSON types
        assertFalse("Integer wrapper should NOT be a native JSON type", Primitives.isNativeJsonType(Integer.class));
        assertFalse("Long wrapper should NOT be a native JSON type", Primitives.isNativeJsonType(Long.class));
        assertFalse("Double wrapper should NOT be a native JSON type", Primitives.isNativeJsonType(Double.class));
        assertFalse("Boolean wrapper should NOT be a native JSON type", Primitives.isNativeJsonType(Boolean.class));
        assertFalse("Character wrapper should NOT be a native JSON type", Primitives.isNativeJsonType(Character.class));
        assertFalse("Object should NOT be a native JSON type", Primitives.isNativeJsonType(Object.class));
        assertFalse("java.util.Date should NOT be a native JSON type", Primitives.isNativeJsonType(java.util.Date.class));
        assertFalse("java.util.List should NOT be a native JSON type", Primitives.isNativeJsonType(java.util.List.class));
        assertFalse("Custom class should NOT be a native JSON type", Primitives.isNativeJsonType(Primitives_isNativeJsonType_2_SBTest.class));
    }
}
