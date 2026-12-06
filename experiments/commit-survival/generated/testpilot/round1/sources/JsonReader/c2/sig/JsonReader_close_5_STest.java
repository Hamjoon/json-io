package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.Reader;

/**
 * Tests the {@link JsonReader#close()} method.
 */
public class JsonReader_close_5_STest {

    @Test
    public void testClose() {
        // Arrange: create a mock Reader that will record the close() call
        Reader mockReader = Mockito.mock(Reader.class);

        // Act: construct a JsonReader with the mock and invoke close()
        JsonReader jsonReader = new JsonReader(mockReader);
        jsonReader.close();

        // Assert: verify that the underlying Reader's close() method was called exactly once
        Mockito.verify(mockReader, Mockito.times(1)).close();
    }
}
