package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonWriter_getWriteOptions_1_STest {

    @Test
    public void testGetWriteOptions() {
        // Create a JsonWriter with the default constructor
        JsonWriter writer = new JsonWriter();

        // Retrieve the WriteOptions instance
        JsonWriter.WriteOptions optsFirst = writer.getWriteOptions();

        // The returned object must not be null
        assertNotNull("getWriteOptions() should never return null", optsFirst);

        // Subsequent calls must return the same instance (reference equality)
        JsonWriter.WriteOptions optsSecond = writer.getWriteOptions();
        assertSame("Multiple calls to getWriteOptions() must return the same instance",
                optsFirst, optsSecond);
    }
}
