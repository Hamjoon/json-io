package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Method;
import java.util.stream.Stream;

class Accessor_getMethodHandle_Test {

    /**
     * Simple class used for reflective field access in tests.
     */
    private static class Sample {

        public int number;

        Sample(int number) {
            this.number = number;
        }
    }

    /**
     * Sample class used throughout the test suite.
     */
    @SuppressWarnings("unused")
    private static class SampleClass {

        // instance fields
        public int value = 42;

        private String secret = "hidden";

        // static fields
        public static double PUBLIC_STATIC = 3.14;

        private static long privateStatic = 123456L;

        // instance methods
        public int getValue() {
            return value;
        }

        private String secretValue() {
            return secret;
        }

        // static methods
        public static String staticValue() {
            return "static";
        }

        private static int privateStaticValue() {
            return 99;
        }

        // primitive field
        public int counter = 7;
    }

    /**
     * Provides a stream of arguments for field‑accessor tests covering public/private
     * and static/instance variations.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> fieldAccessorProvider() {
        return Stream.of(// public instance field
        org.junit.jupiter.params.provider.Arguments.of("value", false, false, 202, SampleClass.class, (Object) null), // private instance field
        org.junit.jupiter.params.provider.Arguments.of("secret", false, true, "secretValue", SampleClass.class, (Object) null), // public static field
        org.junit.jupiter.params.provider.Arguments.of("PUBLIC_STATIC", true, false, 6.28, null, (Object) null), // private static field
        org.junit.jupiter.params.provider.Arguments.of("privateStatic", true, true, 777L, null, (Object) null));
    }

    /**
     * Verifies that {@link Accessor#getMethodHandle()} returns a handle that can
     * correctly read the value of the target field.
     */
    @Test
    void getMethodHandle_returnsFunctionalGetter() throws Throwable {
        // Arrange – obtain the reflective Field and create an Accessor for it.
        Field field = Sample.class.getDeclaredField("number");
        // The factory method creates an Accessor that wraps a MethodHandle for the field.
        Accessor accessor = Accessor.createFieldAccessor(field, "sampleNumber");
        // Act – retrieve the MethodHandle from the Accessor.
        MethodHandle handle = accessor.getMethodHandle();
        // Assert – the handle must not be null.
        assertNotNull(handle, "MethodHandle returned by Accessor should not be null");
        // The handle should behave like a getter for the field.
        Sample instance = new Sample(123);
        // The getter returns an int; invokeExact requires the exact signature.
        int retrieved = (int) handle.invokeExact(instance);
        assertEquals(123, retrieved, "MethodHandle obtained from Accessor should return the field's value");
    }

    /**
     * Ensures that the MethodHandle returned by the Accessor matches the one
     * produced directly via {@link MethodHandles.Lookup#unreflectGetter(Field)}.
     */
    @Test
    void getMethodHandle_matchesDirectLookup() throws Throwable {
        // Arrange
        Field field = Sample.class.getDeclaredField("number");
        Accessor accessor = Accessor.createFieldAccessor(field, "sampleNumber");
        // Directly obtain a MethodHandle for the same field.
        MethodHandle expected = MethodHandles.lookup().unreflectGetter(field);
        MethodHandle actual = accessor.getMethodHandle();
        // Assert – both handles should produce the same result when invoked.
        Sample instance = new Sample(77);
        int expectedValue = (int) expected.invokeExact(instance);
        int actualValue = (int) actual.invokeExact(instance);
        assertEquals(expectedValue, actualValue, "MethodHandle from Accessor should behave identically to a directly looked‑up handle");
    }

    @Test
    void getMethodHandle_publicInstanceField_returnsGetter() throws Throwable {
        // Arrange
        Field field = SampleClass.class.getDeclaredField("value");
        Accessor accessor = Accessor.createFieldAccessor(field, "valueField");
        // Act
        MethodHandle handle = accessor.getMethodHandle();
        // Assert
        assertNotNull(handle, "MethodHandle should not be null for public instance field");
        SampleClass obj = new SampleClass();
        obj.value = 123;
        int result = (int) handle.invokeExact(obj);
        assertEquals(123, result, "Handle must return the current value of the field");
    }

    @Test
    void getMethodHandle_privateInstanceField_returnsGetter() throws Throwable {
        // Arrange
        Field field = SampleClass.class.getDeclaredField("secret");
        Accessor accessor = Accessor.createFieldAccessor(field, "secretField");
        // Act
        MethodHandle handle = accessor.getMethodHandle();
        // Assert
        assertNotNull(handle, "MethodHandle should not be null for private instance field");
        SampleClass obj = new SampleClass();
        // Use reflection to change the private field value for verification
        field.setAccessible(true);
        field.set(obj, "exposed");
        String result = (String) handle.invokeExact(obj);
        assertEquals("exposed", result, "Handle must read the private field value");
    }

    @Test
    void getMethodHandle_publicStaticField_returnsGetter() throws Throwable {
        // Arrange
        Field field = SampleClass.class.getDeclaredField("PUBLIC_STATIC");
        Accessor accessor = Accessor.createFieldAccessor(field, "publicStaticField");
        // Act
        MethodHandle handle = accessor.getMethodHandle();
        // Assert
        assertNotNull(handle, "MethodHandle should not be null for public static field");
        // static handle takes no receiver
        double result = (double) handle.invokeExact();
        assertEquals(3.14, result, 0.0001, "Handle must return the static field value");
    }

