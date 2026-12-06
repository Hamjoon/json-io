package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import java.io.*;
import java.lang.reflect.Field;

class JsonWriter_close_Test {

    /**
     * Simple {@link OutputStream} that records whether {@code close()} was called.
     */
    private static class RecordingOutputStream extends OutputStream {

        private boolean closed = false;

        @Override
        public void write(int b) {
            // No‑op – we only care about close()
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }

        boolean isClosed() {
            return closed;
        }
    }

    /**
     * {@link OutputStream} whose {@code close()} throws a checked exception.
     */
    private static class ThrowingOutputStream extends OutputStream {

        @Override
        public void write(int b) {
            // No‑op
        }

        @Override
        public void close() throws IOException {
            throw new IOException("forced exception");
        }
    }

    /**
     * {@link Writer} that counts how many times {@code close()} is invoked.
     */
    private static class CountingWriter extends Writer {

        private int closeCount = 0;

        @Override
        public void write(char[] cbuf, int off, int len) {
            // No‑op
        }

        @Override
        public void flush() {
            // No‑op
        }

        @Override
        public void close() {
            closeCount++;
        }

        int getCloseCount() {
            return closeCount;
        }
    }

    /**
     * {@link Writer} that pretends to be already closed – subsequent {@code close()} calls are no‑ops.
     */
    private static class AlreadyClosedWriter extends Writer {

        private boolean closed = false;

        @Override
        public void write(char[] cbuf, int off, int len) {
            // No‑op
        }

        @Override
        public void flush() {
            // No‑op
        }

        @Override
        public void close() {
            // First call marks it closed; later calls do nothing.
            closed = true;
        }

        boolean isClosed() {
            return closed;
        }
    }

    /**
     * Helper that injects a custom {@link Writer} into a {@link JsonWriter} via reflection.
     */
    private static void setPrivateWriter(JsonWriter jsonWriter, Writer customWriter) throws Exception {
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(jsonWriter, customWriter);
    }

    @Test
    void testCloseClosesUnderlyingStream() {
        RecordingOutputStream out = new RecordingOutputStream();
        JsonWriter writer = new JsonWriter(out);
        writer.close();
        assertTrue(out.isClosed(), "JsonWriter.close() should close the underlying OutputStream");
    }

    @Test
    void testCloseIgnoresExceptionFromUnderlyingStream() {
        ThrowingOutputStream out = new ThrowingOutputStream();
        JsonWriter writer = new JsonWriter(out);
        // The close() method should swallow the IOException and not re‑throw it.
        assertDoesNotThrow(writer::close, "JsonWriter.close() should ignore exceptions from the underlying stream");
    }

    /**
     * Normal execution with a mock {@link Writer}: verify that {@code close()} is delegated exactly once.
     */
//     @Test
//     void testCloseDelegatesToWriterOnce() throws Exception {
//         // Use a dummy OutputStream – the real writer will be replaced by a mock.
//         JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());
//         Writer mockWriter = mock(Writer.class);
//         setPrivateWriter(jsonWriter, mockWriter);
//         jsonWriter.close();
//         verify(mockWriter, times(1)).close();
//     }

    /**
     * Simulate a writer whose {@code close()} throws an {@link IOException}; the exception must be ignored.
     */
//     @Test
//     void testCloseIgnoresIOExceptionFromWriter() throws Exception {
//         JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());
//         Writer mockWriter = mock(Writer.class);
//         doThrow(new IOException("simulated IO error")).when(mockWriter).close();
//         setPrivateWriter(jsonWriter, mockWriter);
//         assertDoesNotThrow(jsonWriter::close, "JsonWriter.close() should swallow IOException thrown by the wrapped Writer");
//         verify(mockWriter, times(1)).close();
//     }

    /**
     * Simulate a writer whose {@code close()} throws a runtime exception; it must also be ignored.
     */
//     @Test
//     void testCloseIgnoresRuntimeExceptionFromWriter() throws Exception {
//         JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());
//         Writer mockWriter = mock(Writer.class);
//         doThrow(new IllegalStateException("simulated runtime error")).when(mockWriter).close();
//         setPrivateWriter(jsonWriter, mockWriter);
//         assertDoesNotThrow(jsonWriter::close, "JsonWriter.close() should swallow RuntimeException thrown by the wrapped Writer");
//         verify(mockWriter, times(1)).close();
//     }

    /**
     * Verify that calling {@code close()} multiple times does not throw and forwards the call each time.
     */
    @Test
    void testCloseIdempotentMultipleInvocations() throws Exception {
        JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());
        CountingWriter countingWriter = new CountingWriter();
        setPrivateWriter(jsonWriter, countingWriter);
        // first invocation
        jsonWriter.close();
        // second invocation
        jsonWriter.close();
        assertEquals(2, countingWriter.getCloseCount(), "Underlying Writer's close() should be invoked for each JsonWriter.close() call");
    }

    /**
     * Ensure that closing a writer that is already closed does not cause any exception.
     */
    @Test
    void testCloseWithAlreadyClosedUnderlyingWriter() throws Exception {
        JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());
        AlreadyClosedWriter alreadyClosedWriter = new AlreadyClosedWriter();
        // Simulate that the writer has already been closed before JsonWriter is constructed.
        alreadyClosedWriter.close();
        setPrivateWriter(jsonWriter, alreadyClosedWriter);
        assertDoesNotThrow(jsonWriter::close, "JsonWriter.close() should handle an already‑closed underlying Writer gracefully");
        assertTrue(alreadyClosedWriter.isClosed(), "Underlying writer should remain in closed state after JsonWriter.close()");
    }
}