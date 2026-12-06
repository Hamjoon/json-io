package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isNativeJsonType_2_SBDTest {

    @Test
    public void testIsNativeJsonType() {
        // Primitive types – should be false (json‑io treats only wrapper types as native JSON types)
        assertFalse(Primitives.isNativeJsonType(int.class));
        assertFalse(Primitives.isNativeJsonType(long.class));
        assertFalse(Primitives.isNativeJsonType(boolean.class));
        assertFalse(Primitives.isNativeJsonType(double.class));
        assertFalse(Primitives.isNativeJsonType(char.class));

        // Wrapper types – should be true
        assertTrue(Primitives.isNativeJsonType(Integer.class));
        assertTrue(Primitives.isNativeJsonType(Long.class));
        assertTrue(Primitives.isNativeJsonType(Boolean.class));
        assertTrue(Primitives.isNativeJsonType(Double.class));
        assertTrue(Primitives.isNativeJsonType(Character.class));

        // Common JSON‑compatible types – should be true
        assertTrue(Primitives.isNativeJsonType(String.class));
        assertTrue(Primitives.isNativeJsonType(java.math.BigDecimal.class));
        assertTrue(Primitives.isNativeJsonType(java.math.BigInteger.class));

        // Types that are NOT considered native JSON types – should be false
        assertFalse(Primitives.isNativeJsonType(Object.class));
        assertFalse(Primitives.isNativeJsonType(void.class));
        assertFalse(Primitives.isNativeJsonType(java.util.Date.class));

        // A user‑defined class – should be false
        class Dummy {}
        assertFalse(Primitives.isNativeJsonType(Dummy.class));
    }
}
