package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.io.InputStream;

import static org.mockito.Mockito.*;

public class JsonReader_close_6_SUTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock InputStream that JsonReader will wrap
        InputStream mockInput = mock(InputStream.class);

        // Build ReadOptions that use the mocked InputStream
        ReadOptions options = ReadOptions.builder()
                                         .inputStream(mockInput)
                                         .build();

        // Act: construct JsonReader and invoke close()
        JsonReader jsonReader = new JsonReader(options);
        jsonReader.close();

        // Assert: verify that the underlying InputStream was closed exactly once
        verify(mockInput, times(1)).close();

        // Act again: call close a second time to ensure idempotence
        jsonReader.close();

        // Assert: no additional close calls should have been made
        verify(mockInput, times(1)).close();
    }
}
