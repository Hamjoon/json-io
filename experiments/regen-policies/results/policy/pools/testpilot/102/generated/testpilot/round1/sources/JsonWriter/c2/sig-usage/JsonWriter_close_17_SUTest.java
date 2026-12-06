package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import static org.mockito.Mockito.*;

public class JsonWriter_close_17_SUTest {

    @Test
    public void testClose() throws Exception {
        // ------------------------------------------------------------
        // Scenario 1 – closeStream option is true → underlying stream must be closed
        // ------------------------------------------------------------
        OutputStream outCloseTrue = spy(new ByteArrayOutputStream());
        WriteOptions optsCloseTrue = new WriteOptionsBuilder()
                .closeStream(true)          // ask JsonWriter to close the stream
                .build();

        JsonWriter writerCloseTrue = new JsonWriter(outCloseTrue, optsCloseTrue);
        writerCloseTrue.close();               // invoke the method under test

        // verify that close() was delegated to the underlying OutputStream
        verify(outCloseTrue, times(1)).close();

        // ------------------------------------------------------------
        // Scenario 2 – closeStream option is false → underlying stream must NOT be closed
        // ------------------------------------------------------------
        OutputStream outCloseFalse = spy(new ByteArrayOutputStream());
        WriteOptions optsCloseFalse = new WriteOptionsBuilder()
                .closeStream(false)         // ask JsonWriter NOT to close the stream
                .build();

        JsonWriter writerCloseFalse = new JsonWriter(outCloseFalse, optsCloseFalse);
        writerCloseFalse.close();              // invoke the method under test

        // verify that close() was NOT delegated to the underlying OutputStream
        verify(outCloseFalse, never()).close();
    }
}
