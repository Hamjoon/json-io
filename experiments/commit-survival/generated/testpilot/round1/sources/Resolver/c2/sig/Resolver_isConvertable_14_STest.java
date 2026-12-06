package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_isConvertable_14_STest {

    // A simple user‑defined class used to verify non‑convertable types.
    private static class Dummy {}

    @Test
    public void testIsConvertable() {
        Resolver resolver = new Resolver();

        // Primitive types and their wrappers should be convertable
        assertTrue("int should be convertable", resolver.isConvertable(int.class));
        assertTrue("Integer should be convertable", resolver.isConvertable(Integer.class));
        assertTrue("boolean should be convertable", resolver.isConvertable(boolean.class));
        assertTrue("Boolean should be convertable", resolver.isConvertable(Boolean.class));
        assertTrue("double should be convertable", resolver.isConvertable(double.class));
        assertTrue("Double should be convertable", resolver.isConvertable(Double.class));
        assertTrue("char should be convertable", resolver.isConvertable(char.class));
        assertTrue("Character should be convertable", resolver.isConvertable(Character.class));

        // Common simple types that JSON‑IO treats as directly convertible
        assertTrue("String should be convertable", resolver.isConvertable(String.class));
        assertTrue("java.math.BigDecimal should be convertable", resolver.isConvertable(java.math.BigDecimal.class));
        assertTrue("java.util.Date should be convertable", resolver.isConvertable(java.util.Date.class));
        assertTrue("Enum should be convertable", resolver.isConvertable(TestEnum.class));

        // Types that are NOT considered convertable
        assertFalse("Resolver_isConvertable_14_STest should NOT be convertable", resolver.isConvertable(Resolver_isConvertable_14_STest.class));
        assertFalse("Dummy should NOT be convertable", resolver.isConvertable(Dummy.class));
        assertFalse("JsonObject should NOT be convertable", resolver.isConvertable(JsonObject.class));
        assertFalse("Array type should NOT be convertable", resolver.isConvertable(int[].class));
    }

    // Simple enum for the enum test case
    private enum TestEnum { ONE, TWO }
}
