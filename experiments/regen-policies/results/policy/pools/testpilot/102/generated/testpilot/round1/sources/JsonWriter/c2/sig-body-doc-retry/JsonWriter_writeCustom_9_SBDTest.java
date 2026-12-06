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
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Test for the protected {@code JsonWriter.writeCustom} method.
 */
public class JsonWriter_writeCustom_9_SBDTest {

    /**
     * Simple POJO used as the object to be written.
     */
    public static class Dummy {
        public String value = "test";
    }

    /**
     * Subclass of {@link JsonWriter} that makes the protected methods that are
     * not relevant for this test no‑ops, allowing us to focus on the custom‑writer
     * logic.
     */
    private static class TestJsonWriter extends JsonWriter {
        TestJsonWriter(OutputStream out, WriteOptions options) {
            super(out, options);
        }

        // No reference handling for this test
        @Override
        public boolean writeOptionalReference(Object o) { return false; }

        @Override
        public void writeId(int id) { /* no‑op */ }

        @Override
        public int getId(Object o) { return 1; }

        @Override
        public void tabIn() { /* no‑op */ }

        @Override
        public void tabOut() { /* no‑op */ }

        @Override
        public void newLine() { /* no‑op */ }

        @Override
        public void writeType(String typeName, Writer output) throws IOException {
            // simple type output – not used in this particular test because showType = false
            output.write("\"@type\":\"" + typeName + "\"");
        }
    }

    @Test
    public void testWriteCustom() throws Exception {
        // ----- arrange ---------------------------------------------------------
        Dummy dummy = new Dummy();

        // mock the JsonClassWriter that will be returned by WriteOptions
        JsonClassWriter<Object> mockWriter = Mockito.mock(JsonClassWriter.class);
        // primitive form is supported and the writer is *not* a JsonStringWriter
        Mockito.when(mockWriter.hasPrimitiveForm(Mockito.any(JsonWriter.class))).thenReturn(true);
        // when primitive form is written, output a known token
        Mockito.doAnswer(invocation -> {
            Writer out = invocation.getArgument(1);
            out.write("\"primitive-form\"");
            return null;
        }).when(mockWriter).writePrimitiveForm(Mockito.eq(dummy), Mockito.any(Writer.class), Mockito.any(JsonWriter.class));
        // type name (won’t be used because showType = false)
        Mockito.when(mockWriter.getTypeName(Mockito.eq(dummy))).thenReturn("DummyType");
        // write() should never be called in this branch; if it is, fail the test
        Mockito.doAnswer(invocation -> {
            fail("write() should not be called when primitive form is used");
            return null;
        }).when(mockWriter).write(Mockito.any(), Mockito.anyBoolean(), Mockito.any(Writer.class), Mockito.any(JsonWriter.class));

        // mock WriteOptions to return the mocked JsonClassWriter
        WriteOptions mockOptions = Mockito.mock(WriteOptions.class);
        Mockito.when(mockOptions.isNeverShowingType()).thenReturn(false);
        Mockito.when(mockOptions.getCustomWriter(Mockito.any(Class.class))).thenReturn(mockWriter);

        // ByteArrayOutputStream to capture the JSON output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // instantiate the test JsonWriter subclass
        TestJsonWriter writer = new TestJsonWriter(baos, mockOptions);
        // ensure the reference map is empty (no objects have been written yet)
        // the field is private; set it via reflection
        Method setObjsRef = JsonWriter.class.getDeclaredMethod("setObjsReferenced", Map.class);
        setObjsRef.setAccessible(true);
        setObjsRef.invoke(writer, new IdentityHashMap<>());

        // ----- act -------------------------------------------------------------
        // invoke the protected writeCustom method via reflection
        Method writeCustom = JsonWriter.class.getDeclaredMethod(
                "writeCustom", Class.class, Object.class, boolean.class, Writer.class);
        writeCustom.setAccessible(true);
        boolean result = (Boolean) writeCustom.invoke(
                writer,
                Dummy.class,
                dummy,
                false,
                new OutputStreamWriter(baos, StandardCharsets.UTF_8));

        // ----- assert ----------------------------------------------------------
        assertTrue("writeCustom should return true when a custom writer handles the object", result);
        String json = baos.toString(StandardCharsets.UTF_8.name());
        // The output should be exactly the primitive form we wrote in the mock
        assertEquals("\"primitive-form\"", json);
        // Verify that the mock writer's primitive method was indeed called
        Mockito.verify(mockWriter, Mockito.times(1))
                .writePrimitiveForm(Mockito.eq(dummy), Mockito.any(Writer.class), Mockito.eq(writer));
        // Ensure that write() was never called
        Mockito.verify(mockWriter, Mockito.never())
                .write(Mockito.any(), Mockito.anyBoolean(), Mockito.any(Writer.class), Mockito.any(JsonWriter.class));
    }
}
