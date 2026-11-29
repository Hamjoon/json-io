package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.Assert.*;

public class JsonIo_toJson_2_SDTest {

    @Test
    public void testToJson() {
        // -----------------------------------------------------------------
        // 1. Verify that the default behaviour (null WriteOptions) writes the
        //    JSON and then closes the stream – a second write must fail.
        // -----------------------------------------------------------------
        ByteArrayOutputStream defaultOut = new ByteArrayOutputStream();
        String firstObject = "first";

        // default options (null) – stream should be closed after the call
        JsonIo.toJson(defaultOut, firstObject, null);
        String json1 = defaultOut.toString();
        assertTrue("JSON output should contain the quoted string", json1.contains("\"first\""));

        // Attempting a second write on the same stream must throw an IOException
        try {
            JsonIo.toJson(defaultOut, "second", null);
            fail("Expected IOException because the stream should be closed after the first write");
        } catch (Exception e) {
            // JsonIo wraps the IOException in a JsonIoException; we only need to know that
            // something went wrong because the stream is closed.
            assertTrue("Exception should indicate a closed stream",
                    e.getMessage().toLowerCase().contains("closed"));
        }

        // -----------------------------------------------------------------
        // 2. Verify that using WriteOptions with closeStream(false) keeps the
        //    stream open, allowing multiple objects to be written sequentially.
        // -----------------------------------------------------------------
        ByteArrayOutputStream multiOut = new ByteArrayOutputStream();
        WriteOptions opts = new WriteOptionsBuilder()
                .closeStream(false)   // keep the stream open
                .build();

        JsonIo.toJson(multiOut, "alpha", opts);
        JsonIo.toJson(multiOut, 42, opts);
        // Manually close the stream now that we are done
        try {
            multiOut.close();
        } catch (IOException ignored) {
        }

        String combinedJson = multiOut.toString();
        // The output should contain both JSON fragments in order
        assertTrue("Combined JSON should contain the first string", combinedJson.contains("\"alpha\""));
        assertTrue("Combined JSON should contain the second integer", combinedJson.contains("42"));
        // Ensure ordering: the first fragment appears before the second
        assertTrue("First JSON fragment should precede the second",
                combinedJson.indexOf("\"alpha\"") < combinedJson.indexOf("42"));
    }
}
