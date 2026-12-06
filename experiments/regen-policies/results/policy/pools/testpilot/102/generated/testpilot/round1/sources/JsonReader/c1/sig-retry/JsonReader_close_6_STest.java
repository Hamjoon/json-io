package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.Reader;

/**
 * Tests the {@link JsonReader#close()} method.
 */
public class JsonReader_close_6_STest {

    @Test
    public void testClose() throws Exception {
        // Create a mock Reader that pretends to be an empty source.
        Reader mockReader = Mockito.mock(Reader.class);
        // The JsonReader may call read() or read(char[],int,int); make them return EOF.
        Mockito.when(mockReader.read()).thenReturn(-1);
        Mockito.when(mockReader.read(Mockito.any(char[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenReturn(-1);

        // Build ReadOptions that wrap the mocked Reader.
        ReadOptions options = new ReadOptions();
        options.setReader(mockReader);

        // Construct the JsonReader with the ReadOptions.
        JsonReader jsonReader = new JsonReader(options);

        // Close the JsonReader – this should close the underlying Reader.
        jsonReader.close();

        // Verify that the underlying Reader's close() method was invoked exactly once.
        Mockito.verify(mockReader, Mockito.times(1)).close();

        // After closing, any further attempt to read should fail.
        try {
            // The generic readObject method requires a Type; we use Object.class.
            jsonReader.readObject(Object.class);
            fail("Expected an exception when reading after close()");
        } catch (IllegalStateException | IOException expected) {
            // Expected path – JsonReader should refuse further reads after being closed.
        }
    }
}
