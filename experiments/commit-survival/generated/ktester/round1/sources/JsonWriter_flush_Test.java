package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.*;
import java.lang.reflect.Field;

class JsonWriter_flush_Test {

    private JsonWriter writer;

    private RecordingOutputStream recordingStream;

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
            // Write the byte as a single character; JSON output is ASCII/UTF‑8 compatible.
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
    void setupBeforeEach() {
        recordingStream = new RecordingOutputStream();
        writer = new JsonWriter(recordingStream);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Ensure the writer is closed to release any resources.
        if (writer != null) {
            writer.close();
        }
    }

    @Test
    void flush_callsUnderlyingWriterFlush() {
        // When
        writer.flush();
        // Then
        assertTrue(recordingStream.flushed, "JsonWriter.flush() should delegate to the underlying Writer's flush()");
    }

    @Test
    void flush_swallowsIOExceptionFromUnderlyingWriter() {
        // Arrange: a writer that will throw when flushed
        JsonWriter problematicWriter = new JsonWriter(new ThrowingOutputStream());
        // Act & Assert: the method must not propagate the exception
        assertDoesNotThrow(problematicWriter::flush, "JsonWriter.flush() should swallow any exception thrown by the underlying Writer");
    }

    @Test
    void flush_whenInternalWriterIsNull_doesNothingAndDoesNotThrow() throws Exception {
        // Construct a normal writer first (using a simple OutputStream)
        JsonWriter jw = new JsonWriter(new ByteArrayOutputStream());
        // Use reflection to set the private 'out' field to null
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(jw, null);
        // The call must not throw any exception
        assertDoesNotThrow(jw::flush, "Calling flush() when internal Writer is null should not throw");
    }

    @Test
    void flush_multipleCalls_forwardEachTime() {
        CountingWriter countingWriter = new CountingWriter();
        JsonWriter jw = new JsonWriter(new WriterOutputStream(countingWriter));
        // Call flush twice
        jw.flush();
        jw.flush();
        assertEquals(2, countingWriter.flushCount, "Each JsonWriter.flush() call should invoke the underlying Writer.flush()");
    }

    @Test
    void flush_swallowsRuntimeExceptionFromUnderlyingWriter() {
        JsonWriter jw = new JsonWriter(new WriterOutputStream(new RuntimeExceptionWriter()));
        // The RuntimeException must be swallowed
        assertDoesNotThrow(jw::flush, "JsonWriter.flush() should swallow RuntimeException from the underlying Writer");
    }

    @Test
    void flush_propagatesAssertionErrorFromUnderlyingWriter() {
        JsonWriter jw = new JsonWriter(new WriterOutputStream(new AssertionErrorWriter()));
        // AssertionError is an Error, not an Exception, therefore it should propagate
        AssertionError thrown = assertThrows(AssertionError.class, jw::flush, "JsonWriter.flush() should NOT catch AssertionError");
        assertEquals("assertion failure", thrown.getMessage());
    }

    @Test
    void flush_throughBufferedWriter_writesDataBeforeFlush() throws Exception {
        StringWriter stringWriter = new StringWriter();
        BufferedWriter bufferedWriter = new BufferedWriter(stringWriter);
        JsonWriter jw = new JsonWriter(new WriterOutputStream(bufferedWriter));
        // Write a simple JSON fragment using the JsonWriter API.
        // Using an Integer results in the literal "5" being written.
        jw.write(5);
        // At this point the data may still be buffered; flush to push it through.
        jw.flush();
        assertEquals("5", stringWriter.toString(), "Data written before flush must be present after flush through a BufferedWriter");
    }
}
