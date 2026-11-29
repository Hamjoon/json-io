package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Field;
import java.util.HashMap;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the protected {@code JsonWriter#writeCustom(Class<?>,Object,boolean,Writer)} method.
 */
public class JsonWriter_writeCustom_9_SBDTest {

    /** Simple POJO used for the test. */
    public static class MyPojo {
        public String value = "test";
    }

    /**
     * Sub‑class of {@link JsonWriter} that exposes the protected {@code writeCustom} method
     * and provides no‑op implementations for the abstract/utility methods that are not
     * relevant to this test.
     */
    private static class TestJsonWriter extends JsonWriter {
        TestJsonWriter() {
            // JsonWriter does not have a no‑arg constructor; use the OutputStream one.
            super(new ByteArrayOutputStream());
        }

        /** Expose the protected method for the test. */
        public boolean callWriteCustom(Class<?> cls, Object o, boolean showType, Writer out) throws Exception {
            return super.writeCustom(cls, o, showType, out);
        }

        /** No‑op implementations – they are not exercised in this test scenario. */
        @Override
        public boolean writeOptionalReference(Object o) { return false; }

        @Override
        public void writeId(int id) { /* no‑op */ }

        @Override
        public void writeType(String typeName, Writer out) { /* no‑op */ }

        @Override
        public void tabIn() { /* no‑op */ }

        @Override
        public void tabOut() { /* no‑op */ }

        @Override
        public void newLine() { /* no‑op */ }

        @Override
        public int getId(Object o) { return 1; }
    }

    @Test
    public void testWriteCustom() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the writer under test and inject mocked dependencies
        // -----------------------------------------------------------------
        TestJsonWriter writer = new TestJsonWriter();

        // Mock WriteOptions – neverShowingType = false, custom writer = our mock
        WriteOptions mockOptions = mock(WriteOptions.class);
        when(mockOptions.isNeverShowingType()).thenReturn(false);

        // Mock JsonClassWriter – primitive form handling
        JsonClassWriter mockCustomWriter = mock(JsonClassWriter.class);
        when(mockCustomWriter.hasPrimitiveForm(writer)).thenReturn(true);
        // When primitive form is written, output the literal string "PRIMITIVE"
        doAnswer(invocation -> {
            Writer out = invocation.getArgument(1);
            out.write("\"PRIMITIVE\"");
            return null;
        }).when(mockCustomWriter).writePrimitiveForm(any(), any(Writer.class), any(JsonWriter.class));

        // The writer should be returned for MyPojo.class
        when(mockOptions.getCustomWriter(MyPojo.class)).thenReturn(mockCustomWriter);

        // Inject the mock WriteOptions into the JsonWriter instance via reflection
        Field optionsField = JsonWriter.class.getDeclaredField("writeOptions");
        optionsField.setAccessible(true);
        optionsField.set(writer, mockOptions);

        // Ensure the reference map is empty (no objects have been referenced yet)
        Field refField = JsonWriter.class.getDeclaredField("objsReferenced");
        refField.setAccessible(true);
        refField.set(writer, new HashMap<>());

        // -----------------------------------------------------------------
        // Act – invoke the protected method via the public wrapper
        // -----------------------------------------------------------------
        MyPojo pojo = new MyPojo();
        StringWriter out = new StringWriter();
        boolean result = writer.callWriteCustom(MyPojo.class, pojo, false, out);

        // -----------------------------------------------------------------
        // Assert – verify behaviour
        // -----------------------------------------------------------------
        // The method should report that it handled the value
        assertTrue("writeCustom should return true when a custom writer handles the value", result);
        // The output should be exactly the primitive form we wrote in the mock
        assertEquals("\"PRIMITIVE\"", out.toString());

        // Verify that the custom writer's primitive method was invoked once
        verify(mockCustomWriter, times(1)).writePrimitiveForm(eq(pojo), any(Writer.class), eq(writer));
        // No call to the full‑object writer should have been made
        verify(mockCustomWriter, never()).write(any(), anyBoolean(), any(Writer.class), any(JsonWriter.class));
    }
}
