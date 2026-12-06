package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.OutputStream;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.*;
import java.io.Writer;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class JsonWriter_close_Test {

    /**
     * Mocked OutputStream that will be wrapped by {@link JsonWriter}.
     */
    @Mock
    private OutputStream mockOutputStream;

    /**
     * Instance under test.
     */
    private JsonWriter writer;

    @BeforeEach
    void setupBeforeEach() {
        // JsonWriter creates its own Writer (FastWriter) that wraps an OutputStreamWriter.
        // Supplying the mocked OutputStream allows us to verify close behaviour.
        writer = new JsonWriter(mockOutputStream);
        // Supplying the mocked OutputStream allows us to verify that close() is delegated.
        writer = new JsonWriter(mockOutputStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure no interactions leak between tests.
        reset(mockOutputStream);
        // Reset mock interactions between tests.
        reset(mockOutputStream);
    }

    @Test
    void close_ShouldDelegateToUnderlyingWriter() throws IOException {
        // Act
        writer.close();
        // Assert – the mock OutputStream's close method should be invoked exactly once.
        verify(mockOutputStream, times(1)).close();
    }

    @Test
    void close_ShouldIgnoreExceptionsFromUnderlyingWriter()throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a mock Writer that throws IOException on close()
        // --------------------------------------------------------------------
        Writer mockWriter = mock(Writer.class);
        doThrow(new IOException("simulated writer failure")).when(mockWriter).close();
        // Use reflection to inject the mock Writer into the JsonWriter instance.
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(writer, mockWriter);
        // --------------------------------------------------------------------
        // Act & Assert – close() must not propagate the IOException
        // --------------------------------------------------------------------
        assertDoesNotThrow(() -> writer.close(), "JsonWriter.close() should swallow IOException from the underlying Writer");
        // Verify that close() was still invoked exactly once on the mock Writer.
        verify(mockWriter, times(1)).close();
    }
}