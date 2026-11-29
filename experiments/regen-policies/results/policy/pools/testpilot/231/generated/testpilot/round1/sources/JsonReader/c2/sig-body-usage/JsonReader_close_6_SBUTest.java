package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.Reader;

import static org.junit.Assert.fail;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class JsonReader_close_6_SBUTest {

    @Test
    public void testClose() throws Exception {
        // ---------- successful close ----------
        // Mock a Reader that closes without error
        Reader goodReader = Mockito.mock(Reader.class);
        JsonReader goodReaderWrapper = new JsonReader(goodReader);

        // invoke close and verify the underlying Reader was closed exactly once
        goodReaderWrapper.close();
        Mockito.verify(goodReader, Mockito.times(1)).close();

        // ---------- close that throws an exception ----------
        // Mock a Reader that throws IOException on close()
        Reader badReader = Mockito.mock(Reader.class);
        Mockito.doThrow(new IOException("boom")).when(badReader).close();

        JsonReader badReaderWrapper = new JsonReader(badReader);

        try {
            badReaderWrapper.close();
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException e) {
            // Verify the exception message and cause are as expected
            assertThat(e.getMessage(), containsString("Unable to close input"));
            assertThat(e.getCause(), instanceOf(IOException.class));
            assertThat(e.getCause().getMessage(), is("boom"));
        }
    }
}
