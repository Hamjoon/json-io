package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import java.util.Optional;
import static org.junit.Assert.*;

public class MetaUtils_getClassIfEnum_2_SBTest {

    // Simple enum – the method should return the enum itself.
    private enum SimpleEnum { A, B }

    // Enum with a constant‑specific class body – the constant’s class is not an enum,
    // but it extends the enum, so the method should return the enclosing enum type.
    private enum ComplexEnum {
        ONE {
            @Override public String toString() { return "One"; }
        },
        TWO;
    }

    // Regular (non‑enum) class for negative testing.
    private static class RegularClass { }

    @Test
    public void testGetClassIfEnum() {
        // 1. Direct enum class – should be present and equal to the class itself.
        Optional<Class<?>> optSimple = MetaUtils.getClassIfEnum(SimpleEnum.class);
        assertTrue("SimpleEnum should be recognised as an enum", optSimple.isPresent());
        assertEquals(SimpleEnum.class, optSimple.get());

        // 2. Constant‑specific class body – not an enum, but its enclosing class is an enum.
        Class<?> constantClass = ComplexEnum.ONE.getClass(); // synthetic subclass
        Optional<Class<?>> optComplex = MetaUtils.getClassIfEnum(constantClass);
        assertTrue("Constant‑specific class should resolve to its enclosing enum", optComplex.isPresent());
        assertEquals(ComplexEnum.class, optComplex.get());

        // 3. Plain non‑enum class – should return empty.
        Optional<Class<?>> optRegular = MetaUtils.getClassIfEnum(RegularClass.class);
        assertFalse("RegularClass is not an enum and should yield empty", optRegular.isPresent());

        // 4. The abstract java.lang.Enum class – not an enum, no enclosing enum, should be empty.
        Optional<Class<?>> optEnumBase = MetaUtils.getClassIfEnum(Enum.class);
        assertFalse("Enum.class is not an enum instance and should yield empty", optEnumBase.isPresent());
    }
}
