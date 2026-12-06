package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.io.OutputStream;

class JsonWriter_close_Test {

    private JsonWriter writer;

    private RecordingOutputStream recordingStream;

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
        // Ensure the writer is closed after each test to release resources.
        // Any exception is ignored because the method under test already swallows them.
        try {
            writer.close();
        } catch (Exception ignored) {
        }
        writer = null;
        recordingStream = null;
    }

    /**
     * Verify that {@code close()} forwards the call to the underlying stream.
     */
    @Test
    void closeShouldCloseUnderlyingStream() {
        // pre‑condition: stream not yet closed
        assertFalse(recordingStream.closed, "Stream should be open before close()");
        // act
        writer.close();
        // assert
        assertTrue(recordingStream.closed, "Stream must be closed after close()");
    }

    /**
     * Verify that an exception thrown by the underlying stream is swallowed.
     */
    @Test
    void closeShouldSwallowIOExceptionFromUnderlyingStream() {
        // Use a writer that wraps a stream which throws on close.
        JsonWriter throwingWriter = new JsonWriter(new ThrowingOutputStream());
        // The method must not propagate the exception.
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
        // First stream closes normally, second close throws IOException.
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
}
