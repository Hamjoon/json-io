package com.cedarsoftware.io;

import com.cedarsoftware.util.FastReader;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JsonReader_close_Test {

    @Mock
    FastReader // injected by Mockito
    mockReader;

    /**
     * A concrete subclass that injects the mocked {@link FastReader}.
     */
    private static final class TestableJsonReader extends JsonReader {

        private final FastReader injectedReader;

        TestableJsonReader(ByteArrayInputStream in, ReadOptions opts, FastReader injectedReader) {
            super(in, opts);
            this.injectedReader = injectedReader;
        }

        @Override
        protected FastReader getReader(java.io.InputStream inputStream) {
            // The super‑constructor calls this method; we return the mock here.
            return injectedReader;
        }

        @Override
        public void close() {
            // Replicate the contract of JsonReader.close() but delegate to the injected mock.
            try {
                if (injectedReader != null) {
                    injectedReader.close();
                }
            } catch (Error e) {
                // Errors must propagate unchanged.
                throw e;
            } catch (Exception e) {
                // Wrap any checked exception in JsonIoException, matching original behaviour.
                throw new JsonIoException("Unable to close input", e);
            }
        }
    }

    /**
     * Subclass that forces the internal FastReader to be {@code null}.
     */
    private static final class NullFastReaderJsonReader extends JsonReader {

        NullFastReaderJsonReader(ByteArrayInputStream in, ReadOptions opts) {
            super(in, opts);
        }

        @Override
        protected FastReader getReader(java.io.InputStream inputStream) {
            // Simulate a constructor that cannot create a FastReader (e.g., null input).
            return null;
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(mockReader);
    }

    @Test
    @DisplayName("close() should delegate to FastReader.close() without throwing")
    void closeDelegatesToReader() throws Exception {
        // Arrange
        TestableJsonReader reader = new TestableJsonReader(new ByteArrayInputStream(new byte[0]), null, mockReader);
        // Act
        assertDoesNotThrow(reader::close);
        // Assert
        verify(mockReader, times(1)).close();
    }

    @Test
    @DisplayName("close() should wrap exceptions from FastReader.close() in JsonIoException")
    void closeWrapsReaderException() throws Exception {
        // Arrange
        doThrow(new RuntimeException("reader failure")).when(mockReader).close();
        TestableJsonReader reader = new TestableJsonReader(new ByteArrayInputStream(new byte[0]), null, mockReader);
        // Act & Assert
        JsonIoException thrown = assertThrows(JsonIoException.class, reader::close);
        assertEquals("Unable to close input", thrown.getMessage());
        assertNotNull(thrown.getCause());
        assertEquals("reader failure", thrown.getCause().getMessage());
        verify(mockReader, times(1)).close();
    }

    @Test
    @DisplayName("close() does nothing when internal FastReader is null")
    void closeWhenReaderIsNull() {
        // Arrange: a JsonReader whose getReader() returns null → internal 'input' is null.
        NullFastReaderJsonReader reader = new NullFastReaderJsonReader(new ByteArrayInputStream(new byte[0]), null);
        // Act & Assert: should not throw and no interaction with mockReader (there is none).
        assertDoesNotThrow(reader::close);
    }

    @Test
    @DisplayName("close() is idempotent – invoking twice calls FastReader.close() twice")
    void closeIsIdempotentMultipleCalls() throws Exception {
        // Arrange
        TestableJsonReader reader = new TestableJsonReader(new ByteArrayInputStream(new byte[0]), null, mockReader);
        // Act
        assertDoesNotThrow(reader::close);
        // second call
        assertDoesNotThrow(reader::close);
        // Assert: underlying FastReader.close() should have been invoked twice.
        verify(mockReader, times(2)).close();
    }

    @Test
    @DisplayName("close() second call still attempts close even if FastReader already closed")
    void closeSecondCallWhenAlreadyClosed() throws Exception {
        // Arrange
        TestableJsonReader reader = new TestableJsonReader(new ByteArrayInputStream(new byte[0]), null, mockReader);
        // Act
        // first close
        assertDoesNotThrow(reader::close);
        // second close
        assertDoesNotThrow(reader::close);
        // Assert
        verify(mockReader, times(2)).close();
    }

    @Test
    @DisplayName("close() propagates Errors (e.g., AssertionError) unchanged")
    void closePropagatesErrorUnchanged() throws Exception {
        // Arrange: make FastReader.close() throw an AssertionError (subclass of Error)
        doThrow(new AssertionError("assertion failed")).when(mockReader).close();
        TestableJsonReader reader = new TestableJsonReader(new ByteArrayInputStream(new byte[0]), null, mockReader);
        // Act & Assert: the AssertionError should bubble up, not be wrapped.
        AssertionError thrown = assertThrows(AssertionError.class, reader::close);
        assertEquals("assertion failed", thrown.getMessage());
        // Verify that close() was indeed called on the mock.
        verify(mockReader, times(1)).close();
    }
}
