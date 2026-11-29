package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonClassWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests the protected {@code JsonWriter.writeCustom} method.
 */
public class JsonWriter_writeCustom_9_SBTest {

    /** Simple POJO used for the test. */
    public static class Dummy { }

    /**
     * Subclass of {@link JsonWriter} that exposes the protected {@code writeCustom}
     * method and provides no‑op implementations for the other protected helpers.
     */
    private static class TestJsonWriter extends JsonWriter {
        TestJsonWriter(WriteOptions options) {
            // JsonWriter does not have a constructor that takes only WriteOptions.
            // Use the (Writer, WriteOptions) constructor with a dummy writer.
            super(new StringWriter(), options);
        }

        /** Expose the protected method for the test. */
        public boolean callWriteCustom(Class<?> arrayComponentClass,
                                       Object o,
                                       boolean showType,
                                       Writer output) throws IOException {
            return super.writeCustom(arrayComponentClass, o, showType, output);
        }

        /** No reference handling for the test – always return false. */
        @Override
        public boolean writeOptionalReference(Object o) throws IOException {
            return false;
        }

        /** Dummy id – not used because we never claim a reference. */
        @Override
        public int getId(Object o) {
            return 42;
        }

        /** No‑op – we do not need actual formatting for the test. */
        @Override
        public void writeId(int id) throws IOException { }

        /** Write a simple $type field – the exact format is not important for the test. */
        @Override
        public void writeType(String className, Writer output) throws IOException {
            output.write("\"$type\":\"" + className + "\"");
        }

        /** No‑op indentation helpers. */
        @Override
        public void tabIn() { }

        @Override
        public void tabOut() { }

        @Override
        public void newLine() { }
    }

    @Test
    public void testWriteCustom() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – mock WriteOptions and a custom JsonClassWriter
        // -----------------------------------------------------------------
        WriteOptions mockOptions = mock(WriteOptions.class);
        JsonClassWriter mockWriter = mock(JsonClassWriter.class);

        // The JsonWriter will ask the options for a custom writer for Dummy.class
        when(mockOptions.getCustomWriter(Dummy.class)).thenReturn(mockWriter);
        // Never suppress type information
        when(mockOptions.isNeverShowingType()).thenReturn(false);

        // The custom writer will first claim to have a primitive form, then not.
        when(mockWriter.hasPrimitiveForm(any(JsonWriter.class)))
                .thenReturn(true)   // first call – primitive form path
                .thenReturn(false); // second call – object form path

        // Primitive form writes a simple token so we can recognise it.
        doAnswer(invocation -> {
            Writer w = invocation.getArgument(1);
            w.write("PRIMITIVE");
            return null;
        }).when(mockWriter).writePrimitiveForm(any(), any(Writer.class), any(JsonWriter.class));

        // Object form writes a dummy field.
        doAnswer(invocation -> {
            Writer w = invocation.getArgument(2);
            w.write("\"field\":123");
            return null;
        }).when(mockWriter).write(any(), anyBoolean(), any(Writer.class), any(JsonWriter.class));

        // -----------------------------------------------------------------
        // Act – first call: primitive form (showType = false)
        // -----------------------------------------------------------------
        TestJsonWriter jsonWriter = new TestJsonWriter(mockOptions);
        StringWriter out1 = new StringWriter();
        Dummy dummy = new Dummy();

        boolean result1 = jsonWriter.callWriteCustom(null, dummy, false, out1);

        // -----------------------------------------------------------------
        // Assert – primitive path
        // -----------------------------------------------------------------
        assertTrue("writeCustom should return true when a custom writer is used", result1);
        assertEquals("PRIMITIVE", out1.toString());
        verify(mockWriter, times(1)).writePrimitiveForm(eq(dummy), any(Writer.class), eq(jsonWriter));
        verify(mockWriter, never()).write(eq(dummy), anyBoolean(), any(Writer.class), eq(jsonWriter));

        // -----------------------------------------------------------------
        // Act – second call: object form (showType = true)
        // -----------------------------------------------------------------
        StringWriter out2 = new StringWriter();
        boolean result2 = jsonWriter.callWriteCustom(null, dummy, true, out2);

        // -----------------------------------------------------------------
        // Assert – object path
        // -----------------------------------------------------------------
        assertTrue(result2);
        String output = out2.toString();

        // The output should start with '{' and end with '}' because the writer
        // falls back to the object‑form handling.
        assertTrue("Output should start with '{'", output.startsWith("{"));
        assertTrue("Output should end with '}'", output.endsWith("}"));

        // The type field should be present because showType == true.
        assertTrue("Output should contain the $type field",
                output.contains("\"$type\":\"com.cedarsoftware.io.JsonWriter_writeCustom_9_SBTest$Dummy\""));

        // The custom writer's write method should have been invoked with showType true.
        verify(mockWriter, times(1)).write(eq(dummy), eq(true), any(Writer.class), eq(jsonWriter));

        // No further primitive‑form calls.
        verify(mockWriter, times(1)).writePrimitiveForm(any(), any(Writer.class), any(JsonWriter.class));
    }
}
