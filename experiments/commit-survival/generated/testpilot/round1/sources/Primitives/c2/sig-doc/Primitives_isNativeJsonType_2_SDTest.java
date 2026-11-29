package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isNativeJsonType_2_SDTest {

    @Test
    public void testIsNativeJsonType() {
        // Primitive types – should be recognised as native JSON types
        assertTrue("int primitive should be native", Primitives.isNativeJsonType(int.class));
        assertTrue("boolean primitive should be native", Primitives.isNativeJsonType(boolean.class));
        assertTrue("double primitive should be native", Primitives.isNativeJsonType(double.class));

        // Wrapper classes – also considered native JSON types
        assertTrue("Integer wrapper should be native", Primitives.isNativeJsonType(Integer.class));
        assertTrue("Boolean wrapper should be native", Primitives.isNativeJsonType(Boolean.class));
        assertTrue("Double wrapper should be native", Primitives.isNativeJsonType(Double.class));
        assertTrue("Character wrapper should be native", Primitives.isNativeJsonType(Character.class));

        // Common JSON‑compatible reference types
        assertTrue("String should be native", Primitives.isNativeJsonType(String.class));
        assertTrue("CharSequence should be native", Primitives.isNativeJsonType(CharSequence.class));
        assertTrue("BigDecimal (a Number) should be native", Primitives.isNativeJsonType(java.math.BigDecimal.class));

        // Types that are NOT native JSON types
        assertFalse("Object should NOT be native", Primitives.isNativeJsonType(Object.class));
        assertFalse("List should NOT be native", Primitives.isNativeJsonType(java.util.List.class));
        assertFalse("Map should NOT be native", Primitives.isNativeJsonType(java.util.Map.class));
        assertFalse("Custom test class should NOT be native", Primitives.isNativeJsonType(Primitives_isNativeJsonType_2_SDTest.class));
    }
}
