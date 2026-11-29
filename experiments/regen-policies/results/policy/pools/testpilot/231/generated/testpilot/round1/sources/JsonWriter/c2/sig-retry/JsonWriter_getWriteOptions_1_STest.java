package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;

public class JsonWriter_getWriteOptions_1_STest {

    @Test
    public void testGetWriteOptions() {
        // JsonWriter requires an OutputStream; use a dummy one.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);

        // The WriteOptions class is not public, so treat the result as Object.
        Object optsFirst = writer.getWriteOptions();

        // The returned object must not be null.
        assertNotNull("getWriteOptions() should never return null", optsFirst);

        // Subsequent calls must return the same instance (reference equality).
        Object optsSecond = writer.getWriteOptions();
        assertSame(
                "Multiple calls to getWriteOptions() must return the same instance",
                optsFirst,
                optsSecond
        );
    }
}
