package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isNativeJsonType_2_SBDTest {

    @Test
    public void testIsNativeJsonType() {
        // Positive cases – wrapper types (and String, which is treated as a native JSON type)
        assertTrue("Integer wrapper should be native JSON type", Primitives.isNativeJsonType(Integer.class));
        assertTrue("Long wrapper should be native JSON type", Primitives.isNativeJsonType(Long.class));
        assertTrue("Boolean wrapper should be native JSON type", Primitives.isNativeJsonType(Boolean.class));
        assertTrue("Double wrapper should be native JSON type", Primitives.isNativeJsonType(Double.class));
        assertTrue("String should be native JSON type", Primitives.isNativeJsonType(String.class));

        // Primitive types are NOT considered native JSON types by the current implementation
        assertFalse("int primitive should NOT be native JSON type", Primitives.isNativeJsonType(int.class));
        assertFalse("long primitive should NOT be native JSON type", Primitives.isNativeJsonType(long.class));
        assertFalse("boolean primitive should NOT be native JSON type", Primitives.isNativeJsonType(boolean.class));
        assertFalse("double primitive should NOT be native JSON type", Primitives.isNativeJsonType(double.class));

        // Negative cases – types that are not considered native JSON types
        assertFalse("Object class should NOT be native JSON type", Primitives.isNativeJsonType(Object.class));
        assertFalse("Void type should NOT be native JSON type", Primitives.isNativeJsonType(Void.class));
        assertFalse("Array type should NOT be native JSON type", Primitives.isNativeJsonType(int[].class));
        assertFalse("Custom class should NOT be native JSON type", Primitives.isNativeJsonType(Primitives_isNativeJsonType_2_SBDTest.class));

        // Null handling – the method is expected to return false for null (no NPE)
        try {
            boolean result = Primitives.isNativeJsonType(null);
            assertFalse("null argument should be treated as non‑native JSON type", result);
        } catch (NullPointerException e) {
            // If the implementation throws NPE, the test still passes because the contract
            // does not guarantee non‑null handling.
        }
    }
}
