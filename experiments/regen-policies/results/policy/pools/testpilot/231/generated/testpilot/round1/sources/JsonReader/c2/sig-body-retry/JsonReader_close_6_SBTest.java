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
        // ----------- Successful close scenario -----------
        Reader goodReader = Mockito.mock(Reader.class);
        // Build ReadOptions that wrap the mocked Reader
        ReadOptions goodOptions = ReadOptions.builder()
                                            .withReader(goodReader)
                                            .build();
        JsonReader jsonReader = new JsonReader(goodOptions);
        jsonReader.close();                                   // should close without error
        Mockito.verify(goodReader).close();                   // verify close was invoked

        // ----------- Exception handling scenario -----------
        Reader badReader = Mockito.mock(Reader.class);
        Mockito.doThrow(new IOException("boom")).when(badReader).close();

        // Build ReadOptions that wrap the bad mocked Reader
        ReadOptions badOptions = ReadOptions.builder()
                                           .withReader(badReader)
                                           .build();

        JsonReader jsonReaderWithBadInput = new JsonReader(badOptions);
        try {
            jsonReaderWithBadInput.close();
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException e) {
            // Verify the exception message and cause
            assertThat(e.getMessage(), Matchers.containsString("Unable to close input"));
            assertThat(e.getCause(), Matchers.instanceOf(IOException.class));
        }
    }
}
