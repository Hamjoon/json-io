package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;

/**
 * Tests the protected {@code JsonWriter#writeCustom(Class<?>,Object,boolean,Writer)} method.
 */
public class JsonWriter_writeCustom_9_SBDTest {

    /** Simple POJO used for the test. */
    static class MyObj { }

    /**
     * Subclass of {@link JsonWriter} that makes {@code writeCustom} public and overrides
     * the helper methods that would otherwise require complex internal state.
     */
    static class TestableJsonWriter extends JsonWriter {
        TestableJsonWriter(OutputStream out, WriteOptions options) {
            super(out, options);
        }

        /** Expose the protected method for the test. */
        public boolean callWriteCustom(Class<?> clazz, Object o, boolean showType, Writer output) throws IOException {
            return super.writeCustom(clazz, o, showType, output);
        }

        /** Force the writer to think the class has a custom writer. */
        @Override
        protected boolean isCustomWrittenClass(Class<?> clazz, Object o) {
            return true;
        }

        /** Disable reference handling for the test. */
        @Override
        protected boolean writeOptionalReference(Object o) {
            return false;
        }

        /** No objects are considered referenced. */
        @Override
        protected boolean isReferenced(Object o) {
            return false;
        }

        /** Stub implementations for methods used only when a reference is written. */
        @Override
        protected void writeId(int id) { /* no‑op */ }

        @Override
        protected int getId(Object o) { return 0; }

        @Override
        protected void writeType(String typeName, Writer output) throws IOException {
            // Simple type output – the test does not rely on this for the primitive path.
            output.write("\"@type\":\"" + typeName + "\"");
        }

        @Override
        public void newLine() throws IOException {
            // Suppress new‑lines to keep output predictable.
        }

        @Override
        public void tabIn() { /* no‑op */ }

        @Override
        public void tabOut() { /* no‑op */ }
    }

    @Test
    public void testWriteCustom() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – mock the WriteOptions and the JsonClassWriter that will be
        // returned for our test class.
        // --------------------------------------------------------------------
        WriteOptions mockOptions = Mockito.mock(WriteOptions.class);
        JsonClassWriter mockWriter = Mockito.mock(JsonClassWriter.class);

        // The writer claims it can write a primitive form.
        Mockito.when(mockWriter.hasPrimitiveForm(Mockito.any(JsonWriter.class))).thenReturn(true);
        // When asked for the type name, return a predictable value.
        Mockito.when(mockWriter.getTypeName(Mockito.any())).thenReturn("MyObj");
        // Primitive form simply writes the literal string "primitive".
        Mockito.doAnswer(invocation -> {
            Writer out = invocation.getArgument(1);
            out.write("\"primitive\"");
            return null;
        }).when(mockWriter).writePrimitiveForm(Mockito.any(), Mockito.any(Writer.class), Mockito.any(JsonWriter.class));
        // The full‑object write method (not used in this test because we take the
        // primitive path) can be a no‑op.
        Mockito.doNothing().when(mockWriter).write(Mockito.any(), Mockito.anyBoolean(),
                Mockito.any(Writer.class), Mockito.any(JsonWriter.class));

        // Configure the WriteOptions mock.
        Mockito.when(mockOptions.isNeverShowingType()).thenReturn(false);
        Mockito.when(mockOptions.getCustomWriter(Mockito.any(Class.class))).thenReturn(mockWriter);

        // --------------------------------------------------------------------
        // Act – invoke the method under test.
        // --------------------------------------------------------------------
        StringWriter out = new StringWriter();
        OutputStream dummyOut = new ByteArrayOutputStream(); // required by JsonWriter constructor
        TestableJsonWriter writer = new TestableJsonWriter(dummyOut, mockOptions);
        MyObj obj = new MyObj();

        boolean result = writer.callWriteCustom(MyObj.class, obj, false, out);

        // --------------------------------------------------------------------
        // Assert – verify that the method behaved as expected.
        // --------------------------------------------------------------------
        assertTrue("writeCustom should report that it handled the object", result);
        assertEquals("The primitive form should be written directly",
                "\"primitive\"", out.toString());

        // Verify that the primitive‑form method was indeed called and that the full‑object write method was *not* called.
        Mockito.verify(mockWriter, Mockito.times(1))
                .writePrimitiveForm(Mockito.eq(obj), Mockito.eq(out), Mockito.eq(writer));
        Mockito.verify(mockWriter, Mockito.never())
                .write(Mockito.any(), Mockito.anyBoolean(), Mockito.any(Writer.class), Mockito.any(JsonWriter.class));
    }
}
