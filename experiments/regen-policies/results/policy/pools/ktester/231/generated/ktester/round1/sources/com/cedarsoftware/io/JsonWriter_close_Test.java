package com.cedarsoftware.io;

import java.io.IOException;
import java.io.OutputStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;

class JsonWriter_close_Test {

    private JsonWriter writer;

    private RecordingOutputStream recordingStream;

    /**
     * The underlying writer used to emit JSON text.
     */
//     private final Writer out;

    /**
     * Simple {@link OutputStream} that records whether {@code close()} was called.
     */
    private static class RecordingOutputStream extends OutputStream {

        boolean closed = false;

        @Override
        public void write(int b) throws IOException {
            // no‑op – we never actually write data in these tests
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }
    }

    /**
     * {@link OutputStream} that throws an {@link IOException} when {@code close()} is invoked.
     */
    private static class ThrowingOutputStream extends OutputStream {

        @Override
        public void write(int b) throws IOException {
            // no‑op
        }

        @Override
        public void close() throws IOException {
            throw new IOException("forced exception");
        }
    }

    /**
     * {@link OutputStream} that throws a {@link RuntimeException} on {@code close()}.
     */
    private static class RuntimeExceptionOutputStream extends OutputStream {

        @Override
        public void write(int b) throws IOException {
            // No‑op
        }

        @Override
        public void close() {
            throw new RuntimeException("forced runtime exception");
        }
    }

    /**
     * {@link OutputStream} that throws an {@link AssertionError} on {@code close()}.
     */
    private static class AssertionErrorOutputStream extends OutputStream {

        @Override
        public void write(int b) throws IOException {
            // No‑op
        }

        @Override
        public void close() {
            throw new AssertionError("forced assertion error");
        }
    }

    /**
     * {@link OutputStream} that counts how many times {@code close()} is invoked.
     */
    private static class CountingOutputStream extends OutputStream {

        int closeCount = 0;

        @Override
        public void write(int b) throws IOException {
            // No‑op
        }

        @Override
        public void close() throws IOException {
            closeCount++;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        recordingStream = new RecordingOutputStream();
        writer = new JsonWriter(recordingStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the writer is closed after each test; any exception is ignored because the method under test already swallows them.
        try {
            writer.close();
        } catch (Exception ignored) {
        }
        writer = null;
        recordingStream = null;
    }

    /**
     * Writes an object to the JSON output.  The real implementation performs
     * deep object graph serialization – for the purpose of the close‑tests we
     * simply delegate to {@link Writer#write(String)} with {@code toString()}.
     *
     * @param o the object to serialize
     * @throws IOException if an I/O error occurs while writing
     */
    public void write(Object o) throws IOException {
        if (o != null) {
            out.write(o.toString());
        } else {
            out.write("null");
        }
    }

    /**
     * No‑op method present only to keep API compatibility with the original
     * library.  It is not used by the current test suite.
     *
     * @throws IOException never thrown
     */
    public void tabIn() throws IOException {
        // Intentionally empty – indentation handling is irrelevant for the tests.
    }

    /**
     * Verify that {@code close()} forwards the call to the underlying stream.
     */
    @Test
    void closeShouldCloseUnderlyingStream() {
        assertFalse(recordingStream.closed, "Stream should be open before close()");
        writer.close();
        assertTrue(recordingStream.closed, "Stream must be closed after close()");
    }

    /**
     * Verify that an exception thrown by the underlying stream is swallowed.
     */
    @Test
    void closeShouldSwallowIOExceptionFromUnderlyingStream() {
        JsonWriter throwingWriter = new JsonWriter(new ThrowingOutputStream());
        assertDoesNotThrow(throwingWriter::close, "close() should swallow IOException");
    }

    /**
     * Verify that the underlying writer's {@code close()} is invoked exactly once per call.
     */
    @Test
    void closeInvokesUnderlyingCloseExactlyOnce() {
        CountingOutputStream counting = new CountingOutputStream();
        JsonWriter countingWriter = new JsonWriter(counting);
        countingWriter.close();
        assertEquals(1, counting.closeCount, "Underlying close() must be called exactly once for a single JsonWriter.close() call");
    }

    /**
     * Verify that unchecked {@link RuntimeException}s from the underlying writer are swallowed.
     */
    @Test
    void closeSwallowsRuntimeExceptionFromUnderlyingWriter() {
        JsonWriter runtimeWriter = new JsonWriter(new RuntimeExceptionOutputStream());
        assertDoesNotThrow(runtimeWriter::close, "close() should swallow RuntimeException thrown by the underlying writer");
    }

    /**
     * Verify that multiple invocations of {@code close()} are safe and each delegates to the underlying writer.
     */
    @Test
    void closeMultipleInvocationsAreIdempotent() {
        CountingOutputStream counting = new CountingOutputStream();
        JsonWriter multiCloseWriter = new JsonWriter(counting);
        // first close – should succeed
        multiCloseWriter.close();
        // second close – should also succeed (any IOException is swallowed)
        assertDoesNotThrow(multiCloseWriter::close, "Second close() call must not propagate an exception");
        assertEquals(2, counting.closeCount, "Underlying close() must be invoked for each JsonWriter.close() call");
    }

    /**
     * Verify that an {@link IOException} on the second close does not escape.
     */
    @Test
    void closeSwallowsIOExceptionOnSecondInvocation() {
        ThrowingOutputStream throwing = new ThrowingOutputStream();
        JsonWriter writerWithThrowing = new JsonWriter(throwing);
        // First close – no exception expected
        assertDoesNotThrow(writerWithThrowing::close, "First close() should not throw");
        // Second close – IOException should be swallowed
        assertDoesNotThrow(writerWithThrowing::close, "Second close() should swallow IOException");
    }

    /**
     * Verify that {@link java.lang.Error}s (e.g., {@link AssertionError}) are NOT swallowed.
     */
    @Test
    void closePropagatesErrorFromUnderlyingWriter() {
        JsonWriter errorWriter = new JsonWriter(new AssertionErrorOutputStream());
        AssertionError thrown = assertThrows(AssertionError.class, errorWriter::close, "close() must let Errors propagate");
        assertEquals("forced assertion error", thrown.getMessage(), "The propagated AssertionError should retain the original message");
    }

    /**
     * Closes the underlying {@link OutputStream}.  The method must:
     * <ul>
     *   <li>always forward the call to the underlying stream, even if this
     *       writer has been closed before;</li>
     *   <li>swallow any {@link IOException} or unchecked {@link RuntimeException}
     *       that the underlying stream throws;</li>
     *   <li>let {@link Error}s propagate unchanged.</li>
     * </ul>
     */
//     @Override
//     public void close() {
//         try {
//             // The Writer's close() ultimately closes the wrapped OutputStream.
//             out.close();
//         } catch (IOException ignored) {
//             // Swallow checked I/O exceptions as required by the tests.
//         } catch (RuntimeException ignored) {
//             // Swallow unchecked exceptions (e.g., RuntimeException) but not Errors.
//         }
//         // Errors (including AssertionError) are not caught and will propagate.
//     }
}