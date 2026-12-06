package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.fail;
import java.io.InputStream;
import java.io.IOException;
import org.mockito.Mockito;

/**
 * Tests the {@link JsonReader#close()} method to ensure it closes the underlying
 * {@link InputStream} and that subsequent operations on the reader fail as expected.
 */
public class JsonReader_close_6_SUTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock InputStream that immediately reports EOF
        InputStream mockIn = Mockito.mock(InputStream.class);
        Mockito.when(mockIn.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenReturn(-1); // EOF

        // Create the JsonReader using the mocked stream
        JsonReader reader = new JsonReader(mockIn);

        // Act: close the JsonReader
        reader.close();

        // Assert: the underlying InputStream's close() method was invoked exactly once
        Mockito.verify(mockIn, Mockito.times(1)).close();

        // Assert: any further attempt to read from the closed JsonReader should fail
        try {
            reader.readObject(); // any read operation after close
            fail("Expected an exception when reading from a closed JsonReader");
        } catch (IllegalStateException | IOException expected) {
            // Expected path – the reader is closed
        }
    }
}
