package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.Reader;
import java.io.IOException;

public class JsonReader_close_5_SBTest {

    @Test
    public void testClose() throws Exception {
        // ---- Normal close: underlying Reader should be closed exactly once ----
        Reader goodReader = Mockito.mock(Reader.class);
        ReadOptions goodOpts = ReadOptions.builder()
                                          .withReader(goodReader)
                                          .build();
        JsonReader jsonReader = new JsonReader(goodOpts);
        jsonReader.close();
        Mockito.verify(goodReader, Mockito.times(1)).close();

        // ---- Exceptional close: IOException should be wrapped in JsonIoException ----
        Reader badReader = Mockito.mock(Reader.class);
        Mockito.doThrow(new IOException("boom")).when(badReader).close();

        ReadOptions badOpts = ReadOptions.builder()
                                         .withReader(badReader)
                                         .build();
        JsonReader jsonReaderWithBadReader = new JsonReader(badOpts);
        try {
            jsonReaderWithBadReader.close();
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException e) {
            // Verify the message and the cause
            assertEquals("Unable to close input", e.getMessage());
            assertTrue(e.getCause() instanceof IOException);
            assertEquals("boom", e.getCause().getMessage());
        }
    }
}
