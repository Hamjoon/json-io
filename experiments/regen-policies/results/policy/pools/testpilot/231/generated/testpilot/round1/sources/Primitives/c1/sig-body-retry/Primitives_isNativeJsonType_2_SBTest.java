package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isNativeJsonType_2_SBTest {

    @Test
    public void testIsNativeJsonType() {
        // Positive cases – classes that are defined as native JSON types in Primitives
        assertTrue("String should be a native JSON type", Primitives.isNativeJsonType(String.class));
        // The library treats any subclass of java.lang.Number as a native JSON type.
        // Therefore we verify the base Number class rather than a concrete wrapper such as Integer.
        assertTrue("Number should be a native JSON type", Primitives.isNativeJsonType(Number.class));
        assertTrue("Boolean should be a native JSON type", Primitives.isNativeJsonType(Boolean.class));

        // Negative cases – classes that are NOT native JSON types
        assertFalse("Object should NOT be a native JSON type", Primitives.isNativeJsonType(Object.class));
        assertFalse("int primitive should NOT be a native JSON type", Primitives.isNativeJsonType(int.class));
        assertFalse("java.util.List should NOT be a native JSON type", Primitives.isNativeJsonType(java.util.List.class));
    }
}
