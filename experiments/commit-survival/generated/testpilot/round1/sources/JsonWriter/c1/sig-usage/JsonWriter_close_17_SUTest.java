package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.io.Writer;
import static org.mockito.Mockito.*;

public class JsonWriter_close_17_SUTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock Writer and configure WriteOptions to close the stream
        Writer mockWriter = mock(Writer.class);
        WriteOptions options = new WriteOptionsBuilder()
                                    .closeStream(true)   // ensure JsonWriter is supposed to close the underlying writer
                                    .build();

        JsonWriter jsonWriter = new JsonWriter(mockWriter, options);

        // Act: invoke close on the JsonWriter
        jsonWriter.close();

        // Assert: the underlying Writer's close method was called exactly once
        verify(mockWriter, times(1)).close();
    }
}
