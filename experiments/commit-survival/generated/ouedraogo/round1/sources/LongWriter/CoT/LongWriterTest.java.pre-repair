package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class LongWriterTest {

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    /**
     * Helper to create a mock WriterContext whose WriteOptions returns the supplied flag.
     */
    private WriterContext mockContext(boolean writeLongsAsStrings) {
        WriteOptions options = Mockito.mock(WriteOptions.class);
        Mockito.when(options.isWriteLongsAsStrings()).thenReturn(writeLongsAsStrings);

        WriterContext context = Mockito.mock(WriterContext.class);
        Mockito.when(context.getWriteOptions()).thenReturn(options);
        return context;
    }

    /**
     * Basic test – writeLongsAsStrings = true, value 123L.
     */
    @Test
    public void testWritePrimitiveForm_AsString() throws IOException {
        LongWriter writer = new LongWriter();
        Writer output = new StringWriter();
        WriterContext ctx = mockContext(true); // request string output

        writer.writePrimitiveForm(123L, output, ctx);
        assertEquals("\"123\"", output.toString());
    }

    /**
     * Basic test – writeLongsAsStrings = false, value 123L.
     */
    @Test
    public void testWritePrimitiveForm_AsNumber() throws IOException {
        LongWriter writer = new LongWriter();
        Writer output = new StringWriter();
        WriterContext ctx = mockContext(false); // request numeric output

        writer.writePrimitiveForm(123L, output, ctx);
        assertEquals("123", output.toString());
    }

    /**
     * Edge case – Long.MAX_VALUE with string option.
     */
    @Test
    public void testWritePrimitiveForm_MaxValue_AsString() throws IOException {
        LongWriter writer = new LongWriter();
        Writer output = new StringWriter();
        WriterContext ctx = mockContext(true);

        writer.writePrimitiveForm(Long.MAX_VALUE, output, ctx);
        assertEquals("\"" + Long.MAX_VALUE + "\"", output.toString());
    }

    /**
     * Edge case – Long.MIN_VALUE with numeric option.
     */
    @Test
    public void testWritePrimitiveForm_MinValue_AsNumber() throws IOException {
        LongWriter writer = new LongWriter();
        Writer output = new StringWriter();
        WriterContext ctx = mockContext(false);

        writer.writePrimitiveForm(Long.MIN_VALUE, output, ctx);
        assertEquals(Long.toString(Long.MIN_VALUE), output.toString());
    }

    /**
     * Null value should result in a NullPointerException (the cast (long) o fails).
     */
    @Test
    public void testWritePrimitiveForm_NullValue() throws IOException {
        LongWriter writer = new LongWriter();
        Writer output = new StringWriter();
        WriterContext ctx = mockContext(false);

        thrown.expect(NullPointerException.class);
        writer.writePrimitiveForm(null, output, ctx);
    }

    /**
     * Passing a non‑Long object (e.g., Integer) should cause a ClassCastException.
     */
    @Test
    public void testWritePrimitiveForm_WrongType() throws IOException {
        LongWriter writer = new LongWriter();
        Writer output = new StringWriter();
        WriterContext ctx = mockContext(false);

        thrown.expect(ClassCastException.class);
        writer.writePrimitiveForm(Integer.valueOf(10), output, ctx);
    }

    /**
     * If the underlying Writer throws an IOException, the exception must propagate.
     */
    @Test
    public void testWritePrimitiveForm_IOExceptionPropagated() throws IOException {
        LongWriter writer = new LongWriter();

        // Writer that always throws IOException on write
        Writer faultyWriter = new Writer() {
            @Override public void write(char[] cbuf, int off, int len) throws IOException {
                throw new IOException("forced failure");
            }
            @Override public void flush() throws IOException {}
            @Override public void close() throws IOException {}
        };

        WriterContext ctx = mockContext(false);

        thrown.expect(IOException.class);
        thrown.expectMessage("forced failure");
        writer.writePrimitiveForm(42L, faultyWriter, ctx);
    }

    /**
     * Verify that the writer does not add extra whitespace or characters.
     */
    @Test
    public void testWritePrimitiveForm_NoExtraCharacters() throws IOException {
        LongWriter writer = new LongWriter();
        StringWriter output = new StringWriter();
        WriterContext ctx = mockContext(false);

        writer.writePrimitiveForm(0L, output, ctx);
        assertEquals("0", output.toString());
        assertEquals(1, output.toString().length());
    }
}
