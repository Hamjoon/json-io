package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.sql.SQLException;
import com.cedarsoftware.util.FastReader;

@ExtendWith(MockitoExtension.class)
class JsonReader_close_Test {

    /**
     * Mocked FastReader that will be injected into the JsonReader instance.
     */
    @Mock
    private FastReader mockFastReader;

    /**
     * The JsonReader instance under test.
     */
    private JsonReader jsonReader;

    @BeforeEach
    void setUp() throws Exception {
        // Create a JsonReader with an empty stream – the real FastReader will be replaced
        // by the mock in the next step.
        InputStream emptyStream = new ByteArrayInputStream(new byte[0]);
        // ReadOptions is abstract; obtain a concrete instance via its builder.
        ReadOptions readOptions = new ReadOptionsBuilder().build();
        jsonReader = new JsonReader(emptyStream, readOptions);
        injectFastReader(jsonReader, mockFastReader);
    }

    /**
     * Helper to inject the mocked FastReader into the JsonReader's private final field.
     */
    private static void injectFastReader(JsonReader target, FastReader fastReader) throws Exception {
        Field inputField = JsonReader.class.getDeclaredField("input");
        inputField.setAccessible(true);
        // In modern JDKs the 'modifiers' field no longer exists; setting the field directly
        // works for test purposes even though it is declared final.
        inputField.set(target, fastReader);
    }

    @Test
    void close_InvokesFastReaderClose() throws Exception {
        jsonReader.close();
        verify(mockFastReader, times(1)).close();
    }

    @Test
    void close_WhenFastReaderThrowsException_ThrowsJsonIoException() throws Exception {
        doThrow(new RuntimeException("boom")).when(mockFastReader).close();
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> jsonReader.close());
        assertEquals("Unable to close input", thrown.getMessage());
        assertNotNull(thrown.getCause());
        assertEquals("boom", thrown.getCause().getMessage());
        verify(mockFastReader, times(1)).close();
    }

    /* -------------------------------------------------------------
     * Exception handling – checked IOException.
     * ------------------------------------------------------------- */
    @Test
    void close_WhenFastReaderThrowsIOException_ThrowsJsonIoException() throws Exception {
        doThrow(new IOException("boom")).when(mockFastReader).close();
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> jsonReader.close(), "Expected JsonIoException when FastReader.close() throws IOException");
        assertEquals("Unable to close input", thrown.getMessage());
        assertNotNull(thrown.getCause());
        assertTrue(thrown.getCause() instanceof IOException);
        assertEquals("boom", thrown.getCause().getMessage());
        verify(mockFastReader, times(1)).close();
    }

    /* -------------------------------------------------------------
     * Exception handling – unchecked RuntimeException (already covered,
     * but kept for completeness).
     * ------------------------------------------------------------- */
    @Test
    void close_WhenFastReaderThrowsRuntimeException_ThrowsJsonIoException() throws Exception {
        doThrow(new RuntimeException("boom")).when(mockFastReader).close();
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> jsonReader.close(), "Expected JsonIoException when FastReader.close() throws RuntimeException");
        assertEquals("Unable to close input", thrown.getMessage());
        assertNotNull(thrown.getCause());
        assertTrue(thrown.getCause() instanceof RuntimeException);
        assertEquals("boom", thrown.getCause().getMessage());
        verify(mockFastReader, times(1)).close();
    }

    /* -------------------------------------------------------------
     * Exception handling – checked non‑IOException (SQLException).
     * ------------------------------------------------------------- */
    @Test
    void close_WhenFastReaderThrowsSQLException_ThrowsJsonIoException() throws Exception {
        doThrow(new SQLException("sql error")).when(mockFastReader).close();
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> jsonReader.close(), "Expected JsonIoException when FastReader.close() throws SQLException");
        assertEquals("Unable to close input", thrown.getMessage());
        assertNotNull(thrown.getCause());
        assertTrue(thrown.getCause() instanceof SQLException);
        assertEquals("sql error", thrown.getCause().getMessage());
        verify(mockFastReader, times(1)).close();
    }

    /* -------------------------------------------------------------
     * Exception handling – NullPointerException.
     * ------------------------------------------------------------- */
    @Test
    void close_WhenFastReaderThrowsNullPointerException_ThrowsJsonIoException() throws Exception {
        doThrow(new NullPointerException("null")).when(mockFastReader).close();
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> jsonReader.close(), "Expected JsonIoException when FastReader.close() throws NullPointerException");
        assertEquals("Unable to close input", thrown.getMessage());
        assertNotNull(thrown.getCause());
        assertTrue(thrown.getCause() instanceof NullPointerException);
        assertEquals("null", thrown.getCause().getMessage());
        verify(mockFastReader, times(1)).close();
    }

    /* -------------------------------------------------------------
     * Error propagation – unchecked Error should NOT be wrapped.
     * ------------------------------------------------------------- */
    @Test
    void close_WhenFastReaderThrowsError_PropagatesErrorUnchanged() throws Exception {
        doThrow(new AssertionError("boom")).when(mockFastReader).close();
        AssertionError error = assertThrows(AssertionError.class, () -> jsonReader.close(), "Unchecked Errors must propagate unchanged");
        assertEquals("boom", error.getMessage());
        verify(mockFastReader, times(1)).close();
    }

    /* -------------------------------------------------------------
     * Null input handling – JsonReader instantiated with a null FastReader.
     * ------------------------------------------------------------- */
    @Test
    void close_WithNullFastReader_DoesNotThrow() throws Exception {
        injectFastReader(jsonReader, null);
        assertDoesNotThrow(() -> jsonReader.close(), "close() should safely handle a null FastReader reference");
    }

    /* -------------------------------------------------------------
     * Idempotent close – calling close() multiple times is safe.
     * ------------------------------------------------------------- */
    @Test
    void close_IdempotentMultipleCalls_NoExceptionAndCloseInvokedEachTime() throws Exception {
        jsonReader.close();
        jsonReader.close();
        verify(mockFastReader, times(2)).close();
    }
}
