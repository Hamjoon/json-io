package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentReader_6_SDTest {

    /** Simple dummy class used only for the test. */
    public static class Dummy {
        // no fields – the custom reader will ignore any JSON content
    }

    @Test
    public void testAddPermanentReader() {
        // sentinel value that the custom reader will return
        final String SENTINEL = "custom-reader-invoked";

        // create a custom JsonClassReader that always returns the sentinel
        JsonReader.JsonClassReader<Object> customReader = new JsonReader.JsonClassReader<Object>() {
            @Override
            public Object read(JsonReader reader, JsonObject jsonObject) {
                // we could inspect jsonObject here, but for the test we just return the sentinel
                return SENTINEL;
            }
        };

        // Register the custom reader permanently for Dummy.class
        ReadOptionsBuilder.addPermanentReader(Dummy.class, customReader);

        // Build a JSON string that refers to Dummy via the $type marker
        String json = "{\"$type\":\"" + Dummy.class.getName() + "\"}";

        // Read the JSON using JsonIo with default options (which should pick up the permanent reader)
        Object result = JsonIo.read(json, new ReadOptionsBuilder().build());

        // Verify that the custom reader was used and the sentinel value was returned
        assertEquals("The custom permanent reader should have been invoked", SENTINEL, result);
    }
}
