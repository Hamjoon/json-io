package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isNativeJsonType_2_SDTest {

    @Test
    public void testIsNativeJsonType() {
        // Primitive types – should be false (they are not considered native JSON types by the library)
        assertFalse("int primitive should NOT be native JSON type", Primitives.isNativeJsonType(int.class));
        assertFalse("long primitive should NOT be native JSON type", Primitives.isNativeJsonType(long.class));
        assertFalse("boolean primitive should NOT be native JSON type", Primitives.isNativeJsonType(boolean.class));
        assertFalse("double primitive should NOT be native JSON type", Primitives.isNativeJsonType(double.class));
        assertFalse("float primitive should NOT be native JSON type", Primitives.isNativeJsonType(float.class));
        assertFalse("byte primitive should NOT be native JSON type", Primitives.isNativeJsonType(byte.class));
        assertFalse("short primitive should NOT be native JSON type", Primitives.isNativeJsonType(short.class));
        assertFalse("char primitive should NOT be native JSON type", Primitives.isNativeJsonType(char.class));

        // Wrapper classes – should be true
        assertTrue("Integer wrapper should be native JSON type", Primitives.isNativeJsonType(Integer.class));
        assertTrue("Long wrapper should be native JSON type", Primitives.isNativeJsonType(Long.class));
        assertTrue("Boolean wrapper should be native JSON type", Primitives.isNativeJsonType(Boolean.class));
        assertTrue("Double wrapper should be native JSON type", Primitives.isNativeJsonType(Double.class));
        assertTrue("Float wrapper should be native JSON type", Primitives.isNativeJsonType(Float.class));
        assertTrue("Byte wrapper should be native JSON type", Primitives.isNativeJsonType(Byte.class));
        assertTrue("Short wrapper should be native JSON type", Primitives.isNativeJsonType(Short.class));
        assertTrue("Character wrapper should be native JSON type", Primitives.isNativeJsonType(Character.class));

        // String is a native JSON type (JSON strings)
        assertTrue("String should be considered a native JSON primitive", Primitives.isNativeJsonType(String.class));

        // Non‑primitive / non‑wrapper types – should be false
        assertFalse("Object should not be considered a native JSON primitive", Primitives.isNativeJsonType(Object.class));
        assertFalse("java.util.Date should not be considered a native JSON primitive", Primitives.isNativeJsonType(java.util.Date.class));
        assertFalse("java.util.List should not be considered a native JSON primitive", Primitives.isNativeJsonType(java.util.List.class));
    }
}
