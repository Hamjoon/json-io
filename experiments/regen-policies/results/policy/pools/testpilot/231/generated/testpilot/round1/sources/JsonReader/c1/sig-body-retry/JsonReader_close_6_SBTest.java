package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.Reader;
import java.io.IOException;

public class JsonReader_close_6_SBTest {

    @Test
    public void testClose() {
        // ----------- happy path: input is closed without error -----------
        Reader goodReader = Mockito.mock(Reader.class);
        ReadOptions goodOptions = new ReadOptions().setReader(goodReader);
        JsonReader jsonReader = new JsonReader(goodOptions);
        jsonReader.close();
        // verify that close() was delegated to the underlying Reader
        Mockito.verify(goodReader).close();

        // ----------- error path: input.close() throws an exception ----------
        Reader badReader = Mockito.mock(Reader.class);
        Mockito.doThrow(new IOException("boom")).when(badReader).close();
        ReadOptions badOptions = new ReadOptions().setReader(badReader);
        JsonReader jsonReaderWithBadInput = new JsonReader(badOptions);
        try {
            jsonReaderWithBadInput.close();
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException e) {
            // ensure the wrapper exception contains the expected message and cause
            assertThat(e.getMessage(), Matchers.containsString("Unable to close input"));
            assertThat(e.getCause(), Matchers.instanceOf(IOException.class));
        }
    }
}
