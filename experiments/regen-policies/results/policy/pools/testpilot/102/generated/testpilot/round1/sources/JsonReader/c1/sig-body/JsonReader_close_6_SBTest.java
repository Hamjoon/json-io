package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.Reader;
import java.io.IOException;

public class JsonReader_close_6_SBTest {

    @Test
    public void testClose() throws Exception {
        // ----- normal close path -----
        Reader goodReader = Mockito.mock(Reader.class);
        JsonReader reader = new JsonReader(goodReader);
        reader.close();
        // verify that the underlying Reader's close() was invoked
        Mockito.verify(goodReader).close();

        // ----- exceptional close path -----
        Reader badReader = Mockito.mock(Reader.class);
        Mockito.doThrow(new IOException("boom")).when(badReader).close();

        JsonReader badJsonReader = new JsonReader(badReader);
        try {
            badJsonReader.close();
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException e) {
            // ensure the wrapper message is correct and the cause is the original IOException
            assertThat(e.getMessage(), Matchers.containsString("Unable to close input"));
            assertThat(e.getCause(), Matchers.instanceOf(IOException.class));
        }
    }
}