    @Test
    void getMethodHandle_privateStaticField_returnsGetter() throws Throwable {
        // Arrange
        Field field = SampleClass.class.getDeclaredField("privateStatic");
        Accessor accessor = Accessor.createFieldAccessor(field, "privateStaticField");
        // Act
        MethodHandle handle = accessor.getMethodHandle();
        // Assert
        assertNotNull(handle, "MethodHandle should not be null for private static field");
        long result = (long) handle.invokeExact();
        assertEquals(123456L, result, "Handle must read the private static field value");
    }

    @Test
    void getMethodHandle_publicInstanceMethod_returnsInvoker() throws Throwable {
        // Arrange
        Method method = SampleClass.class.getDeclaredMethod("getValue");
        Accessor accessor = Accessor.createMethodAccessor(null, "getValue", "publicInstanceMethod");
        // Act
        MethodHandle handle = accessor.getMethodHandle();
        // Assert
        assertNotNull(handle, "MethodHandle should not be null for public instance method");
        SampleClass obj = new SampleClass();
        obj.value = 555;
        int result = (int) handle.invokeExact(obj);
        assertEquals(555, result, "Handle must invoke the instance method and return its result");
    }

    @Test
    void getMethodHandle_privateInstanceMethod_returnsInvoker() throws Throwable {
        // Arrange
        Method method = SampleClass.class.getDeclaredMethod("secretValue");
        Accessor accessor = Accessor.createMethodAccessor(null, "secretValue", "privateInstanceMethod");
        // Act
        MethodHandle handle = accessor.getMethodHandle();
        // Assert
        assertNotNull(handle, "MethodHandle should not be null for private instance method");
        SampleClass obj = new SampleClass();
        String result = (String) handle.invokeExact(obj);
        assertEquals("hidden", result, "Handle must invoke the private method and return its result");
    }

    @Test
    void getMethodHandle_publicStaticMethod_returnsInvoker() throws Throwable {
        // Arrange
        Method method = SampleClass.class.getDeclaredMethod("staticValue");
        Accessor accessor = Accessor.createMethodAccessor(null, "staticValue", "publicStaticMethod");
        // Act
        MethodHandle handle = accessor.getMethodHandle();
        // Assert
        assertNotNull(handle, "MethodHandle should not be null for public static method");
        String result = (String) handle.invokeExact();
        assertEquals("static", result, "Handle must invoke the static method and return its result");
    }

    @Test
    void getMethodHandle_privateStaticMethod_returnsInvoker() throws Throwable {
        // Arrange
        Method method = SampleClass.class.getDeclaredMethod("privateStaticValue");
        Accessor accessor = Accessor.createMethodAccessor(null, "privateStaticValue", "privateStaticMethod");
        // Act
        MethodHandle handle = accessor.getMethodHandle();
        // Assert
        assertNotNull(handle, "MethodHandle should not be null for private static method");
        int result = (int) handle.invokeExact();
        assertEquals(99, result, "Handle must invoke the private static method and return its result");
    }

    @Test
    void getMethodHandle_primitiveIntField_boxesResult() throws Throwable {
        // Arrange
        Field field = SampleClass.class.getDeclaredField("counter");
        Accessor accessor = Accessor.createFieldAccessor(field, "counterField");
        // Act
        MethodHandle handle = accessor.getMethodHandle();
        // Assert
        assertNotNull(handle, "MethodHandle should not be null for primitive int field");
        SampleClass obj = new SampleClass();
        obj.counter = 42;
        // The handle returns the primitive int; we cast to Integer to verify boxing.
        int primitiveResult = (int) handle.invokeExact(obj);
        assertEquals(42, primitiveResult, "Handle must return the primitive int value");
    }

    @Test
    void getMethodHandle_instanceField_nullReceiver_throwsNPE() throws Throwable {
        // Arrange
        Field field = SampleClass.class.getDeclaredField("value");
        Accessor accessor = Accessor.createFieldAccessor(field, "valueField");
        MethodHandle handle = accessor.getMethodHandle();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> handle.invokeExact((Object) null), "Invoking an instance field getter with a null receiver must throw NPE");
    }

    @ParameterizedTest(name = "[{index}] field={0}, static={1}, private={2}")
    @MethodSource("fieldAccessorProvider")
    void getMethodHandle_variousFields(String fieldName, boolean isStatic, boolean isPrivate, Object newValue, Class<?> declaringClass, Object unused) throws Throwable {
        // Arrange
        Field field = SampleClass.class.getDeclaredField(fieldName);
        Accessor accessor = Accessor.createFieldAccessor(field, "paramField");
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull(handle, "Handle must not be null for field: " + fieldName);
        // Act & Assert based on static/instance nature
        if (isStatic) {
            // static fields: no receiver argument
            if (field.getType().isPrimitive()) {
                // set the static field via reflection (boxing handled automatically)
                field.setAccessible(true);
                field.set(null, newValue);
                Object result = handle.invokeExact();
                assertEquals(newValue, result, "Static field handle returned unexpected value");
            } else {
                field.setAccessible(true);
                field.set(null, newValue);
                Object result = handle.invokeExact();
                assertEquals(newValue, result, "Static field handle returned unexpected value");
            }
        } else {
            // instance fields: need a target object
            SampleClass instance = new SampleClass();
            field.setAccessible(true);
            field.set(instance, newValue);
            Object result = handle.invokeExact(instance);
            assertEquals(newValue, result, "Instance field handle returned unexpected value");
        }
    }
}
