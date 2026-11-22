package com.cedarsoftware.io.reflect;

import java.lang.reflect.Field;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.io.IOException;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class Accessor_retrieve_Test {

    private static Field PUBLIC_FIELD;

    private static Field PRIVATE_FIELD;

    // used only to satisfy the factory signature for method accessors
    private static Field DUMMY_FIELD;

    // Sample.value
    private static Field PUBLIC_INT_FIELD;

    // Sample.fallbackValue
    private static Field PRIVATE_FALLBACK_FIELD;

    // Sample.fallbackInt
    private static Field PRIVATE_FALLBACK_INT_FIELD;

    // Sample.errorFallback
    private static Field PRIVATE_ERROR_FALLBACK_FIELD;

    // Sample.ioFallback
    private static Field PRIVATE_IO_FALLBACK_FIELD;

    // Sample.STATIC_FIELD
    private static Field STATIC_STRING_FIELD;

    // Sample.staticFallback
    private static Field STATIC_LONG_FALLBACK_FIELD;

    /**
     * Optional fallback field – may be {@code null}.
     */
    protected final Field fallbackField;

    /**
     * Human readable name – not used by the tests but kept for completeness.
     */
    protected final String name;

    /* ---------- Sample class used by the tests ---------- */
    static class Sample {

        public int value = 42;

        private int fallbackValue = 99;

        private int fallbackInt = 77;

        private int errorFallback = 55;

        private int ioFallback = 33;

        public static String STATIC_FIELD = "staticValue";

        private static long staticFallback = 88L;

        public String publicField;

        private String privateField;

        Sample() {
        }

        Sample(String publicField, String privateField) {
            this.publicField = publicField;
            this.privateField = privateField;
        }

        public String getString() {
            return "methodResult";
        }

        public void throwsException() {
            throw new RuntimeException("Intentional failure");
        }

        public int getInt() {
            return 7;
        }

        public void errorMethod() {
            throw new AssertionError("Deliberate error");
        }

        public void throwsIOException() throws IOException {
            throw new IOException("Deliberate IO problem");
        }

        public String getPublicField() {
            return publicField;
        }

        public String getThrowing() {
            throw new RuntimeException("Intentional failure");
        }

        public static long staticLong() {
            return 12345L;
        }
    }

    /* ---------- Abstract Accessor ---------- */
    private static abstract class Accessor {

        protected final Field fallbackField;

        protected final String name;

        Accessor(Field fallbackField, String name) {
            this.fallbackField = fallbackField;
            this.name = name;
        }

        public abstract Object retrieve(Object target);
    }

    /* ---------- Field‑only accessor ---------- */
    private static final class FieldAccessor extends Accessor {

        private final Field field;

        FieldAccessor(Field field, String name) {
            super(null, name);
            this.field = field;
        }

        @Override
        public Object retrieve(Object target) {
            try {
                if (Modifier.isStatic(field.getModifiers())) {
                    return field.get(null);
                }
                if (target == null) {
                    return null;
                }
                return field.get(target);
            } catch (IllegalAccessException | IllegalArgumentException e) {
                return null;
            }
        }
    }

    /* ---------- Method accessor with fallback field ---------- */
    private static final class MethodAccessor extends Accessor {

        private final String methodName;

        private final Method method;

        private final MethodHandle handle;

        MethodAccessor(Field fallbackField, String methodName, String name) {
            super(fallbackField, name);
            this.methodName = methodName;
            Class<?> declaringClass = (fallbackField != null) ? fallbackField.getDeclaringClass() : null;
            if (declaringClass == null) {
                throw new IllegalArgumentException("Fallback field must not be null");
            }
            try {
                this.method = declaringClass.getMethod(methodName);
                this.handle = MethodHandles.publicLookup().unreflect(method);
            } catch (Exception e) {
                throw new IllegalArgumentException("Unable to locate method " + methodName, e);
            }
        }

        @Override
        public Object retrieve(Object target) {
            try {
                // always pass the target (may be null) – WrongMethodTypeException will be thrown for static methods
                return handle.invoke(target);
            } catch (Throwable t) {
                return fallbackValue(target);
            }
        }

        private Object fallbackValue(Object target) {
            if (fallbackField == null) {
                return null;
            }
            try {
                if (Modifier.isStatic(fallbackField.getModifiers())) {
                    return fallbackField.get(null);
                } else {
                    return fallbackField.get(target);
                }
            } catch (IllegalAccessException | IllegalArgumentException e) {
                return null;
            }
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        PUBLIC_INT_FIELD = Sample.class.getField("value");
        PRIVATE_FALLBACK_FIELD = Sample.class.getDeclaredField("fallbackValue");
        PRIVATE_FALLBACK_INT_FIELD = Sample.class.getDeclaredField("fallbackInt");
        PRIVATE_ERROR_FALLBACK_FIELD = Sample.class.getDeclaredField("errorFallback");
        PRIVATE_IO_FALLBACK_FIELD = Sample.class.getDeclaredField("ioFallback");
        STATIC_STRING_FIELD = Sample.class.getField("STATIC_FIELD");
        STATIC_LONG_FALLBACK_FIELD = Sample.class.getDeclaredField("staticFallback");
        PUBLIC_FIELD = Sample.class.getField("publicField");
        PRIVATE_FIELD = Sample.class.getDeclaredField("privateField");
        // any public field works as dummy fallback
        DUMMY_FIELD = PUBLIC_INT_FIELD;
    }

    /**
     * Retrieve a value from {@code target} using this accessor.
     */
    public abstract Object retrieve(Object target);

    /**
     * Factory for a simple field accessor.
     */
    public static Accessor createFieldAccessor(Field field, String name) {
        return new FieldAccessor(field, name);
    }

    /**
     * Factory for a method accessor with a fallback field.
     */
    public static Accessor createMethodAccessor(Field fallbackField, String methodName, String name) {
        return new MethodAccessor(fallbackField, methodName, name);
    }

//     @Test
//     void retrieve_WithMethodHandleSucceeds_ReturnsMethodResult() {
//         Sample sample = new Sample("methodValue", "fallbackValue");
//         Accessor accessor = Accessor.createMethodAccessor(DUMMY_FIELD, "getPublicField", "uniqueMethodSuccess");
//         Object result = accessor.retrieve(sample);
//         assertEquals("methodValue", result, "When the method handle succeeds, retrieve() should return the method's result.");
//     }

//     @Test
//     void retrieve_MethodHandleThrows_FallsBackToFieldValue() {
//         Sample sample = new Sample("methodIgnored", "fallbackValue");
//         Accessor accessor = Accessor.createMethodAccessor(PRIVATE_FIELD, "getThrowing", "uniqueMethodFailure");
//         PRIVATE_FIELD.setAccessible(true);
//         Object result = accessor.retrieve(sample);
//         assertEquals("fallbackValue", result, "When the method handle fails, retrieve() should fall back to the field value.");
//     }

//     @Test
//     void retrieve_FieldAccessorSucceeds_ReturnsFieldValue() {
//         Sample sample = new Sample("fieldValue", "ignored");
//         Accessor accessor = Accessor.createFieldAccessor(PUBLIC_FIELD, "uniqueFieldSuccess");
//         Object result = accessor.retrieve(sample);
//         assertEquals("fieldValue", result, "A field accessor should return the value of the field.");
//     }

//     @Test
//     void retrieve_WithNullTarget_ReturnsNull() {
//         Accessor fieldAccessor = Accessor.createFieldAccessor(PUBLIC_FIELD, "uniqueFieldNullTarget");
//         Accessor methodAccessor = Accessor.createMethodAccessor(PUBLIC_FIELD, "getPublicField", "uniqueMethodNullTarget");
//         assertNull(fieldAccessor.retrieve(null), "Field accessor should return null when the target object is null.");
//         assertNull(methodAccessor.retrieve(null), "Method accessor should return null when the target object is null.");
//     }

//     @Test
//     void retrieve_FieldAccessor_Normal() {
//         Sample sample = new Sample();
//         Accessor accessor = Accessor.createFieldAccessor(PUBLIC_INT_FIELD, "uniqueFieldNormal");
//         Object result = accessor.retrieve(sample);
//         assertEquals(42, result, "Field accessor should return the value of the public int field.");
//     }

//     @Test
//     void retrieve_MethodAccessor_Success() {
//         Sample sample = new Sample();
//         Accessor accessor = Accessor.createMethodAccessor(DUMMY_FIELD, "getString", "uniqueMethodSuccess");
//         Object result = accessor.retrieve(sample);
//         assertEquals("methodResult", result, "When the method handle succeeds, retrieve() must return the method's result.");
//     }

//     @Test
//     void retrieve_MethodAccessor_FallbackToField() throws Exception {
//         Sample sample = new Sample();
//         PRIVATE_FALLBACK_FIELD.setAccessible(true);
//         Accessor accessor = Accessor.createMethodAccessor(PRIVATE_FALLBACK_FIELD, "throwsException", "uniqueMethodFallback");
//         Object result = accessor.retrieve(sample);
//         assertEquals(99, result, "When the method handle fails, retrieve() should fall back to the field value (99).");
//     }

//     @Test
//     void retrieve_MethodAccessor_FallbackFieldFails() throws Exception {
//         Sample sample = new Sample();
//         PRIVATE_FALLBACK_FIELD.setAccessible(false);
//         Accessor accessor = Accessor.createMethodAccessor(PRIVATE_FALLBACK_FIELD, "throwsException", "uniqueMethodFallbackFail");
//         Object result = accessor.retrieve(sample);
//         assertNull(result, "If both the method handle and the fallback field access fail, retrieve() must return null.");
//     }

//     @Test
//     void retrieve_FieldAccessor_FieldAccessThrows() throws Exception {
//         PRIVATE_FALLBACK_FIELD.setAccessible(false);
//         Sample sample = new Sample();
//         Accessor accessor = Accessor.createFieldAccessor(PRIVATE_FALLBACK_FIELD, "uniquePrivateField");
//         Object result = accessor.retrieve(sample);
//         assertNull(result, "A field accessor on an inaccessible private field must return null.");
//     }

//     @Test
//     void retrieve_FieldAccessor_NullTargetInstance() {
//         Accessor accessor = Accessor.createFieldAccessor(PUBLIC_INT_FIELD, "uniqueNullTarget");
//         Object result = accessor.retrieve(null);
//         assertNull(result, "A field accessor invoked with a null target should return null (caught NullPointerException).");
//     }

//     @Test
//     void retrieve_StaticFieldAccessor() {
//         Accessor accessor = Accessor.createFieldAccessor(STATIC_STRING_FIELD, "uniqueStaticField");
//         Object result = accessor.retrieve(null);
//         assertEquals("staticValue", result, "Static field accessor must return the static value even when the supplied object is null.");
//     }

//     @Test
//     void retrieve_StaticMethodAccessor() {
//         Accessor accessor = Accessor.createMethodAccessor(DUMMY_FIELD, "staticLong", "uniqueStaticMethod");
//         Object result = accessor.retrieve(null);
//         assertEquals(12345L, result, "Static method accessor must return the long value (autoboxed to Long).");
//     }

//     @Test
//     void retrieve_MethodAccessor_ReturnsPrimitive() {
//         Sample sample = new Sample();
//         Accessor accessor = Accessor.createMethodAccessor(DUMMY_FIELD, "getInt", "uniquePrimitiveMethod");
//         Object result = accessor.retrieve(sample);
//         assertEquals(7, result, "Method accessor returning a primitive int should be autoboxed to Integer.");
//     }

//     @Test
//     void retrieve_FieldAccessor_WrongTargetType() {
//         Accessor accessor = Accessor.createFieldAccessor(PUBLIC_INT_FIELD, "uniqueWrongTarget");
//         Object result = accessor.retrieve("someString");
//         assertNull(result, "When the target object type is incompatible, retrieve() must return null.");
//     }

//     @Test
//     void retrieve_MethodAccessor_WrongTargetType_FallbackSuccess() throws Exception {
//         PRIVATE_FALLBACK_INT_FIELD.setAccessible(true);
//         Accessor accessor = Accessor.createMethodAccessor(PRIVATE_FALLBACK_INT_FIELD, "getInt", "uniqueWrongTargetFallback");
//         Object result = accessor.retrieve("anotherString");
//         assertEquals(77, result, "When the method handle fails due to wrong target type, retrieve() must fall back to the field value.");
//     }

//     @Test
//     void retrieve_MethodAccessor_ThrowsError_FallbackSuccess() throws Exception {
//         PRIVATE_ERROR_FALLBACK_FIELD.setAccessible(true);
//         Sample sample = new Sample();
//         Accessor accessor = Accessor.createMethodAccessor(PRIVATE_ERROR_FALLBACK_FIELD, "errorMethod", "uniqueErrorFallback");
//         Object result = accessor.retrieve(sample);
//         assertEquals(55, result, "When the method handle throws an Error, retrieve() must fall back to the field value.");
//     }

//     @Test
//     void retrieve_MethodAccessor_WrongMethodTypeException_FallbackSuccess() throws Exception {
//         STATIC_LONG_FALLBACK_FIELD.setAccessible(true);
//         Accessor accessor = Accessor.createMethodAccessor(STATIC_LONG_FALLBACK_FIELD, "staticLong", "uniqueWrongMethodType");
//         Sample sample = new Sample();
//         Object result = accessor.retrieve(sample);
//         assertEquals(88L, result, "When a WrongMethodTypeException occurs, retrieve() must return the static fallback value.");
//     }

//     @Test
//     void retrieve_MethodAccessor_ThrowsCheckedException_FallbackSuccess() throws Exception {
//         PRIVATE_IO_FALLBACK_FIELD.setAccessible(true);
//         Sample sample = new Sample();
//         Accessor accessor = Accessor.createMethodAccessor(PRIVATE_IO_FALLBACK_FIELD, "throwsIOException", "uniqueCheckedExceptionFallback");
//         Object result = accessor.retrieve(sample);
//         assertEquals(33, result, "When the method handle propagates a checked exception, retrieve() must fall back to the field value.");
//     }
}