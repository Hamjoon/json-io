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
        // 1. Default behaviour (null WriteOptions) – the stream remains open.
        // -----------------------------------------------------------------
        ByteArrayOutputStream defaultOut = new ByteArrayOutputStream();

        // first write – should succeed
        JsonIo.toJson(defaultOut, "first", null);
        String json1 = defaultOut.toString();
        assertTrue("JSON output should contain the quoted string \"first\"",
                json1.contains("\"first\""));

        // second write on the same stream – should also succeed because the
        // default behaviour does NOT close the stream.
        JsonIo.toJson(defaultOut, "second", null);
        String json2 = defaultOut.toString();
        assertTrue("JSON output should now also contain the quoted string \"second\"",
                json2.contains("\"second\""));
        // ordering check
        assertTrue("First fragment should precede second fragment",
                json2.indexOf("\"first\"") < json2.indexOf("\"second\""));

        // after we manually close the stream, any further write must fail
        try {
            defaultOut.close();
        } catch (IOException ignored) {
        }
        try {
            JsonIo.toJson(defaultOut, "third", null);
            fail("Expected an exception because the stream has been manually closed");
        } catch (Exception e) {
            assertTrue("Exception should indicate a closed stream",
                    e.getMessage().toLowerCase().contains("closed"));
        }

        // -----------------------------------------------------------------
        // 2. WriteOptions with closeStream(true) – the stream is closed after each write.
        // -----------------------------------------------------------------
        ByteArrayOutputStream closeOut = new ByteArrayOutputStream();
        WriteOptions closeOpts = new WriteOptionsBuilder()
                .closeStream(true)   // explicitly close after each write
                .build();

        // first write – should succeed
        JsonIo.toJson(closeOut, "alpha", closeOpts);
        String closeJson1 = closeOut.toString();
        assertTrue(closeJson1.contains("\"alpha\""));

        // second write – should throw because the stream was closed by the first call
        try {
            JsonIo.toJson(closeOut, "beta", closeOpts);
            fail("Expected an exception because the stream should have been closed by the previous write");
        } catch (Exception e) {
            assertTrue("Exception should indicate a closed stream",
                    e.getMessage().toLowerCase().contains("closed"));
        }

        // -----------------------------------------------------------------
        // 3. WriteOptions with closeStream(false) – the stream stays open,
        //    allowing multiple writes.
        // -----------------------------------------------------------------
        ByteArrayOutputStream multiOut = new ByteArrayOutputStream();
        WriteOptions keepOpenOpts = new WriteOptionsBuilder()
                .closeStream(false)   // keep the stream open
                .build();

        JsonIo.toJson(multiOut, "gamma", keepOpenOpts);
        JsonIo.toJson(multiOut, 42, keepOpenOpts);
        // manually close now that we are done
        try {
            multiOut.close();
        } catch (IOException ignored) {
        }

        String combinedJson = multiOut.toString();
        // The output should contain both JSON fragments in order
        assertTrue("Combined JSON should contain the first string", combinedJson.contains("\"gamma\""));
        assertTrue("Combined JSON should contain the second integer", combinedJson.contains("42"));
        // Ensure ordering: the first fragment appears before the second
        assertTrue("First JSON fragment should precede the second",
                combinedJson.indexOf("\"gamma\"") < combinedJson.indexOf("42"));
    }
}
