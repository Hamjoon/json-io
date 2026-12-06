package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.lang.reflect.Array;

class MetaUtils_throwIfSecurityConcern_Test {

    private static Class<?> classFromString(String name) {
        // Primitive types and their array forms are handled explicitly.
        switch(name) {
            case "byte":
                return byte.class;
            case "short":
                return short.class;
            case "int":
                return int.class;
            case "long":
                return long.class;
            case "float":
                return float.class;
            case "double":
                return double.class;
            case "char":
                return char.class;
            case "boolean":
                return boolean.class;
            case "void":
                return void.class;
            case "byte[]":
                return byte[].class;
            case "short[]":
                return short[].class;
            case "int[]":
                return int[].class;
            case "long[]":
                return long[].class;
            case "float[]":
                return float[].class;
            case "double[]":
                return double[].class;
            case "char[]":
                return char[].class;
            case "boolean[]":
                return boolean[].class;
            case "void[]":
                // Java does not have a void[] type; this case should never be requested.
                throw new IllegalArgumentException("void[] type is not supported");
        }
        // Generic array handling – e.g. "java.lang.Object[]", "java.util.List[]", etc.
        if (name.endsWith("[]")) {
            String componentName = name.substring(0, name.length() - 2);
            Class<?> componentClass = classFromString(componentName);
            // Create a zero‑length array of the component type and return its class.
            return Array.newInstance(componentClass, 0).getClass();
        }
        // Normal class loading.
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("Unable to resolve class name: " + name, e);
        }
    }

    private static Stream<Arguments> exceptionCases() {
        return Stream.of(arguments(classFromString("java.lang.Number"), classFromString("java.lang.Integer"), "Integer is assignable to Number"), arguments(classFromString("java.util.Collection"), classFromString("java.util.ArrayList"), "ArrayList implements Collection"), arguments(classFromString("com.cedarsoftware.io.MetaUtils"), classFromString("com.cedarsoftware.io.MetaUtils"), "Same class should trigger exception"), arguments(classFromString("java.util.List"), classFromString("java.util.ArrayList"), "ArrayList implements List"), arguments(classFromString("java.io.InputStream"), classFromString("java.io.ByteArrayInputStream"), "ByteArrayInputStream extends abstract InputStream"), arguments(classFromString("java.lang.Enum"), classFromString("java.time.DayOfWeek"), "All enums extend java.lang.Enum"), arguments(classFromString("java.lang.Object"), classFromString("java.lang.String"), "Object is assignable from every reference type"), arguments(classFromString("int"), classFromString("int"), "Primitive int is assignable from itself"), arguments(classFromString("boolean"), classFromString("boolean"), "Primitive boolean is assignable from itself"), arguments(classFromString("int[]"), classFromString("int[]"), "int[] is assignable from itself"), arguments(classFromString("byte[]"), classFromString("byte[]"), "byte[] is assignable from itself"), arguments(classFromString("void"), classFromString("void"), "void type assignable from itself"), arguments(classFromString("java.lang.Object[]"), classFromString("java.lang.String[]"), "String[] is assignable to Object[]"), arguments(classFromString("java.lang.String"), classFromString("java.lang.String"), "String is final; same class should still trigger"));
    }

    private static Stream<Arguments> noExceptionCases() {
        return Stream.of(arguments(classFromString("java.lang.Number"), classFromString("java.lang.String"), "String is not a Number"), arguments(classFromString("java.util.Map"), classFromString("java.util.List"), "List does not implement Map"), arguments(classFromString("java.lang.Object"), classFromString("int"), "Primitive int is not assignable to Object"), arguments(classFromString("java.lang.Number"), classFromString("int"), "int is primitive; Number.isAssignableFrom(int) is false"));
    }

    private static Arguments arguments(Class<?> securityConcern, Class<?> target, String description) {
        return Arguments.of(securityConcern, target, description);
    }

    @Test
    void throwsWhenSecurityConcernIsAssignable() {
        JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.throwIfSecurityConcern(Number.class, Integer.class));
        assertTrue(ex.getMessage().contains(Number.class.getName()), "Exception message should contain the security‑concern class name");
    }

    @Test
    void throwsWhenSecurityConcernIsSameClass() {
        JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.throwIfSecurityConcern(ProcessBuilder.class, ProcessBuilder.class));
        assertTrue(ex.getMessage().contains(ProcessBuilder.class.getName()));
    }

    @Test
    void doesNotThrowWhenNotAssignable() {
        assertDoesNotThrow(() -> MetaUtils.throwIfSecurityConcern(Number.class, String.class));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionCases")
    void throwsWhenAssignable(Class<?> securityConcern, Class<?> target, String description) {
        JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.throwIfSecurityConcern(securityConcern, target), description);
        assertTrue(ex.getMessage().contains(securityConcern.getName()), () -> "Exception message should contain the security‑concern class name: " + securityConcern.getName());
    }

    @Test
    void nullSecurityConcernThrowsNPE() {
        Class<?> target = String.class;
        assertThrows(NullPointerException.class, () -> MetaUtils.throwIfSecurityConcern(null, target), "Calling with a null securityConcern should throw NullPointerException");
    }

    @Test
    void nullTargetDoesNotThrow() {
        Class<?> securityConcern = Number.class;
        assertDoesNotThrow(() -> MetaUtils.throwIfSecurityConcern(securityConcern, null), "Calling with a null target class should not throw (assignable check returns false)");
    }

    @Test
    void bothParametersNullThrowsNPE() {
        assertThrows(NullPointerException.class, () -> MetaUtils.throwIfSecurityConcern(null, null), "Both parameters null must result in NullPointerException");
    }
}
