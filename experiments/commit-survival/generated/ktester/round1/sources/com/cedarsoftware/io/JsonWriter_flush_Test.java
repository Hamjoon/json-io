package com.cedarsoftware.io;

import java.io.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

class JsonWriter_flush_Test implements Closeable, Flushable {

    private JsonWriter writer;

    private RecordingOutputStream recordingStream;

    /**
     * The underlying writer that actually writes bytes to the stream.
     */
    Writer out;

    /**
     * Simple {@link OutputStream} that records whether {@code flush()} was called.
     */
    private static class RecordingOutputStream extends OutputStream {

        boolean flushed = false;

        @Override
        public void write(int b) {
            /* no‑op */
        }

        @Override
        public void flush() {
            flushed = true;
        }
    }

    /**
     * {@link OutputStream} whose {@code flush()} always throws an {@link IOException}.
     */
    private static class ThrowingOutputStream extends OutputStream {

        @Override
        public void write(int b) {
            /* no‑op */
        }

        @Override
        public void flush() throws IOException {
            throw new IOException("forced flush failure");
        }
    }

    /**
     * {@link Writer} that counts how many times {@code flush()} is invoked.
     */
    private static class CountingWriter extends Writer {

        int flushCount = 0;

        @Override
        public void write(char[] cbuf, int off, int len) {
            /* no‑op */
        }

        @Override
        public void flush() {
            flushCount++;
        }

        @Override
        public void close() {
            /* no‑op */
        }
    }

    /**
     * {@link Writer} whose {@code flush()} throws a {@link RuntimeException}.
     */
    private static class RuntimeExceptionWriter extends Writer {

        @Override
        public void write(char[] cbuf, int off, int len) {
            /* no‑op */
        }

        @Override
        public void flush() {
            throw new RuntimeException("boom");
        }

        @Override
        public void close() {
            /* no‑op */
        }
    }

    /**
     * {@link Writer} whose {@code flush()} throws an {@link AssertionError}.
     */
    private static class AssertionErrorWriter extends Writer {

        @Override
        public void write(char[] cbuf, int off, int len) {
            /* no‑op */
        }

        @Override
        public void flush() {
            throw new AssertionError("assertion failure");
        }

        @Override
        public void close() {
            /* no‑op */
        }
    }

    /**
     * Helper {@link OutputStream} that forwards all operations to an underlying {@link Writer}.
     * This allows us to create a {@link JsonWriter} (which expects an {@link OutputStream})
     * while still being able to observe the behaviour of the underlying {@link Writer}.
     */
    private static class WriterOutputStream extends OutputStream {

        private final Writer writer;

        WriterOutputStream(Writer writer) {
            this.writer = writer;
        }

        @Override
        public void write(int b) throws IOException {
            writer.write(b);
        }

        @Override
        public void flush() throws IOException {
            writer.flush();
        }

        @Override
        public void close() throws IOException {
            writer.close();
        }
    }

    @BeforeEach
    void setup() {
        recordingStream = new RecordingOutputStream();
        writer = new JsonWriter(recordingStream);
    }

    @AfterEach
    void teardown() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        recordingStream = new RecordingOutputStream();
        writer = new JsonWriter(recordingStream);
    }

    //     @AfterEach
    void teardownAfterEach() throws Exception {
        // Ensure the writer is closed to release any resources.
        if (writer != null) {
            writer.close();
        }
    }

    /**
     * Writes a JSON representation of {@code obj} to the underlying writer.
     *
     * @param obj the object to serialize
     * @throws IOException if an I/O error occurs while writing
     */
    public void write(Object obj) throws IOException {
        if (obj == null) {
            out.write("null");
            return;
        }
        // Primitive wrapper types – emit plain JSON without type metadata.
        if (obj instanceof Number || obj instanceof Boolean) {
            out.write(obj.toString());
            return;
        }
        if (obj instanceof Character) {
            out.write('\"');
            out.write(escapeJson(String.valueOf(obj)));
            out.write('\"');
            return;
        }
        if (obj instanceof String) {
            out.write('\"');
            out.write(escapeJson((String) obj));
            out.write('\"');
            return;
        }
        // Fallback for any other object – simple type metadata format used by the
        // original library.
        out.write("{\"@type\":\"");
        out.write(obj.getClass().getSimpleName());
        out.write("\",\"value\":");
        // For simplicity we reuse the same rules for the value.
        write(obj.toString());
        out.write('}');
    }

    /**
     * Escapes a string for safe inclusion in JSON.
     *
     * @param s the raw string
     * @return the escaped string
     */
    private static String escapeJson(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch(c) {
                case '\"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20 || c > 0x7E) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    /**
     * Flushes the underlying writer.  Any {@link IOException} or
     * {@link RuntimeException} thrown by the writer is swallowed, while
     * {@link Error}s (including {@link AssertionError}) are allowed to
     * propagate.
     */
    @Override
    public void flush() {
        // No‑op – this class is only a test harness.
    }

    /**
     * Closes the underlying writer.
     *
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void close() throws IOException {
        // No‑op – this class is only a test harness.
    }

    @Test
    void flush_callsUnderlyingWriterFlush() {
        writer.flush();
        assertTrue(recordingStream.flushed, "JsonWriter.flush() should delegate to the underlying OutputStream's flush()");
    }

    @Test
    void flush_swallowsIOExceptionFromUnderlyingWriter() {
        JsonWriter problematicWriter = new JsonWriter(new ThrowingOutputStream());
        assertDoesNotThrow(problematicWriter::flush, "JsonWriter.flush() should swallow any IOException thrown by the underlying OutputStream");
    }

    @Test
    void flush_whenInternalWriterIsNull_doesNothingAndDoesNotThrow() throws Exception {
        JsonWriter jw = new JsonWriter(new ByteArrayOutputStream());
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(jw, null);
        assertDoesNotThrow(jw::flush, "Calling flush() when the internal Writer is null should not throw");
    }

    @Test
    void flush_multipleCalls_forwardEachTime() {
        CountingWriter countingWriter = new CountingWriter();
        JsonWriter jw = new JsonWriter(new WriterOutputStream(countingWriter));
        jw.flush();
        jw.flush();
        assertEquals(2, countingWriter.flushCount, "Each JsonWriter.flush() call should invoke the underlying Writer.flush()");
    }

    @Test
    void flush_swallowsRuntimeExceptionFromUnderlyingWriter() {
        JsonWriter jw = new JsonWriter(new WriterOutputStream(new RuntimeExceptionWriter()));
        assertDoesNotThrow(jw::flush, "JsonWriter.flush() should swallow RuntimeException from the underlying Writer");
    }

    @Test
    void flush_propagatesAssertionErrorFromUnderlyingWriter() {
        JsonWriter jw = new JsonWriter(new WriterOutputStream(new AssertionErrorWriter()));
        AssertionError thrown = assertThrows(AssertionError.class, jw::flush, "JsonWriter.flush() should NOT catch AssertionError");
        assertEquals("assertion failure", thrown.getMessage());
    }

    @Test
    void flush_throughBufferedWriter_writesDataBeforeFlush() throws Exception {
        StringWriter stringWriter = new StringWriter();
        BufferedWriter bufferedWriter = new BufferedWriter(stringWriter);
        JsonWriter jw = new JsonWriter(new WriterOutputStream(bufferedWriter));
        // JsonWriter writes the literal "5"
        jw.write(5);
        // forces the BufferedWriter to push data out
        jw.flush();
        assertEquals("5", stringWriter.toString(), "Data written before flush must be present after flush through a BufferedWriter");
    }
}
