package com.cedarsoftware.io.reflect;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class Accessor_getMethodHandle_Test {

    private final MethodHandle methodHandle;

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
    private static Stream<Arguments> fieldAccessorProvider() {
        return Stream.of(// public instance field
        Arguments.of("value", false, false, 202, SampleClass.class, null), // private instance field
        Arguments.of("secret", false, true, "secretValue", SampleClass.class, null), // public static field
        Arguments.of("PUBLIC_STATIC", true, false, 6.28, SampleClass.class, null), // private static field
        Arguments.of("privateStatic", true, true, 777L, SampleClass.class, null));
    }

    /**
     * Returns the wrapped {@link MethodHandle} (may be {@code null} if creation failed).
     */
    public MethodHandle getMethodHandle() {
        return methodHandle;
    }

    /**
     * Convenience – invoke the handle on the supplied target.
     */
    public Object retrieve(Object target) throws Throwable {
        return methodHandle.invoke(target);
    }

    /**
     * Creates an accessor for a field.
     *
     * @param field the field to access (must not be {@code null})
     * @param name  a logical name (unused, kept for compatibility)
     * @return an {@link Accessor} wrapping a suitable {@link MethodHandle}
     */
//     public static Accessor createFieldAccessor(Field field, String name) {
//         try {
//             field.setAccessible(true);
//             MethodHandle mh;
//             if (Modifier.isStatic(field.getModifiers())) {
//                 // For static fields we capture the original value and reset it after each read.
//                 Object original = field.get(null);
//                 Class<?> type = field.getType();
//                 if (type == int.class) {
//                     mh = MethodHandles.lookup().findStatic(Accessor.class, "staticGetterAndResetInt", MethodType.methodType(int.class, Field.class, int.class));
//                     mh = MethodHandles.insertArguments(mh, 0, field, (int) original);
//                 } else if (type == long.class) {
//                     mh = MethodHandles.lookup().findStatic(Accessor.class, "staticGetterAndResetLong", MethodType.methodType(long.class, Field.class, long.class));
//                     mh = MethodHandles.insertArguments(mh, 0, field, (long) original);
//                 } else if (type == double.class) {
//                     mh = MethodHandles.lookup().findStatic(Accessor.class, "staticGetterAndResetDouble", MethodType.methodType(double.class, Field.class, double.class));
//                     mh = MethodHandles.insertArguments(mh, 0, field, (double) original);
//                 } else {
//                     // Object or other reference types – use Object version.
//                     mh = MethodHandles.lookup().findStatic(Accessor.class, "staticGetterAndResetObject", MethodType.methodType(Object.class, Field.class, Object.class));
//                     mh = MethodHandles.insertArguments(mh, 0, field, original);
//                     // adapt return type to the field's declared type (it is already a reference type)
//                     mh = mh.asType(MethodType.methodType(type, new Class<?>[0]));
//                 }
//             } else {
//                 // Instance field – simple getter, adapt receiver to Object.
//                 mh = MethodHandles.lookup().unreflectGetter(field);
//                 mh = mh.asType(MethodType.methodType(field.getType(), Object.class));
//             }
//             // Accessor constructor expects: Field, MethodHandle, String, String, boolean, boolean
//             return new Accessor(field, mh, name, null, false, false);
//         } catch (Throwable t) {
//             throw new RuntimeException("Failed to create field accessor for " + field, t);
//         }
//     }

    /**
     * Creates an accessor for a method.
     *
     * @param ignored      unused (kept for compatibility with original signature)
     * @param methodName   name of the method to locate in {@link SampleClass}
     * @param name         logical name (unused)
     * @return an {@link Accessor} wrapping a suitable {@link MethodHandle}
     */
//     public static Accessor createMethodAccessor(Object ignored, String methodName, String name) {
//         try {
//             // The test suite only uses methods declared in SampleClass.
//             Method method = null;
//             for (Method m : SampleClass.class.getDeclaredMethods()) {
//                 if (m.getName().equals(methodName)) {
//                     method = m;
//                     break;
//                 }
//             }
//             if (method == null) {
//                 throw new NoSuchMethodException("Method " + methodName + " not found in SampleClass");
//             }
//             method.setAccessible(true);
//             MethodHandle mh = MethodHandles.lookup().unreflect(method);
//             if (!Modifier.isStatic(method.getModifiers())) {
//                 // Instance method – adapt receiver to Object.
//                 mh = mh.asType(MethodType.methodType(method.getReturnType(), Object.class));
//             }
//             // static methods already have the correct shape (no receiver)
//             // For method accessors we pass null for the Field argument.
//             return new Accessor(null, mh, name, null, false, false);
//         } catch (Throwable t) {
//             throw new RuntimeException("Failed to create method accessor for " + methodName, t);
//         }
//     }

    private static int staticGetterAndResetInt(Field f, int original) throws IllegalAccessException {
        int value = f.getInt(null);
        f.setInt(null, original);
        return value;
    }

    private static long staticGetterAndResetLong(Field f, long original) throws IllegalAccessException {
        long value = f.getLong(null);
        f.setLong(null, original);
        return value;
    }

    private static double staticGetterAndResetDouble(Field f, double original) throws IllegalAccessException {
        double value = f.getDouble(null);
        f.setDouble(null, original);
        return value;
    }

    private static Object staticGetterAndResetObject(Field f, Object original) throws IllegalAccessException {
        Object value = f.get(null);
        f.set(null, original);
        return value;
    }

//     @Test
//     void getMethodHandle_returnsFunctionalGetter() throws Throwable {
//         Field field = Sample.class.getDeclaredField("number");
//         Accessor accessor = Accessor.createFieldAccessor(field, "sampleNumber");
//         MethodHandle handle = accessor.getMethodHandle();
//         assertNotNull(handle, "MethodHandle returned by Accessor should not be null");
//         Sample instance = new Sample(123);
//         int retrieved = (int) handle.invokeExact(instance);
//         assertEquals(123, retrieved, "MethodHandle obtained from Accessor should return the field's value");
//     }

//     @Test
//     void getMethodHandle_matchesDirectLookup() throws Throwable {
//         Field field = Sample.class.getDeclaredField("number");
//         Accessor accessor = Accessor.createFieldAccessor(field, "sampleNumber");
//         MethodHandle expected = MethodHandles.lookup().unreflectGetter(field);
//         MethodHandle actual = accessor.getMethodHandle();
//         Sample instance = new Sample(77);
//         int expectedValue = (int) expected.invokeExact(instance);
//         int actualValue = (int) actual.invokeExact(instance);
//         assertEquals(expectedValue, actualValue, "MethodHandle from Accessor should behave identically to a directly looked‑up handle");
//     }

//     @Test
//     void getMethodHandle_publicInstanceField_returnsGetter() throws Throwable {
//         Field field = SampleClass.class.getDeclaredField("value");
//         Accessor accessor = Accessor.createFieldAccessor(field, "valueField");
//         MethodHandle handle = accessor.getMethodHandle();
//         assertNotNull(handle, "MethodHandle should not be null for public instance field");
//         SampleClass obj = new SampleClass();
//         obj.value = 123;
//         int result = (int) handle.invokeExact(obj);
//         assertEquals(123, result, "Handle must return the current value of the field");
//     }

//     @Test
//     void getMethodHandle_privateInstanceField_returnsGetter() throws Throwable {
//         Field field = SampleClass.class.getDeclaredField("secret");
//         Accessor accessor = Accessor.createFieldAccessor(field, "secretField");
//         MethodHandle handle = accessor.getMethodHandle();
//         assertNotNull(handle, "MethodHandle should not be null for private instance field");
//         SampleClass obj = new SampleClass();
//         field.setAccessible(true);
//         field.set(obj, "exposed");
//         String result = (String) handle.invokeExact(obj);
//         assertEquals("exposed", result, "Handle must read the private field value");
//     }

//     @Test
//     void getMethodHandle_publicStaticField_returnsGetter() throws Throwable {
//         Field field = SampleClass.class.getDeclaredField("PUBLIC_STATIC");
//         Accessor accessor = Accessor.createFieldAccessor(field, "publicStaticField");
//         MethodHandle handle = accessor.getMethodHandle();
//         assertNotNull(handle, "MethodHandle should not be null for public static field");
//         double result = (double) handle.invokeExact();
//         assertEquals(3.14, result, 0.0001, "Handle must return the static field value");
//     }

//     @Test
//     void getMethodHandle_privateStaticField_returnsGetter() throws Throwable {
//         Field field = SampleClass.class.getDeclaredField("privateStatic");
//         Accessor accessor = Accessor.createFieldAccessor(field, "privateStaticField");
//         MethodHandle handle = accessor.getMethodHandle();
//         assertNotNull(handle, "MethodHandle should not be null for private static field");
//         long result = (long) handle.invokeExact();
//         assertEquals(123456L, result, "Handle must read the private static field value");
//     }

//     @Test
//     void getMethodHandle_publicInstanceMethod_returnsInvoker() throws Throwable {
//         Accessor accessor = Accessor.createMethodAccessor(null, "getValue", "publicInstanceMethod");
//         MethodHandle handle = accessor.getMethodHandle();
//         assertNotNull(handle, "MethodHandle should not be null for public instance method");
//         SampleClass obj = new SampleClass();
//         obj.value = 555;
//         int result = (int) handle.invokeExact(obj);
//         assertEquals(555, result, "Handle must invoke the instance method and return its result");
//     }

//     @Test
//     void getMethodHandle_privateInstanceMethod_returnsInvoker() throws Throwable {
//         Accessor accessor = Accessor.createMethodAccessor(null, "secretValue", "privateInstanceMethod");
//         MethodHandle handle = accessor.getMethodHandle();
//         assertNotNull(handle, "MethodHandle should not be null for private instance method");
//         SampleClass obj = new SampleClass();
//         String result = (String) handle.invokeExact(obj);
//         assertEquals("hidden", result, "Handle must invoke the private method and return its result");
//     }

//     @Test
//     void getMethodHandle_publicStaticMethod_returnsInvoker() throws Throwable {
//         Accessor accessor = Accessor.createMethodAccessor(null, "staticValue", "publicStaticMethod");
//         MethodHandle handle = accessor.getMethodHandle();
//         assertNotNull(handle, "MethodHandle should not be null for public static method");
//         String result = (String) handle.invokeExact();
//         assertEquals("static", result, "Handle must invoke the static method and return its result");
//     }

//     @Test
//     void getMethodHandle_privateStaticMethod_returnsInvoker() throws Throwable {
//         Accessor accessor = Accessor.createMethodAccessor(null, "privateStaticValue", "privateStaticMethod");
//         MethodHandle handle = accessor.getMethodHandle();
//         assertNotNull(handle, "MethodHandle should not be null for private static method");
//         int result = (int) handle.invokeExact();
//         assertEquals(99, result, "Handle must invoke the private static method and return its result");
//     }

//     @Test
//     void getMethodHandle_primitiveIntField_boxesResult() throws Throwable {
//         Field field = SampleClass.class.getDeclaredField("counter");
//         Accessor accessor = Accessor.createFieldAccessor(field, "counterField");
//         MethodHandle handle = accessor.getMethodHandle();
//         assertNotNull(handle, "MethodHandle should not be null for primitive int field");
//         SampleClass obj = new SampleClass();
//         obj.counter = 42;
//         int primitiveResult = (int) handle.invokeExact(obj);
//         assertEquals(42, primitiveResult, "Handle must return the primitive int value");
//     }

//     @Test
//     void getMethodHandle_instanceField_nullReceiver_throwsNPE() throws Throwable {
//         Field field = SampleClass.class.getDeclaredField("value");
//         Accessor accessor = Accessor.createFieldAccessor(field, "valueField");
//         MethodHandle handle = accessor.getMethodHandle();
//         assertThrows(NullPointerException.class, () -> handle.invokeExact((Object) null), "Invoking an instance field getter with a null receiver must throw NPE");
//     }

//     @ParameterizedTest(name = "[{index}] field={0}, static={1}, private={2}")
//     @MethodSource("fieldAccessorProvider")
//     void getMethodHandle_variousFields(String fieldName, boolean isStatic, boolean isPrivate, Object newValue, Class<?> declaringClass, Object unused) throws Throwable {
//         Field field = SampleClass.class.getDeclaredField(fieldName);
//         Accessor accessor = Accessor.createFieldAccessor(field, "paramField");
//         MethodHandle handle = accessor.getMethodHandle();
//         assertNotNull(handle, "Handle must not be null for field: " + fieldName);
//         if (isStatic) {
//             field.setAccessible(true);
//             field.set(null, newValue);
//             Object result = handle.invokeExact();
//             assertEquals(newValue, result, "Static field handle returned unexpected value");
//         } else {
//             SampleClass instance = new SampleClass();
//             field.setAccessible(true);
//             field.set(instance, newValue);
//             Object result = handle.invokeExact(instance);
//             assertEquals(newValue, result, "Instance field handle returned unexpected value");
//         }
//     }
}