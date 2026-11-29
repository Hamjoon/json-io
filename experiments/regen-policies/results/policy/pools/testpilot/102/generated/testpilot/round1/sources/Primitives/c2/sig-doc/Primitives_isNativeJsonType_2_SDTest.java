package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isNativeJsonType_2_SDTest {

    @Test
    public void testIsNativeJsonType() {
        // Primitive types – should be true
        assertTrue("int primitive should be native JSON type", Primitives.isNativeJsonType(int.class));
        assertTrue("long primitive should be native JSON type", Primitives.isNativeJsonType(long.class));
        assertTrue("boolean primitive should be native JSON type", Primitives.isNativeJsonType(boolean.class));
        assertTrue("double primitive should be native JSON type", Primitives.isNativeJsonType(double.class));
        assertTrue("float primitive should be native JSON type", Primitives.isNativeJsonType(float.class));
        assertTrue("byte primitive should be native JSON type", Primitives.isNativeJsonType(byte.class));
        assertTrue("short primitive should be native JSON type", Primitives.isNativeJsonType(short.class));
        assertTrue("char primitive should be native JSON type", Primitives.isNativeJsonType(char.class));

        // Wrapper classes – should also be true
        assertTrue("Integer wrapper should be native JSON type", Primitives.isNativeJsonType(Integer.class));
        assertTrue("Long wrapper should be native JSON type", Primitives.isNativeJsonType(Long.class));
        assertTrue("Boolean wrapper should be native JSON type", Primitives.isNativeJsonType(Boolean.class));
        assertTrue("Double wrapper should be native JSON type", Primitives.isNativeJsonType(Double.class));
        assertTrue("Float wrapper should be native JSON type", Primitives.isNativeJsonType(Float.class));
        assertTrue("Byte wrapper should be native JSON type", Primitives.isNativeJsonType(Byte.class));
        assertTrue("Short wrapper should be native JSON type", Primitives.isNativeJsonType(Short.class));
        assertTrue("Character wrapper should be native JSON type", Primitives.isNativeJsonType(Character.class));

        // Non‑primitive / non‑wrapper types – should be false
        assertFalse("String should not be considered a native JSON primitive", Primitives.isNativeJsonType(String.class));
        assertFalse("Object should not be considered a native JSON primitive", Primitives.isNativeJsonType(Object.class));
        assertFalse("java.util.Date should not be considered a native JSON primitive", Primitives.isNativeJsonType(java.util.Date.class));
        assertFalse("java.util.List should not be considered a native JSON primitive", Primitives.isNativeJsonType(java.util.List.class));
    }
}
