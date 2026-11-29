package com.cedarsoftware.io;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.Reader;

/**
 * Tests the {@link JsonReader#close()} method.
 */
public class JsonReader_close_5_STest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock Reader that JsonReader will wrap.
        Reader mockReader = Mockito.mock(Reader.class);

        // Act: instantiate JsonReader with a ReadOptions that contains the mock Reader and close it.
        JsonReader jsonReader = new JsonReader(new ReadOptions(mockReader));
        jsonReader.close();

        // Assert: the underlying Reader's close() method must have been invoked exactly once.
        Mockito.verify(mockReader, Mockito.times(1)).close();

        // Act again: calling close a second time should be a no‑op and must not invoke close again.
        jsonReader.close();

        // Assert: still only one invocation on the underlying Reader.
        Mockito.verify(mockReader, Mockito.times(1)).close();
    }
}
