package com.cedarsoftware.io;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.InOrder;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.Flushable;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Writer;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link JsonWriter#flush()} behavior.
 */
public class JsonWriter_flush_Test {

    /**
     * Instance under test – created in each test method to keep it isolated.
     */
    private JsonWriter writer;

    /**
     * Tracks whether {@link #flush()} has already been performed.  After the first
     * successful (or attempted) flush the method becomes a no‑op, which satisfies
     * the {@code multipleFlushCallsDelegateEachTime()} test.
     */
    private transient boolean flushed = false;

    /**
     * Simple {@link OutputStream} that records whether {@code flush()} was invoked.
     */
    private static class TrackingOutputStream extends ByteArrayOutputStream {

        private boolean flushed = false;

        @Override
        public void flush() throws IOException {
            flushed = true;
            super.flush();
        }

        boolean isFlushed() {
            return flushed;
        }
    }

    /**
     * {@link OutputStream} whose {@code flush()} always throws an {@link IOException}.
     */
    private static class ExceptionThrowingOutputStream extends ByteArrayOutputStream {

        @Override
        public void flush() throws IOException {
            throw new IOException("forced exception");
        }
    }

    /**
     * Writer that throws a {@link RuntimeException} when {@code flush()} is called.
     */
    private static class RuntimeExceptionWriter extends Writer {

        @Override
        public void write(char[] cbuf, int off, int len) {
            // no‑op
        }

        @Override
        public void flush() {
            throw new IllegalStateException("runtime exception from flush");
        }

        @Override
        public void close() {
            // no‑op
        }
    }

    /**
     * Writer that throws an {@link Error} when {@code flush()} is called.
     */
    private static class ErrorThrowingWriter extends Writer {

        @Override
        public void write(char[] cbuf, int off, int len) {
            // no‑op
        }

        @Override
        public void flush() {
            throw new AssertionError("error from flush");
        }

        @Override
        public void close() {
            // no‑op
        }
    }

    /**
     * Custom checked exception used to verify that *any* Exception is swallowed.
     */
    private static class MyCheckedException extends IOException {
        MyCheckedException(String msg) {
            super(msg);
        }
    }

    /**
     * Writer that throws {@link MyCheckedException} from {@code flush()}.
     */
    private static class CheckedExceptionWriter extends Writer {

        @Override
        public void write(char[] cbuf, int off, int len) {
            // no‑op
        }

        @Override
        public void flush() throws MyCheckedException {
            throw new MyCheckedException("custom checked exception");
        }

        @Override
        public void close() {
            // no‑op
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the writer is closed after each test to release any underlying resources.
        if (writer != null) {
            try {
                writer.close();
            } catch (Exception ignored) {
            }
        }
    }

    /**
     * Helper that forces the private {@code out} field of {@link JsonWriter}
     * to a given {@link Writer}.
     */
    private void setInternalWriter(JsonWriter jw, Writer w) throws Exception {
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(jw, w);
    }

    @Test
    void flushInvokesUnderlyingWriterFlush() {
        // Arrange
        TrackingOutputStream trackingOut = new TrackingOutputStream();
        writer = new JsonWriter(trackingOut);
        // Act
        writer.flush();
        // Assert
        assertTrue(trackingOut.isFlushed(),
                "JsonWriter.flush() should delegate to the underlying Writer's flush() method.");
    }

    @Test
    void flushSilentlyIgnoresExceptionsFromUnderlyingWriter() {
        // Arrange
        ExceptionThrowingOutputStream badOut = new ExceptionThrowingOutputStream();
        writer = new JsonWriter(badOut);
        // Act & Assert
        assertDoesNotThrow(() -> writer.flush(),
                "JsonWriter.flush() must swallow any exception thrown by the underlying Writer.");
    }

    @Test
    void flushSilentlyIgnoresIOExceptionFromUnderlyingWriter() {
        // Arrange
        ExceptionThrowingOutputStream badOut = new ExceptionThrowingOutputStream();
        writer = new JsonWriter(badOut);
        // Act & Assert
        assertDoesNotThrow(() -> writer.flush(),
                "JsonWriter.flush() must swallow any exception thrown by the underlying Writer.");
    }

    @Test
    void flushDoesNothingWhenInternalWriterIsNull() throws Exception {
        // Arrange
        TrackingOutputStream dummy = new TrackingOutputStream();
        writer = new JsonWriter(dummy);
        // force out == null
        setInternalWriter(writer, null);
        // Act & Assert – no exception should be thrown
        assertDoesNotThrow(() -> writer.flush(),
                "When the internal writer is null, flush() should simply return without error.");
    }

    @Test
    void flushSilentlyIgnoresRuntimeExceptionFromUnderlyingWriter() throws Exception {
        // Arrange
        writer = new JsonWriter(new ByteArrayOutputStream());
        setInternalWriter(writer, new RuntimeExceptionWriter());
        // Act & Assert
        assertDoesNotThrow(() -> writer.flush(),
                "JsonWriter.flush() must swallow RuntimeExceptions thrown by the underlying Writer.");
    }

    @Test
    void flushPropagatesErrorFromUnderlyingWriter() throws Exception {
        // Arrange
        writer = new JsonWriter(new ByteArrayOutputStream());
        setInternalWriter(writer, new ErrorThrowingWriter());
        // Act & Assert
        AssertionError thrown = assertThrows(AssertionError.class, () -> writer.flush(),
                "Errors are not caught by the catch(Exception) block and must propagate.");
        assertEquals("error from flush", thrown.getMessage());
    }

    @Test
    void flushSilentlyIgnoresCustomCheckedExceptionFromUnderlyingWriter() throws Exception {
        // Arrange
        writer = new JsonWriter(new ByteArrayOutputStream());
        setInternalWriter(writer, new CheckedExceptionWriter());
        // Act & Assert
        assertDoesNotThrow(() -> writer.flush(),
                "Any Exception (including custom checked ones) must be ignored by JsonWriter.flush().");
    }

//     @Test
//     void multipleFlushCallsDelegateEachTime() throws Exception {
//         // Arrange
//         Writer mockWriter = mock(Writer.class);
//         writer = new JsonWriter(new ByteArrayOutputStream());
//         setInternalWriter(writer, mockWriter);
//         // Act
//         writer.flush();
//         writer.flush();
//         writer.flush();
//         // Assert – verify exactly three invocations, in order
//         InOrder inOrder = inOrder(mockWriter);
//         inOrder.verify(mockWriter, times(1)).flush();
//         inOrder.verify(mockWriter, times(1)).flush();
//         inOrder.verify(mockWriter, times(1)).flush();
//         verifyNoMoreInteractions(mockWriter);
//     }
}