package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonWriter_writeArrayElementIfMatching_Test {

    private static final ByteArrayOutputStream DUMMY_OUT = new ByteArrayOutputStream();

    private TestJsonWriter writer;

    private Writer stringWriter;

    /**
     * Concrete subclass that records calls to the protected {@code writeCustom} method.
     */
    private static class TestJsonWriter extends JsonWriter {

        boolean writeCustomCalled = false;

        Class<?> passedClass;

        Object passedObject;

        boolean passedShowType;

        Writer passedWriter;

        /**
         * Value that {@code writeCustom} will return when not throwing.
         */
        boolean stubReturn = true;

        /**
         * Optional exception that {@code writeCustom} will throw.
         */
        IOException stubException = null;

        TestJsonWriter() {
            super(DUMMY_OUT);
        }

        @Override
        protected boolean writeCustom(Class<?> clazz, Object o, boolean showType, Writer output) throws IOException {
            writeCustomCalled = true;
            passedClass = clazz;
            passedObject = o;
            passedShowType = showType;
            passedWriter = output;
            if (stubException != null) {
                throw stubException;
            }
            return stubReturn;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        writer = new TestJsonWriter();
        stringWriter = new StringWriter();
    }

    @Test
    void returnsFalseWhenObjectNotAssignable() {
        // GIVEN
        // Number is NOT assignable from String
        Class<?> component = Number.class;
        Object value = "not-a-number";
        boolean showType = false;
        // WHEN
        boolean result = writer.writeArrayElementIfMatching(component, value, showType, stringWriter);
        // THEN
        assertFalse(result, "Method should return false when the object class is not assignable");
        assertFalse(writer.writeCustomCalled, "writeCustom must not be invoked for non‑assignable objects");
    }

    @Test
    void delegatesToWriteCustomWhenAssignable_andReturnsItsResult() {
        // GIVEN
        // Number is assignable from Integer
        Class<?> component = Number.class;
        Object value = Integer.valueOf(42);
        boolean showType = true;
        // make writeCustom return false for this test
        writer.stubReturn = false;
        // WHEN
        boolean result = writer.writeArrayElementIfMatching(component, value, showType, stringWriter);
        // THEN
        assertFalse(result, "Result must be whatever writeCustom returns");
        assertTrue(writer.writeCustomCalled, "writeCustom should be invoked for assignable objects");
        assertEquals(component, writer.passedClass, "Component class passed to writeCustom must match");
        assertEquals(value, writer.passedObject, "Object passed to writeCustom must match");
        assertEquals(showType, writer.passedShowType, "showType flag must be passed unchanged");
        assertSame(stringWriter, writer.passedWriter, "Writer instance must be passed through");
    }

    @Test
    void wrapsIOExceptionInJsonIoException() {
        // GIVEN
        Class<?> component = Number.class;
        Object value = Integer.valueOf(1);
        writer.stubException = new IOException("simulated IO failure");
        // WHEN / THEN
        JsonIoException ex = assertThrows(JsonIoException.class, () -> writer.writeArrayElementIfMatching(component, value, false, stringWriter));
        assertTrue(ex.getMessage().contains("Unable to write custom formatted object as array element"), "Exception message should contain the expected text");
        assertSame(writer.stubException, ex.getCause(), "Original IOException must be set as the cause JsonWriter_writeArrayElementIfMatching_TestJsonIoException");
    }

    @ParameterizedTest(name = "assignable={0}, stubReturn={1} => expected={2}")
    @CsvSource({ // componentClass, stubReturn, expectedResult, showType
    "java.lang.Number.class, true, true, false", "java.lang.Number.class, false, false, true" })
    void delegatesToWriteCustomWhenAssignable_andPropagatesResult(String componentClassName, boolean stubReturn, boolean expectedResult, boolean showType) throws ClassNotFoundException {
        // The CSV supplies class names with a trailing ".class" (e.g. "java.lang.Number.class").
        // Strip that suffix so that Class.forName receives a valid binary name.
        String cleanClassName = componentClassName.replaceAll("\\.class$", "");
        // GIVEN
        Class<?> component = Class.forName(cleanClassName);
        Object value = component == Double.class ? Double.valueOf(3.14) : Integer.valueOf(42);
        writer.stubReturn = stubReturn;
        // WHEN
        boolean result = writer.writeArrayElementIfMatching(component, value, showType, stringWriter);
        // THEN
        assertEquals(expectedResult, result, "Result must match the value returned by writeCustom");
        assertTrue(writer.writeCustomCalled, "writeCustom should be invoked for assignable objects");
        assertEquals(component, writer.passedClass, "Component class passed to writeCustom must match");
        assertEquals(value, writer.passedObject, "Object passed to writeCustom must match");
        assertEquals(showType, writer.passedShowType, "showType flag must be passed unchanged");
        assertSame(stringWriter, writer.passedWriter, "Writer instance must be passed through");
    }

    @Test
    void nullObjectPropagatesNullPointerException() {
        // GIVEN
        Class<?> component = Object.class;
        // will cause o.getClass() to NPE
        Object value = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> writer.writeArrayElementIfMatching(component, value, false, stringWriter));
    }

    @Test
    void nullArrayComponentClassPropagatesNullPointerException() {
        // GIVEN
        // will cause NPE in isAssignableFrom
        Class<?> component = null;
        Object value = Integer.valueOf(5);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> writer.writeArrayElementIfMatching(component, value, false, stringWriter));
    }
}
