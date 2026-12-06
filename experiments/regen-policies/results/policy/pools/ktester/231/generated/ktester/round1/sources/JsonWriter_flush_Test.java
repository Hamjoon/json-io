package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.mockito.InOrder;
import org.mockito.Mockito;
import java.io.*;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

class JsonWriter_flush_Test {

    private JsonWriter writer;

    private TrackingOutputStream trackingStream;

    /**
     * Simple {@link OutputStream} that records whether {@code flush()} was invoked.
     */
    private static class TrackingOutputStream extends OutputStream {

        boolean flushed = false;

        @Override
        public void write(int b) {
            // No‑op – we only care about flush behavior.
        }

        @Override
        public void flush() {
            flushed = true;
        }
    }

    /**
     * An {@link OutputStream} that throws an {@link IOException} when {@code flush()} is invoked.
     */
    private static class ExceptionThrowingOutputStream extends OutputStream {

        @Override
        public void write(int b) {
            /* no‑op */
        }

        @Override
        public void flush() throws IOException {
            throw new IOException("forced flush exception");
        }
    }

    /* ------------------------------------------------------------
     *  5. Throwable (non‑Exception) propagation
     * ------------------------------------------------------------ */
    private static class CustomThrowable extends Throwable {

        CustomThrowable(String msg) {
            super(msg);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        trackingStream = new TrackingOutputStream();
        writer = new JsonWriter(trackingStream);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Ensure resources are released; any exception from close should not affect other tests.
        if (writer != null) {
            writer.close();
        }
    }

    /* ------------------------------------------------------------
     *  Helper – inject a mock Writer into the private 'out' field
     * ------------------------------------------------------------ */
    private void injectWriter(Writer mockWriter) throws Exception {
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(writer, mockWriter);
    }

    @Test
    void flush_callsUnderlyingStreamFlush() {
        // Act
        writer.flush();
        // Assert
        assertTrue(trackingStream.flushed, "JsonWriter.flush() should delegate to the underlying OutputStream.flush()");
    }

    @Test
    void flush_ignoresIOExceptionFromUnderlyingStream() {
        // Arrange: a writer that wraps an OutputStream whose flush throws IOException
        JsonWriter exceptionWriter = new JsonWriter(new ExceptionThrowingOutputStream());
        // Act & Assert: no exception should be propagated
        Assertions.assertDoesNotThrow(exceptionWriter::flush, "JsonWriter.flush() must swallow any exception thrown by the underlying stream");
    }

    /* ------------------------------------------------------------
     *  2. Internal writer is null – should be a no‑op
     * ------------------------------------------------------------ */
    @Test
    void flush_whenInternalWriterIsNull_isNoOp() throws Exception {
        // Arrange: set the private 'out' field to null via reflection
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(writer, null);
        // Act & Assert: no exception must be thrown
        assertDoesNotThrow(writer::flush, "When the internal Writer is null, flush() must simply return without throwing");
    }

    /* ------------------------------------------------------------
     *  3. Exception (including IOException) is swallowed
     * ------------------------------------------------------------ */
//     @Test
//     void flush_swallowsIOException() throws Exception {
//         // Arrange: replace the internal Writer with a mock that throws IOException
//         Writer mockWriter = mock(Writer.class);
//         doThrow(new IOException("simulated IO problem")).when(mockWriter).flush();
//         injectWriter(mockWriter);
//         // Act & Assert: the method must not propagate the exception
//         assertDoesNotThrow(writer::flush, "JsonWriter.flush() must swallow IOException thrown by the underlying Writer");
//     }

//     @Test
//     void flush_swallowsGenericException() throws Exception {
//         // Arrange: mock that throws a generic RuntimeException
//         Writer mockWriter = mock(Writer.class);
//         doThrow(new RuntimeException("simulated runtime problem")).when(mockWriter).flush();
//         injectWriter(mockWriter);
//         // Act & Assert
//         assertDoesNotThrow(writer::flush, "JsonWriter.flush() must swallow any Exception thrown by the underlying Writer");
//     }

    /* ------------------------------------------------------------
     *  4. Error propagation – should NOT be caught
     * ------------------------------------------------------------ */
//     @Test
//     void flush_propagatesError() throws Exception {
//         // Arrange: mock that throws an AssertionError (subclass of Error)
//         Writer mockWriter = mock(Writer.class);
//         doThrow(new AssertionError("simulated error")).when(mockWriter).flush();
//         injectWriter(mockWriter);
//         // Act & Assert
//         AssertionError thrown = assertThrows(AssertionError.class, writer::flush, "Errors thrown by the underlying Writer must propagate out of JsonWriter.flush()");
//         assertEquals("simulated error", thrown.getMessage());
//     }

//     @Test
//     void flush_propagatesCustomThrowable() throws Exception {
//         // Arrange: mock that throws a custom Throwable
//         Writer mockWriter = mock(Writer.class);
//         doThrow(new CustomThrowable("custom throwable")).when(mockWriter).flush();
//         injectWriter(mockWriter);
//         // Act & Assert
//         CustomThrowable thrown = assertThrows(CustomThrowable.class, writer::flush, "Throwables that are not Exceptions must propagate out of JsonWriter.flush()");
//         assertEquals("custom throwable", thrown.getMessage());
//     }

    /* ------------------------------------------------------------
     *  6. Multiple invocations – each call delegates once
     * ------------------------------------------------------------ */
//     @Test
//     void flush_multipleInvocations_delegateEachTime() throws Exception {
//         // Arrange: a mock Writer that records flush invocations
//         Writer mockWriter = mock(Writer.class);
//         injectWriter(mockWriter);
//         // Act: call flush twice
//         writer.flush();
//         writer.flush();
//         // Assert: verify exactly two invocations, in order
//         InOrder inOrder = inOrder(mockWriter);
//         inOrder.verify(mockWriter, times(1)).flush();
//         inOrder.verify(mockWriter, times(1)).flush();
//         verifyNoMoreInteractions(mockWriter);
//     }
}