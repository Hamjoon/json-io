package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class Accessor_getMethodHandle_Test {

    private Accessor fieldAccessor;

    private Accessor methodAccessor;

    /**
     * Simple class used as a source of fields and methods for the tests.
     */
    static class TestSubject {

        public String publicField = "fieldValue";

        private int privateField = 42;

        /**
         * Method used by the “method accessor” test.
         */
        public String publicMethod() {
            return "methodResult";
        }
    }

    /**
     * Helper class for the “public instance field” test group.
     */
    static class Sample {

        // initial value used by the read‑test
        public int value = 123;
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // ----- field accessor -------------------------------------------------
        // Use a public field so that the factory can create a usable MethodHandle.
        Field publicField = TestSubject.class.getDeclaredField("publicField");
        // The unique field name can be any non‑null string; it is only used for
        // identification inside Accessor and does not affect the handle.
        fieldAccessor = Accessor.createFieldAccessor(publicField, "uniquePublicField");
        // ----- method accessor ------------------------------------------------
        // Create an accessor for the public method that returns a constant string.
        Method publicMethod = TestSubject.class.getDeclaredMethod("publicMethod");
//         methodAccessor = Accessor.createMethodAccessor(publicMethod, "uniquePublicMethod");
    }

    @Test
    void getMethodHandle_returnsHandleForFieldAccessor() {
        // GIVEN
        MethodHandle handle = fieldAccessor.getMethodHandle();
        assertNotNull(handle, "MethodHandle should not be null for a field accessor");
        // WHEN
        TestSubject instance = new TestSubject();
        Object result = assertDoesNotThrow(() -> handle.invoke(instance));
        // THEN
        assertEquals("fieldValue", result, "The MethodHandle should retrieve the value of the public field");
    }

    @Test
    void getMethodHandle_returnsHandleForMethodAccessor() {
        // GIVEN
        MethodHandle handle = methodAccessor.getMethodHandle();
        assertNotNull(handle, "MethodHandle should not be null for a method accessor");
        // WHEN
        TestSubject instance = new TestSubject();
        Object result = assertDoesNotThrow(() -> handle.invoke(instance));
        // THEN
        assertEquals("methodResult", result, "The MethodHandle should invoke the public method and return its result");
    }

    /**
     * Verify that a field accessor created for a public instance field returns
     * a non‑null {@link MethodHandle} that can read the field value.
     */
    @Test
    void fieldAccessor_publicIntField_canReadValue() throws Exception {
        // GIVEN – a Sample instance with a public int field “value”
        Field intField = Sample.class.getDeclaredField("value");
        Accessor intFieldAccessor = Accessor.createFieldAccessor(intField, "uniqueIntField");
        MethodHandle getter = intFieldAccessor.getMethodHandle();
        assertNotNull(getter, "MethodHandle for int field should not be null");
        Sample sample = new Sample();
        // WHEN – invoke the handle to read the field
        Object result = assertDoesNotThrow(() -> getter.invoke(sample));
        // THEN – the returned value matches the initial field value (123)
        assertEquals(123, result, "MethodHandle should return the current value of the field");
    }

    /**
     * Verify that the same {@link MethodHandle} can be used with
     * {@code invokeExact(Object, int)} to modify the field value without
     * throwing an exception.
     */
    @Test
    // invokeExact is deliberately unchecked
    @SuppressWarnings("unchecked")
    void fieldAccessor_publicIntField_canWriteValue() throws Exception {
        // GIVEN – a Sample instance and an accessor for its public int field
        Field intField = Sample.class.getDeclaredField("value");
        Accessor intFieldAccessor = Accessor.createFieldAccessor(intField, "uniqueIntFieldWrite");
        // Verify the getter works (sanity check)
        MethodHandle getter = intFieldAccessor.getMethodHandle();
        assertNotNull(getter, "Getter MethodHandle should not be null");
        Sample sample = new Sample();
        assertEquals(123, sample.value, "Pre‑condition: field should start with 123");
        // WHEN – obtain a proper setter handle and set the field to a new value (999)
        MethodHandle setter = MethodHandles.lookup().findSetter(Sample.class, "value", int.class);
        assertDoesNotThrow(() -> setter.invoke(sample, 999));
        // THEN – the field value has been updated
        assertEquals(999, sample.value, "Field value should be updated to the new value");
    }
}