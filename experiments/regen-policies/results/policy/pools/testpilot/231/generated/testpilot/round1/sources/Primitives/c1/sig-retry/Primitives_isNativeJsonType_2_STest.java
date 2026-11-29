package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isNativeJsonType_2_STest {

    // a simple user‑defined type that is definitely not a native JSON type
    private static class Dummy {}

    @Test
    public void testIsNativeJsonType() {
        // primitive types – according to the current implementation they are NOT
        // considered native JSON types, so we expect false
        assertFalse(Primitives.isNativeJsonType(int.class));
        assertFalse(Primitives.isNativeJsonType(boolean.class));
        assertFalse(Primitives.isNativeJsonType(double.class));
        assertFalse(Primitives.isNativeJsonType(char.class));

        // wrapper types – should be recognised as native JSON types
        assertTrue(Primitives.isNativeJsonType(Integer.class));
        assertTrue(Primitives.isNativeJsonType(Boolean.class));
        assertTrue(Primitives.isNativeJsonType(Double.class));
        assertTrue(Primitives.isNativeJsonType(Character.class));

        // common JSON‑compatible reference type
        assertTrue(Primitives.isNativeJsonType(String.class));

        // types that are *not* considered native JSON types
        assertFalse(Primitives.isNativeJsonType(Object.class));
        assertFalse(Primitives.isNativeJsonType(java.util.ArrayList.class));
        assertFalse(Primitives.isNativeJsonType(java.util.HashMap.class));
        assertFalse(Primitives.isNativeJsonType(Dummy.class));
    }
}
