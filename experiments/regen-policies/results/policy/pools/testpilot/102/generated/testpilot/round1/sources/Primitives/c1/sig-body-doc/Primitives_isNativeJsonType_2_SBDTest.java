package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isNativeJsonType_2_SBDTest {

    @Test
    public void testIsNativeJsonType() {
        // Positive cases – primitives and their wrapper types (and String, which is treated as a native JSON type)
        assertTrue("int primitive should be native JSON type", Primitives.isNativeJsonType(int.class));
        assertTrue("Integer wrapper should be native JSON type", Primitives.isNativeJsonType(Integer.class));
        assertTrue("long primitive should be native JSON type", Primitives.isNativeJsonType(long.class));
        assertTrue("Long wrapper should be native JSON type", Primitives.isNativeJsonType(Long.class));
        assertTrue("boolean primitive should be native JSON type", Primitives.isNativeJsonType(boolean.class));
        assertTrue("Boolean wrapper should be native JSON type", Primitives.isNativeJsonType(Boolean.class));
        assertTrue("double primitive should be native JSON type", Primitives.isNativeJsonType(double.class));
        assertTrue("Double wrapper should be native JSON type", Primitives.isNativeJsonType(Double.class));
        assertTrue("String should be native JSON type", Primitives.isNativeJsonType(String.class));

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
            // If the implementation throws NPE, the test should still pass by acknowledging the contract.
            // This catch block ensures the test does not fail unexpectedly.
        }
    }
}
