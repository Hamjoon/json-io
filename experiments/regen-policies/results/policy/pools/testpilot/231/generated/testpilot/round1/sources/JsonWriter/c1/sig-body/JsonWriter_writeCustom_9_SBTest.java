package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonClassWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.StringWriter;
import java.io.Writer;
import java.io.IOException;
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
     * Subclass of {@link JsonWriter} that makes {@code writeCustom} publicly accessible
     * and overrides the helper methods that are not relevant for this test.
     */
    private static class TestableJsonWriter extends JsonWriter {
        TestableJsonWriter() {
            super(); // JsonWriter has a no‑arg constructor in the library
        }

        // expose the protected method for the test
        public boolean callWriteCustom(Class<?> clazz, Object o, boolean showType, Writer output) throws IOException {
            return super.writeCustom(clazz, o, showType, output);
        }

        // the test wants to treat every class as a custom‑written class
        @Override
        protected boolean isCustomWrittenClass(Class<?> clazz, Object o) {
            return true;
        }

        // we are not testing reference handling here
        @Override
        protected boolean writeOptionalReference(Object o) {
            return false;
        }

        // no‑op implementations for the remaining protected helpers
        @Override
        protected void writeId(int id) { }

        @Override
        protected void writeType(String typeName, Writer output) { }

        @Override
        protected void tabIn() { }

        @Override
        protected void tabOut() { }

        @Override
        protected void newLine() { }

        @Override
        protected int getId(Object o) { return 1; }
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
        }).when(customWriter).writePrimitiveForm(Mockito.any(), Mockito.any(Writer.class), Mockito.any(JsonWriter.class));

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
