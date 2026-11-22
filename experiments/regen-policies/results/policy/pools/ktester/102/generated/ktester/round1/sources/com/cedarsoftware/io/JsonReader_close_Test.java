package com.cedarsoftware.io;

import com.cedarsoftware.util.FastReader;
import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.sql.SQLException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonReader_close_Test {

    @Mock
    private FastReader mockFastReader;

    private JsonReader readerUnderTest;

    /**
     * Concrete subclass that overrides {@code getReader} so that the
     * {@code FastReader} used by {@link JsonReader} can be supplied by the test.
     */
    private static final class TestJsonReader extends JsonReader {

        private final FastReader injectedReader;

        TestJsonReader(FastReader injectedReader) {
            // The super‑constructor requires an InputStream and ReadOptions.
            // The stream is never read because we override getReader().
            super(new ByteArrayInputStream(new byte[0]), new ReadOptionsBuilder().build());
            this.injectedReader = injectedReader;
        }

        @Override
        protected FastReader getReader(java.io.InputStream inputStream) {
            // Return the mock instead of creating a real FastReader.
            return injectedReader;
        }
    }

    /**
     * Subclass that returns {@code null} from {@code getReader} to simulate a
     * JsonReader whose internal {@code FastReader} is {@code null}.
     */
    private static final class NullFastReaderJsonReader extends JsonReader {

        NullFastReaderJsonReader() {
            super(new ByteArrayInputStream(new byte[0]), new ReadOptionsBuilder().build());
        }

        @Override
        protected FastReader getReader(java.io.InputStream inputStream) {
            // simulate missing FastReader
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh JsonReader that will use the mocked FastReader.
        readerUnderTest = new TestJsonReader(mockFastReader);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure no unexpected interactions with the mock.
        verifyNoMoreInteractions(mockFastReader);
    }

    /**
     * Supplies different exception instances that {@code FastReader.close()}
     * might throw. The test verifies that each is wrapped correctly.
     */
    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(Arguments.of(new IOException("IO failure")), Arguments.of(new RuntimeException("Runtime failure")), Arguments.of(new SQLException("SQL failure")));
    }

    @Test
    void close_callsFastReaderClose() {
        // Act
        readerUnderTest.close();
        // Assert – the mock's close() must have been invoked exactly once.
        verify(mockFastReader, times(1)).close();
    }

//     @Test
//     void close_wrapsExceptionInJsonIoException() {
//         // Arrange – make the mock throw the supplied exception when close() is called.
//         doThrow(exceptionToThrow).when(mockFastReader).close();
//         // Act & Assert
//         JsonIoException thrown = assertThrows(JsonIoException.class, () -> readerUnderTest.close(), "Expected JsonIoException to be thrown");
//         assertEquals("Unable to close input", thrown.getMessage(), "Exception message must match the one defined in JsonReader.close()");
//         assertSame(exceptionToThrow, thrown.getCause(), "The original exception must be preserved as the cause");
//         // Verify that close() was attempted exactly once.
//         verify(mockFastReader, times(1)).close();
//     }

    /* -------------------------------------------------------------
     *  Null FastReader – close() should be a no‑op and not throw
     * ------------------------------------------------------------- */
    @Test
    void close_whenFastReaderIsNull_completesSilently() {
        JsonReader nullReader = new NullFastReaderJsonReader();
        // No exception should be thrown even though the internal FastReader is null.
        assertDoesNotThrow(nullReader::close);
    }

    /* -------------------------------------------------------------
     *  Idempotent close – calling close() multiple times should be safe
     * ------------------------------------------------------------- */
    @Test
    void close_isIdempotent() {
        // First call – should close the underlying FastReader.
        readerUnderTest.close();
        // Second call – FastReader.close() may be called again; no exception expected.
        readerUnderTest.close();
        // Verify that close() was invoked twice on the mock.
        verify(mockFastReader, times(2)).close();
    }
}