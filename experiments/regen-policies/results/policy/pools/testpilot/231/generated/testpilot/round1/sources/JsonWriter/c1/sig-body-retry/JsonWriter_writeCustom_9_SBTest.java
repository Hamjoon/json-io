package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Field;
import java.util.IdentityHashMap;

/**
 * Tests the protected {@code JsonWriter#writeCustom(Class<?>,Object,boolean,Writer)} method.
 */
public class JsonWriter_writeCustom_9_SBTest {

    /** Simple POJO used as the value to be written. */
    static class Dummy {
        // no fields needed
    }

    /**
     * Minimal stub of the {@code JsonClassWriter} interface that exists in the
     * json‑io library.  It is defined here only to make the test compile when the
     * real interface is not present on the class‑path used by the kata runner.
     */
    interface JsonClassWriter {
        boolean hasPrimitiveForm(JsonWriter writer);
        void writePrimitiveForm(Object o, Writer output, JsonWriter writer) throws IOException;
        void write(Object o, Writer output, JsonWriter writer, WriteOptions options) throws IOException;
    }

    /**
     * Subclass of {@link JsonWriter} that makes {@code writeCustom} publicly
     * accessible and overrides the helper methods that are not relevant for this
     * test.
     */
    private static class TestableJsonWriter extends JsonWriter {
        TestableJsonWriter() {
            // JsonWriter does not have a no‑arg constructor; give it a dummy stream.
            super(new ByteArrayOutputStream());
        }

        // expose the protected method for the test
        public boolean callWriteCustom(Class<?> clazz, Object o, boolean showType, Writer output) throws IOException {
            return super.writeCustom(clazz, o, showType, output);
        }

        // the test wants to treat every class as a custom‑written class
        @Override
        public boolean isCustomWrittenClass(Class<?> clazz, Object o) {
            return true;
        }

        // we are not testing reference handling here
        @Override
        public boolean writeOptionalReference(Object o) {
            return false;
        }

        // no‑op implementations for the remaining helpers (make them public to match the
        // visibility in the actual JsonWriter implementation)
        @Override
        public void writeId(int id) { }

        @Override
        public void writeType(String typeName, Writer output) { }

        @Override
        public void tabIn() { }

        @Override
        public void tabOut() { }

        @Override
        public void newLine() { }

        @Override
        public int getId(Object o) { return 1; }
    }

    @Test
    public void testWriteCustom() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock WriteOptions that JsonWriter will use
        WriteOptions writeOptions = Mockito.mock(WriteOptions.class);
        Mockito.when(writeOptions.isNeverShowingType()).thenReturn(false);

        // mock JsonClassWriter that claims to have a primitive form
        JsonClassWriter customWriter = Mockito.mock(JsonClassWriter.class);
        Mockito.when(customWriter.hasPrimitiveForm(Mockito.any(JsonWriter.class))).thenReturn(true);
        // when the primitive form is written, output a known string
        Mockito.doAnswer(invocation -> {
            Writer out = invocation.getArgument(1);
            out.write("\"primitive\"");
            return null;
        }).when(customWriter).writePrimitiveForm(Mockito.any(), Mockito.any(Writer.class), Mockito.same(Mockito.any(JsonWriter.class)));

        // make the WriteOptions return our custom writer for any class
        Mockito.when(writeOptions.getCustomWriter(Mockito.any(Class.class))).thenReturn(customWriter);

        // create the testable writer and inject the mocked WriteOptions
        TestableJsonWriter writer = new TestableJsonWriter();

        // use reflection to set the private fields inside JsonWriter
        Field optsField = JsonWriter.class.getDeclaredField("writeOptions");
        optsField.setAccessible(true);
        optsField.set(writer, writeOptions);

        // ensure the reference‑tracking map is empty (no objects are considered referenced)
        Field refsField = JsonWriter.class.getDeclaredField("objsReferenced");
        refsField.setAccessible(true);
        refsField.set(writer, new IdentityHashMap<>());

        StringWriter output = new StringWriter();

        // ----- act -----------------------------------------------------------
        boolean result = writer.callWriteCustom(Dummy.class, new Dummy(), false, output);

        // ----- assert --------------------------------------------------------
        assertTrue("writeCustom should return true when a primitive form is written", result);
        assertEquals("The output should contain only the primitive representation",
                "\"primitive\"", output.toString());

        // verify that the primitive‑form method was indeed invoked
        Mockito.verify(customWriter, Mockito.times(1))
                .writePrimitiveForm(Mockito.any(), Mockito.any(Writer.class), Mockito.same(writer));
    }
}
