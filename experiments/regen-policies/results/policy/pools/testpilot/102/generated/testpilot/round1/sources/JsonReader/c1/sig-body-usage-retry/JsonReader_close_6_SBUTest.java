package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.InputStream;
import java.io.IOException;
import org.mockito.Mockito;

public class JsonReader_close_6_SBUTest {

    @Test
    public void testClose() throws Exception {
        // Arrange – create a mock InputStream that throws an IOException on close()
        InputStream mockInput = Mockito.mock(InputStream.class);
        IOException ioException = new IOException("mock close failure");
        Mockito.doThrow(ioException).when(mockInput).close();

        // Build ReadOptions that use the mocked InputStream
        ReadOptions options = ReadOptions.builder()
                                         .inputStream(mockInput)
                                         .build();

        // Act – create the JsonReader with the mocked InputStream and invoke close()
        JsonReader jsonReader = new JsonReader(options);
        try {
            jsonReader.close();
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException e) {
            // Assert – verify the exception type, message and cause
            assertEquals("Unable to close input", e.getMessage());
            assertSame(ioException, e.getCause());
        }

        // Verify that the underlying InputStream's close() method was indeed called
        Mockito.verify(mockInput).close();
    }
}
