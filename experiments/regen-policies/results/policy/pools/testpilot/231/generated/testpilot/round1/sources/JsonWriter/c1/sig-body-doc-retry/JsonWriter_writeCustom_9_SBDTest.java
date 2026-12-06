package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonClassWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Field;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Test for the protected {@code JsonWriter#writeCustom(Class<?>, Object, boolean, Writer)} method.
 */
public class JsonWriter_writeCustom_9_SBDTest {

    /** Simple POJO used for the custom‑writer test. */
    public static class MyClass {
        // no fields needed
    }

    /**
     * Subclass of {@link JsonWriter} that makes the protected {@code writeCustom} method
     * accessible and overrides a few protected helpers so the test can control the flow.
     */
    private static class TestJsonWriter extends JsonWriter {
        TestJsonWriter() {
            // JsonWriter does not have a no‑arg constructor in this version.
            // Use the constructor that takes an OutputStream; the WriteOptions will be
            // injected later via reflection.
            super(new ByteArrayOutputStream());
        }

        /** Expose the protected method for the test. */
        public boolean callWriteCustom(Class<?> clazz, Object o, boolean showType, Writer output) throws Exception {
            return super.writeCustom(clazz, o, showType, output);
        }

        /** Force the writer to treat every object as having a custom writer. */
        @Override
        protected boolean isCustomWrittenClass(Class<?> clazz, Object o) {
            return true;
        }

        /** Never treat the object as a reference – simplifies the test. */
        @Override
        protected boolean writeOptionalReference(Object o) {
            return false;
        }

        /** No‑op implementations for methods that would otherwise write JSON syntax. */
        @Override
        public void writeId(int id) { /* no‑op */ }

        @Override
        public void writeType(String typeName, Writer output) { /* no‑op */ }

        @Override
        public void tabIn() { /* no‑op */ }

        @Override
        public void tabOut() { /* no‑op */ }

        @Override
        public void newLine() { /* no‑op */ }
    }

    @Test
    public void testWriteCustom() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a dummy object to be written.
        MyClass myObj = new MyClass();

        // Mock the JsonClassWriter that will be returned by WriteOptions.
        JsonClassWriter mockWriter = Mockito.mock(JsonClassWriter.class);
        // Primitive form is available.
        Mockito.when(mockWriter.hasPrimitiveForm(Mockito.any(JsonWriter.class))).thenReturn(true);
        // When the primitive form is written, output a known JSON fragment.
        Mockito.doAnswer(invocation -> {
            Writer out = invocation.getArgument(1);
            out.write("\"primitive-value\"");
            return null;
        }).when(mockWriter).writePrimitiveForm(Mockito.eq(myObj), Mockito.any(Writer.class), Mockito.any(JsonWriter.class));

        // Mock WriteOptions to return our mockWriter for any class.
        WriteOptions mockOptions = Mockito.mock(WriteOptions.class);
        Mockito.when(mockOptions.getCustomWriter(Mockito.any(Class.class))).thenReturn(mockWriter);
        Mockito.when(mockOptions.isNeverShowingType()).thenReturn(false);

        // Instantiate the test writer and inject the mocked WriteOptions.
        TestJsonWriter writer = new TestJsonWriter();

        // Use reflection to set the private/protected fields that JsonWriter relies on.
        // 1. writeOptions
        Field optsField = JsonWriter.class.getDeclaredField("writeOptions");
        optsField.setAccessible(true);
        optsField.set(writer, mockOptions);

        // 2. objsReferenced – an empty map (no objects are considered referenced).
        Field refField = JsonWriter.class.getDeclaredField("objsReferenced");
        refField.setAccessible(true);
        Map<Object, Integer> emptyRefs = new IdentityHashMap<>();
        refField.set(writer, emptyRefs);

        // Prepare a StringWriter to capture the JSON output.
        StringWriter output = new StringWriter();

        // ----- Act -----------------------------------------------------------
        boolean result = writer.callWriteCustom(MyClass.class, myObj, false, output);

        // ----- Assert --------------------------------------------------------
        // The method should report that it handled the object.
        assertTrue("writeCustom should return true when custom writer handles the object", result);

        // The output should contain exactly the primitive fragment we wrote.
        assertEquals("\"primitive-value\"", output.toString());

        // Verify that the mock writer's primitive method was invoked once.
        Mockito.verify(mockWriter, Mockito.times(1))
                .writePrimitiveForm(Mockito.eq(myObj), Mockito.any(Writer.class), Mockito.eq(writer));
        // No call to the full‑object writer should have been made.
        Mockito.verify(mockWriter, Mockito.never())
                .write(Mockito.any(), Mockito.anyBoolean(), Mockito.any(Writer.class), Mockito.any(JsonWriter.class));
    }
}
