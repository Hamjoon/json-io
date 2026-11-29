package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Primitives#isPrimitive(Class)}.
 */
public class Primitives_isPrimitive_1_SBDTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types – should be true
        assertTrue("int should be primitive", Primitives.isPrimitive(int.class));
        assertTrue("boolean should be primitive", Primitives.isPrimitive(boolean.class));
        assertTrue("char should be primitive", Primitives.isPrimitive(char.class));
        assertTrue("byte should be primitive", Primitives.isPrimitive(byte.class));
        assertTrue("short should be primitive", Primitives.isPrimitive(short.class));
        assertTrue("long should be primitive", Primitives.isPrimitive(long.class));
        assertTrue("float should be primitive", Primitives.isPrimitive(float.class));
        assertTrue("double should be primitive", Primitives.isPrimitive(double.class));

        // Wrapper types – should also be true
        assertTrue("Integer should be considered primitive", Primitives.isPrimitive(Integer.class));
        assertTrue("Boolean should be considered primitive", Primitives.isPrimitive(Boolean.class));
        assertTrue("Character should be considered primitive", Primitives.isPrimitive(Character.class));
        assertTrue("Byte should be considered primitive", Primitives.isPrimitive(Byte.class));
        assertTrue("Short should be considered primitive", Primitives.isPrimitive(Short.class));
        assertTrue("Long should be considered primitive", Primitives.isPrimitive(Long.class));
        assertTrue("Float should be considered primitive", Primitives.isPrimitive(Float.class));
        assertTrue("Double should be considered primitive", Primitives.isPrimitive(Double.class));

        // Non‑primitive types – should be false
        assertFalse("String should not be primitive", Primitives.isPrimitive(String.class));
        assertFalse("Object should not be primitive", Primitives.isPrimitive(Object.class));
        assertFalse("int[] should not be primitive", Primitives.isPrimitive(int[].class));
        assertFalse("Void should not be primitive", Primitives.isPrimitive(Void.class));

        // Verify that a null argument throws NullPointerException
        try {
            Primitives.isPrimitive(null);
            fail("Calling isPrimitive(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
