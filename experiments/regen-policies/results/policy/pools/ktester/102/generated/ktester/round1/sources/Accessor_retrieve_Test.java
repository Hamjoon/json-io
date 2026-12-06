package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Accessor_retrieve_Test {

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
     * Simple POJO used by the tests.
     */
    static class Sample {

        /* ---------- fields ---------- */
        // public int field (normal case)
        public int value = 42;

        // private fallback for method failures
        private int fallbackValue = 99;

        // private fallback for wrong‑target‑type case
        private int fallbackInt = 77;

        // private fallback for error‑throwing method
        private int errorFallback = 55;

        // private fallback for checked‑exception case
        private int ioFallback = 33;

        public static String STATIC_FIELD = "staticValue";

        // static fallback for WrongMethodTypeException case
        private static long staticFallback = 88L;

        // fields used by the unit‑tests that expect String values
        public String publicField;

        private String privateField;

        /* ---------- constructors ---------- */
        Sample() {
            // default constructor – fields keep their default values
        }

        Sample(String publicField, String privateField) {
            this.publicField = publicField;
            this.privateField = privateField;
        }

        /* ---------- instance methods ---------- */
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

        // method used by the first two tests
        public String getPublicField() {
            return publicField;
        }

        // method that always throws – used to trigger fallback logic
        public String getThrowing() {
            throw new RuntimeException("Intentional failure");
        }

        /* ---------- static methods ---------- */
        public static long staticLong() {
            return 12345L;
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
        // fields required by the first three tests
        PUBLIC_FIELD = Sample.class.getField("publicField");
        PRIVATE_FIELD = Sample.class.getDeclaredField("privateField");
        // any public field works as the dummy fallback for method accessors
        DUMMY_FIELD = PUBLIC_INT_FIELD;
    }

    @Test
    void retrieve_WithMethodHandleSucceeds_ReturnsMethodResult() {
        // Arrange
        Sample sample = new Sample("methodValue", "fallbackValue");
        Accessor accessor = Accessor.createMethodAccessor(// fallback field (publicInt)
        DUMMY_FIELD, // method that returns the public field
        "getPublicField", "uniqueMethodSuccess");
        // Act
        Object result = accessor.retrieve(sample);
        // Assert
        assertEquals("methodValue", result, "When the method handle succeeds, retrieve() should return the method's result.");
    }

    @Test
    void retrieve_MethodHandleThrows_FallsBackToFieldValue() {
        // Arrange
        Sample sample = new Sample("methodIgnored", "fallbackValue");
        Accessor accessor = Accessor.createMethodAccessor(// fallback field (private)
        PRIVATE_FIELD, // method that throws an exception
        "getThrowing", "uniqueMethodFailure");
        // make the private fallback field accessible so that the fallback succeeds
        PRIVATE_FIELD.setAccessible(true);
        // Act
        Object result = accessor.retrieve(sample);
        // Assert
        assertEquals("fallbackValue", result, "When the method handle fails, retrieve() should fall back to the field value.");
    }

    @Test
    void retrieve_FieldAccessorSucceeds_ReturnsFieldValue() {
        // Arrange
        Sample sample = new Sample("fieldValue", "ignored");
        Accessor accessor = Accessor.createFieldAccessor(PUBLIC_FIELD, "uniqueFieldSuccess");
        // Act
        Object result = accessor.retrieve(sample);
        // Assert
        assertEquals("fieldValue", result, "A field accessor should return the value of the field.");
    }

    @Test
    void retrieve_WithNullTarget_ReturnsNull() {
        // Arrange
        Accessor fieldAccessor = Accessor.createFieldAccessor(PUBLIC_FIELD, "uniqueFieldNullTarget");
        Accessor methodAccessor = Accessor.createMethodAccessor(PUBLIC_FIELD, "getPublicField", "uniqueMethodNullTarget");
        // Act & Assert – both accessors should return null when the target object is null.
        assertNull(fieldAccessor.retrieve(null), "Field accessor should return null when the target object is null.");
        assertNull(methodAccessor.retrieve(null), "Method accessor should return null when the target object is null.");
    }

    @Test
    void retrieve_FieldAccessor_Normal() {
        // Group: retrieve_FieldAccessor_Normal
        Sample sample = new Sample();
        Accessor accessor = Accessor.createFieldAccessor(PUBLIC_INT_FIELD, "uniqueFieldNormal");
        Object result = accessor.retrieve(sample);
        assertEquals(42, result, "Field accessor should return the value of the public int field.");
    }

    @Test
    void retrieve_MethodAccessor_Success() {
        // Group: retrieve_MethodAccessor_Success
        Sample sample = new Sample();
        Accessor accessor = Accessor.createMethodAccessor(// fallback (won't be used)
        DUMMY_FIELD, // method that succeeds
        "getString", "uniqueMethodSuccess");
        Object result = accessor.retrieve(sample);
        assertEquals("methodResult", result, "When the method handle succeeds, retrieve() must return the method's result.");
    }

    @Test
    void retrieve_MethodAccessor_FallbackToField() throws Exception {
        // Group: retrieve_MethodAccessor_FallbackToField
        Sample sample = new Sample();
        // Make the private fallback field accessible so that the fallback succeeds.
        PRIVATE_FALLBACK_FIELD.setAccessible(true);
        Accessor accessor = Accessor.createMethodAccessor(// fallback field containing 99
        PRIVATE_FALLBACK_FIELD, // method that always throws
        "throwsException", "uniqueMethodFallback");
        Object result = accessor.retrieve(sample);
        assertEquals(99, result, "When the method handle fails, retrieve() should fall back to the field value (99).");
    }

    @Test
    void retrieve_MethodAccessor_FallbackFieldFails() throws Exception {
        // Group: retrieve_MethodAccessor_FallbackFieldFails
        Sample sample = new Sample();
        // Ensure the fallback field is NOT accessible – the accessor must handle the IllegalAccessException.
        PRIVATE_FALLBACK_FIELD.setAccessible(false);
        Accessor accessor = Accessor.createMethodAccessor(// inaccessible fallback field
        PRIVATE_FALLBACK_FIELD, // method that throws
        "throwsException", "uniqueMethodFallbackFail");
        Object result = accessor.retrieve(sample);
        assertNull(result, "If both the method handle and the fallback field access fail, retrieve() must return null.");
    }

    @Test
    void retrieve_FieldAccessor_FieldAccessThrows() throws Exception {
        // Group: retrieve_FieldAccessor_FieldAccessThrows
        // Private field without making it accessible – field.get() will throw IllegalAccessException.
        PRIVATE_FALLBACK_FIELD.setAccessible(false);
        Sample sample = new Sample();
        Accessor accessor = Accessor.createFieldAccessor(PRIVATE_FALLBACK_FIELD, "uniquePrivateField");
        Object result = accessor.retrieve(sample);
        assertNull(result, "A field accessor on an inaccessible private field must return null.");
    }

    @Test
    void retrieve_FieldAccessor_NullTargetInstance() {
        // Group: retrieve_FieldAccessor_NullTargetInstance
        Accessor accessor = Accessor.createFieldAccessor(PUBLIC_INT_FIELD, "uniqueNullTarget");
        Object result = accessor.retrieve(null);
        assertNull(result, "A field accessor invoked with a null target should return null (caught NullPointerException).");
    }

    @Test
    void retrieve_StaticFieldAccessor() {
        // Group: retrieve_StaticFieldAccessor
        Accessor accessor = Accessor.createFieldAccessor(STATIC_STRING_FIELD, "uniqueStaticField");
        // static field does not need an instance
        Object result = accessor.retrieve(null);
        assertEquals("staticValue", result, "Static field accessor must return the static value even when the supplied object is null.");
    }

    @Test
    void retrieve_StaticMethodAccessor() {
        // Group: retrieve_StaticMethodAccessor
        Accessor accessor = Accessor.createMethodAccessor(// dummy fallback (won't be used)
        DUMMY_FIELD, // static method returning 12345L
        "staticLong", "uniqueStaticMethod");
        // static method can be invoked with null target
        Object result = accessor.retrieve(null);
        assertEquals(12345L, result, "Static method accessor must return the long value (autoboxed to Long).");
    }

    @Test
    void retrieve_MethodAccessor_ReturnsPrimitive() {
        // Group: retrieve_MethodAccessor_ReturnsPrimitive
        Sample sample = new Sample();
        Accessor accessor = Accessor.createMethodAccessor(// returns primitive int 7
        DUMMY_FIELD, // method
        "getInt", "uniquePrimitiveMethod");
        Object result = accessor.retrieve(sample);
        assertEquals(7, result, "Method accessor returning a primitive int should be autoboxed to Integer.");
    }

    @Test
    void retrieve_FieldAccessor_WrongTargetType() {
        // Group: retrieve_FieldAccessor_WrongTargetType
        Accessor accessor = Accessor.createFieldAccessor(PUBLIC_INT_FIELD, "uniqueWrongTarget");
        // Pass a String instead of a Sample – field.get() will throw IllegalArgumentException.
        Object result = accessor.retrieve("someString");
        assertNull(result, "When the target object type is incompatible, retrieve() must return null.");
    }

    @Test
    void retrieve_MethodAccessor_WrongTargetType_FallbackSuccess() throws Exception {
        // Group: retrieve_MethodAccessor_WrongTargetType_FallbackSuccess
        // Make the fallback field accessible so that the fallback succeeds.
        PRIVATE_FALLBACK_INT_FIELD.setAccessible(true);
        Accessor accessor = Accessor.createMethodAccessor(// fallback field containing 77
        PRIVATE_FALLBACK_INT_FIELD, // instance method returning 7
        "getInt", "uniqueWrongTargetFallback");
        // Pass a String – the method handle will throw IllegalArgumentException, fallback should succeed.
        Object result = accessor.retrieve("anotherString");
        assertEquals(77, result, "When the method handle fails due to wrong target type, retrieve() must fall back to the field value.");
    }

    @Test
    void retrieve_MethodAccessor_ThrowsError_FallbackSuccess() throws Exception {
        // Group: retrieve_MethodAccessor_ThrowsError_FallbackSuccess
        PRIVATE_ERROR_FALLBACK_FIELD.setAccessible(true);
        Sample sample = new Sample();
        Accessor accessor = Accessor.createMethodAccessor(// fallback field containing 55
        PRIVATE_ERROR_FALLBACK_FIELD, // method that throws AssertionError
        "errorMethod", "uniqueErrorFallback");
        Object result = accessor.retrieve(sample);
        assertEquals(55, result, "When the method handle throws an Error, retrieve() must fall back to the field value.");
    }

    @Test
    void retrieve_MethodAccessor_WrongMethodTypeException_FallbackSuccess() throws Exception {
        // Group: retrieve_MethodAccessor_WrongMethodTypeException_FallbackSuccess
        // The static fallback field is static, but we can access it via reflection.
        STATIC_LONG_FALLBACK_FIELD.setAccessible(true);
        Accessor accessor = Accessor.createMethodAccessor(// static fallback field with value 88
        STATIC_LONG_FALLBACK_FIELD, // static method with no parameters
        "staticLong", "uniqueWrongMethodType");
        // Pass a non‑null target object – MethodHandle.invoke will throw WrongMethodTypeException.
        Sample sample = new Sample();
        Object result = accessor.retrieve(sample);
        assertEquals(88L, result, "When a WrongMethodTypeException occurs, retrieve() must return the static fallback value.");
    }

    @Test
    void retrieve_MethodAccessor_ThrowsCheckedException_FallbackSuccess() throws Exception {
        // Group: retrieve_MethodAccessor_ThrowsCheckedException_FallbackSuccess
        PRIVATE_IO_FALLBACK_FIELD.setAccessible(true);
        Sample sample = new Sample();
        Accessor accessor = Accessor.createMethodAccessor(// fallback field containing 33
        PRIVATE_IO_FALLBACK_FIELD, // method that throws checked IOException
        "throwsIOException", "uniqueCheckedExceptionFallback");
        Object result = accessor.retrieve(sample);
        assertEquals(33, result, "When the method handle propagates a checked exception, retrieve() must fall back to the field value.");
    }
}
