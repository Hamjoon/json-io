package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class MetaUtils_isPrimitive_Test {

    private static Stream<Arguments> primitiveCases() {
        return Stream.of(arguments(boolean.class, true, "boolean primitive"), arguments(Boolean.class, true, "Boolean wrapper"), arguments(byte.class, true, "byte primitive"), arguments(Byte.class, true, "Byte wrapper"), arguments(short.class, true, "short primitive"), arguments(Short.class, true, "Short wrapper"), arguments(int.class, true, "int primitive"), arguments(Integer.class, true, "Integer wrapper"), arguments(long.class, true, "long primitive"), arguments(Long.class, true, "Long wrapper"), arguments(float.class, true, "float primitive"), arguments(Float.class, true, "Float wrapper"), arguments(double.class, true, "double primitive"), arguments(Double.class, true, "Double wrapper"), arguments(char.class, true, "char primitive"), arguments(Character.class, true, "Character wrapper"), arguments(void.class, true, "void primitive"), arguments(String.class, false, "String non‑primitive"), arguments(Object.class, false, "Object non‑primitive"), arguments(java.util.Date.class, false, "Date non‑primitive"), arguments(java.math.BigDecimal.class, false, "BigDecimal non‑primitive"), arguments(int[].class, false, "int[] non‑primitive"), arguments(java.util.List.class, false, "List non‑primitive"));
    }

    @Test
    void primitiveTypesReturnTrue() {
        assertTrue(MetaUtils.isPrimitive(boolean.class), "boolean should be primitive");
        assertTrue(MetaUtils.isPrimitive(byte.class), "byte should be primitive");
        assertTrue(MetaUtils.isPrimitive(short.class), "short should be primitive");
        assertTrue(MetaUtils.isPrimitive(int.class), "int should be primitive");
        assertTrue(MetaUtils.isPrimitive(long.class), "long should be primitive");
        assertTrue(MetaUtils.isPrimitive(float.class), "float should be primitive");
        assertTrue(MetaUtils.isPrimitive(double.class), "double should be primitive");
        assertTrue(MetaUtils.isPrimitive(char.class), "char should be primitive");
        assertTrue(MetaUtils.isPrimitive(void.class), "void should be primitive");
    }

    @Test
    void wrapperTypesReturnTrue() {
        assertTrue(MetaUtils.isPrimitive(Boolean.class), "Boolean wrapper should be considered primitive");
        assertTrue(MetaUtils.isPrimitive(Byte.class), "Byte wrapper should be considered primitive");
        assertTrue(MetaUtils.isPrimitive(Short.class), "Short wrapper should be considered primitive");
        assertTrue(MetaUtils.isPrimitive(Integer.class), "Integer wrapper should be considered primitive");
        assertTrue(MetaUtils.isPrimitive(Long.class), "Long wrapper should be considered primitive");
        assertTrue(MetaUtils.isPrimitive(Float.class), "Float wrapper should be considered primitive");
        assertTrue(MetaUtils.isPrimitive(Double.class), "Double wrapper should be considered primitive");
        assertTrue(MetaUtils.isPrimitive(Character.class), "Character wrapper should be considered primitive");
    }

    @Test
    void nonPrimitiveTypesReturnFalse() {
        assertFalse(MetaUtils.isPrimitive(String.class), "String is not a primitive");
        assertFalse(MetaUtils.isPrimitive(Object.class), "Object is not a primitive");
        assertFalse(MetaUtils.isPrimitive(java.util.Date.class), "Date is not a primitive");
        assertFalse(MetaUtils.isPrimitive(java.math.BigDecimal.class), "BigDecimal is not a primitive");
        assertFalse(MetaUtils.isPrimitive(int[].class), "Array types are not primitive");
        assertFalse(MetaUtils.isPrimitive(java.util.List.class), "List is not a primitive");
    }

    @Test
    void nullArgumentThrowsNPE() {
        assertThrows(NullPointerException.class, () -> MetaUtils.isPrimitive(null));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("primitiveCases")
    void isPrimitiveParameterized(Class<?> inputClass, boolean expected, String description) {
        boolean actual = MetaUtils.isPrimitive(inputClass);
        assertEquals(expected, actual, () -> String.format("%s: expected %s but got %s", description, expected, actual));
    }
}
