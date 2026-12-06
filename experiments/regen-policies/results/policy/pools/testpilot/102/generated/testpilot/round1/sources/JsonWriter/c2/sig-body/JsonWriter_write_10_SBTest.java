package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonWriter_write_10_SBTest {

    @Test
    public void testWrite() {
        // Test writing a simple primitive value
        JsonWriter writer = new JsonWriter();
        writer.write(5);
        String json = writer.toString();
        assertEquals("5", json);

        // Test writing a null reference
        writer = new JsonWriter();
        writer.write(null);
        json = writer.toString();
        assertEquals("null", json);
    }
}
