package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;

/**
 * Tests for {@link JsonWriter#getWriteOptions()}.
 */
public class JsonWriter_getWriteOptions_1_STest {

    @Test
    public void testGetWriteOptions() throws Exception {
        // Try to obtain a JsonWriter instance.  JsonWriter has a no‑arg constructor in the
        // library, but older versions required a StringBuilder.  We handle both cases.
        JsonWriter writer;
        try {
            Constructor<JsonWriter> ctor = JsonWriter.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            writer = ctor.newInstance();
        } catch (NoSuchMethodException e) {
            // Fallback to the (StringBuilder) constructor that exists in some releases.
            Constructor<JsonWriter> ctor = JsonWriter.class.getDeclaredConstructor(StringBuilder.class);
            ctor.setAccessible(true);
            writer = ctor.newInstance(new StringBuilder());
        }

        // The WriteOptions object should never be null.
        Object opts1 = writer.getWriteOptions();
        assertNotNull("JsonWriter#getWriteOptions() must return a non‑null object", opts1);

        // Subsequent calls must return the same instance (the writer holds a single options object).
        Object opts2 = writer.getWriteOptions();
        assertSame("JsonWriter#getWriteOptions() must return the same instance on repeated calls",
                opts1, opts2);
    }
}
