package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.util.Base64;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class ByteArrayWriterTest {

    // -------------------------------------------------------------------------
    // Helper / stub implementations required for the tests
    // -------------------------------------------------------------------------

    /**
     * Minimal stub of WriterContext. All methods are no‑ops because the
     * ByteArrayWriter does not use any of them – it only needs an instance
     * to satisfy the signature.
     */
    private static class StubWriterContext implements WriterContext {
        @Override
        public WriteOptions getWriteOptions() {
            return null;
        }

        @Override
        public void writeObject(Object obj, boolean showType, boolean bodyOnly) throws IOException {
            // no‑op
        }

        @Override
        public void writeImpl(Object obj, boolean showType) throws IOException {
            // no‑op
        }

        @Override
        public Map<Object, Long> getObjsReferenced() {
            return Collections.emptyMap();
        }
    }

    /**
     * Writer that throws an IOException on any attempt to write.
     */
    private static class FailingWriter extends Writer {
        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            throw new IOException("forced failure");
        }

        @Override
        public void flush() throws IOException {
            // no‑op
        }

        @Override
        public void close() throws IOException {
            // no‑op
        }
    }

    // -------------------------------------------------------------------------
    // Tests for writePrimitiveForm
    // -------------------------------------------------------------------------

    @Test
    public void writePrimitiveForm_WritesBase64ForTypicalArray() throws IOException {
        // Arrange
        byte[] data = new byte[]{1, 2, 3, 4, 5};
        String expectedBase64 = Base64.getEncoder().encodeToString(data);
        StringWriter out = new StringWriter();
        ByteArrayWriter writer = new ByteArrayWriter();
        WriterContext ctx = new StubWriterContext();

        // Act
        writer.writePrimitiveForm(data, out, ctx);

        // Assert – JsonWriter.writeBasicString surrounds the value with double quotes
        assertEquals('"' + expectedBase64 + '"', out.toString());
    }

    @Test
    public void writePrimitiveForm_HandlesEmptyArray() throws IOException {
        // Arrange
        byte[] empty = new byte[0];
        String expectedBase64 = Base64.getEncoder().encodeToString(empty); // should be empty string
        StringWriter out = new StringWriter();
        ByteArrayWriter writer = new ByteArrayWriter();

        // Act
        writer.writePrimitiveForm(empty, out, new StubWriterContext());

        // Assert
        assertEquals('"' + expectedBase64 + '"', out.toString());
    }

    @Test
    public void writePrimitiveForm_PropagatesIOExceptionFromWriter() throws IOException {
        // Arrange
        byte[] data = new byte[]{10, 20, 30};
        ByteArrayWriter writer = new ByteArrayWriter();
        Writer failing = new FailingWriter();

        // Act / Assert
        try {
            writer.writePrimitiveForm(data, failing, new StubWriterContext());
            fail("Expected IOException to be thrown");
        } catch (IOException e) {
            assertEquals("forced failure", e.getMessage());
        }
    }

    @Test
    public void writePrimitiveForm_NullInputThrowsNullPointerException() throws IOException {
        // Arrange
        ByteArrayWriter writer = new ByteArrayWriter();
        StringWriter out = new StringWriter();

        // Act / Assert
        try {
            writer.writePrimitiveForm(null, out, new StubWriterContext());
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected – Base64 encoder does not accept null
        }
    }

    // -------------------------------------------------------------------------
    // Tests for hasPrimitiveForm
    // -------------------------------------------------------------------------

    @Test
    public void hasPrimitiveForm_AlwaysTrueRegardlessOfContext() {
        ByteArrayWriter writer = new ByteArrayWriter();
        WriterContext anyContext = new StubWriterContext();

        assertTrue("hasPrimitiveForm should always return true", writer.hasPrimitiveForm(anyContext));
    }

    @Test
    public void hasPrimitiveForm_DoesNotDependOnWriteOptions() {
        // Even when getWriteOptions returns a non‑null object, the method must still
        // return true. We therefore supply a custom WriteOptions implementation.
        WriterContext ctx = new WriterContext() {
            @Override
            public WriteOptions getWriteOptions() {
                return new WriteOptions() {
                    // no‑op implementation – all defaults
                };
            }

            @Override
            public void writeObject(Object obj, boolean showType, boolean bodyOnly) throws IOException {
                // no‑op
            }

            @Override
            public void writeImpl(Object obj, boolean showType) throws IOException {
                // no‑op
            }

            @Override
            public Map<Object, Long> getObjsReferenced() {
                return Collections.emptyMap();
            }
        };

        ByteArrayWriter writer = new ByteArrayWriter();
        assertTrue(writer.hasPrimitiveForm(ctx));
    }
}
