// Use this package and copy the imports your test needs.
package com.cedarsoftware.io;

// com.cedarsoftware.io.JsonWriter
// public void flush()
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.Writer;
import static org.mockito.Mockito.*;

public class JsonWriter_flush_16_STest {

    @Test
    public void testFlush() throws Exception {
        // Arrange: create a mock Writer that JsonWriter will delegate to
        Writer mockWriter = mock(Writer.class);

        // Act: construct JsonWriter with the mock and invoke flush()
        JsonWriter jsonWriter = new JsonWriter(mockWriter);
        jsonWriter.flush();

        // Assert: verify that the underlying Writer's flush() was called exactly once
        verify(mockWriter, times(1)).flush();
    }
}
