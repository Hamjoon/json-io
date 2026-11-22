package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit tests for {@link LongWriter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Typical usage when {@code WriteOptions.isWriteLongsAsStrings()} is {@code true}</li>
 *   <li>Typical usage when the option is {@code false}</li>
 *   <li>Edge cases: {@code null} argument, wrong argument type</li>
 *   <li>Exception propagation when the underlying {@link Writer} throws {@link IOException}</li>
 * </ul>
 *
 * The tests use real instances of {@link LongWriter} and {@link StringWriter} for normal
 * operation and a lightweight custom {@link Writer} implementation to trigger an
 * {@link IOException}.  Mockito is used only to provide a minimal {@link WriterContext}
 * and {@link WriteOptions} because concrete implementations are not part of the
 * supplied source code.
 */
public class LongWriterTest {

    /**
     * Helper to create a {@link WriterContext} mock that returns a {@link WriteOptions}
     * mock with the desired {@code writeLongsAsStrings} setting.
     */
    private WriterContext mockContext(boolean writeLongsAsStrings) {
        WriterContext ctx = Mockito.mock(WriterContext.class);
        WriteOptions opts = Mockito.mock(WriteOptions.class);
        Mockito.when(ctx.getWriteOptions()).thenReturn(opts);
        Mockito.when(opts.isWriteLongsAsStrings()).thenReturn(writeLongsAsStrings);
        // The other methods of WriterContext are not used by LongWriter,
        // so they can remain default (returning null / doing nothing).
        return ctx;
    }

    @Test
    public void writePrimitiveForm_WritesLongAsQuotedString_WhenOptionIsTrue() throws IOException {
        LongWriter writer = new LongWriter();
        StringWriter out = new StringWriter();
        WriterContext ctx = mockContext(true); // option = true

        writer.writePrimitiveForm(123456789L, out, ctx);

        assertThat(out.toString(), is("\"123456789\""));
    }

    @Test
    public void writePrimitiveForm_WritesLongWithoutQuotes_WhenOptionIsFalse() throws IOException {
        LongWriter writer = new LongWriter();
        StringWriter out = new StringWriter();
        WriterContext ctx = mockContext(false); // option = false

        writer.writePrimitiveForm(987654321L, out, ctx);

        assertThat(out.toString(), is("987654321"));
    }

    @Test(expected = NullPointerException.class)
    public void writePrimitiveForm_ThrowsNullPointerException_WhenObjectIsNull() throws IOException {
        LongWriter writer = new LongWriter();
        StringWriter out = new StringWriter();
        WriterContext ctx = mockContext(false);

        // This should throw NPE because the method casts the null to (long)
        writer.writePrimitiveForm(null, out, ctx);
    }

    @Test(expected = ClassCastException.class)
    public void writePrimitiveForm_ThrowsClassCastException_WhenObjectIsNotLong() throws IOException {
        LongWriter writer = new LongWriter();
        StringWriter out = new StringWriter();
        WriterContext ctx = mockContext(false);

        // Passing an Integer should cause a ClassCastException at the cast (long)o
        writer.writePrimitiveForm(Integer.valueOf(42), out, ctx);
    }

    @Test
    public void writePrimitiveForm_PropagatesIOException_FromWriter() {
        LongWriter writer = new LongWriter();
        Writer failingWriter = new Writer() {
            @Override
            public void write(char[] cbuf, int off, int len) throws IOException {
                throw new IOException("forced failure");
            }

            @Override
            public void flush() throws IOException {
                // no-op
            }

            @Override
            public void close() throws IOException {
                // no-op
            }
        };
        WriterContext ctx = mockContext(false);

        try {
            writer.writePrimitiveForm(1L, failingWriter, ctx);
            fail("Expected IOException to be thrown");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("forced failure"));
        }
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks for the inherited public methods (optional)
    // -------------------------------------------------------------------------

    @Test
    public void hasPrimitiveForm_ReturnsTrue_ByDefault() {
        // PrimitiveTypeWriter's default implementation returns true.
        // We verify that the method is reachable through LongWriter.
        LongWriter writer = new LongWriter();
        WriterContext ctx = mockContext(false);
        assertTrue(writer.hasPrimitiveForm(ctx));
    }

    @Test
    public void write_DelegatesToWritePrimitiveForm_ForLongValues() throws IOException {
        // The default implementation of PrimitiveTypeWriter.write ultimately
        // calls writePrimitiveForm when the object is a primitive type.
        // We verify that the output matches what writePrimitiveForm would produce.
        LongWriter writer = new LongWriter();
        StringWriter out = new StringWriter();
        WriterContext ctx = mockContext(false);

        writer.write(555L, false, out, ctx);

        assertThat(out.toString(), is("555"));
    }
}
