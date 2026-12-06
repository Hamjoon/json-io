package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.io.OutputStream;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link JsonWriter#close()} method.
 */
public class JsonWriter_close_17_SUTest {

    @Test
    public void testClose() throws Exception {
        // Arrange – create a mock OutputStream and a JsonWriter that is configured to close the stream.
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        WriteOptions options = new WriteOptionsBuilder()
                                   .closeStream(true)   // ensure the writer will attempt to close the stream
                                   .build();
        JsonWriter writer = new JsonWriter(mockOut, options);

        // Act – close the writer.
        writer.close();

        // Assert – the underlying OutputStream's close method must have been invoked exactly once.
        Mockito.verify(mockOut, Mockito.times(1)).close();

        // Act again – calling close a second time should be a no‑op and must not attempt to close the stream again.
        writer.close();

        // Assert – still only one invocation of close on the underlying stream.
        Mockito.verify(mockOut, Mockito.times(1)).close();
    }
}
