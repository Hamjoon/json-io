package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_isConvertable_14_STest {

    // A simple user‑defined class used to verify non‑convertable types.
    private static class Dummy {}

    @Test
    public void testIsConvertable() {
        // Resolver is abstract – use its static methods directly.
        // Primitive types and their wrappers should be convertable
        assertTrue("int should be convertable", Resolver.isConvertable(int.class));
        assertTrue("Integer should be convertable", Resolver.isConvertable(Integer.class));
        assertTrue("boolean should be convertable", Resolver.isConvertable(boolean.class));
        assertTrue("Boolean should be convertable", Resolver.isConvertable(Boolean.class));
        assertTrue("double should be convertable", Resolver.isConvertable(double.class));
        assertTrue("Double should be convertable", Resolver.isConvertable(Double.class));
        assertTrue("char should be convertable", Resolver.isConvertable(char.class));
        assertTrue("Character should be convertable", Resolver.isConvertable(Character.class));

        // Common simple types that JSON‑IO treats as directly convertible
        assertTrue("String should be convertable", Resolver.isConvertable(String.class));
        assertTrue("java.math.BigDecimal should be convertable", Resolver.isConvertable(java.math.BigDecimal.class));
        assertTrue("java.util.Date should be convertable", Resolver.isConvertable(java.util.Date.class));
        assertTrue("Enum should be convertable", Resolver.isConvertable(TestEnum.class));

        // Types that are NOT considered convertable
        assertFalse("Resolver_isConvertable_14_STest should NOT be convertable",
                Resolver.isConvertable(Resolver_isConvertable_14_STest.class));
        assertFalse("Dummy should NOT be convertable", Resolver.isConvertable(Dummy.class));
        assertFalse("JsonObject should NOT be convertable", Resolver.isConvertable(JsonObject.class));
        assertFalse("Array type should NOT be convertable", Resolver.isConvertable(int[].class));
    }

    // Simple enum for the enum test case
    private enum TestEnum { ONE, TWO }
}
