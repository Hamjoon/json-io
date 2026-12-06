package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;

/**
 * Tests for {@link JsonWriter#writeImpl(Object, boolean)}.
 */
public class JsonWriter_writeImpl_13_SBDTest {

    @Test
    public void testWriteImpl() throws Exception {
        // -----------------------------------------------------------------
        // 1. Objects that must be written as the literal "null"
        // -----------------------------------------------------------------
        StringWriter swNull = new StringWriter();
        JsonWriter writerNull = new JsonWriter(swNull);
        // ProcessBuilder is one of the prohibited types listed in writeImpl
        writerNull.writeImpl(new ProcessBuilder(), true);
        assertEquals("null", swNull.toString());

        // -----------------------------------------------------------------
        // 2. Normal objects are written as proper JSON values
        // -----------------------------------------------------------------
        StringWriter swInt = new StringWriter();
        JsonWriter writerInt = new JsonWriter(swInt);
        writerInt.writeImpl(123, true);               // an Integer should be rendered as a JSON number
        assertEquals("123", swInt.toString());

        // -----------------------------------------------------------------
        // 3. Null reference is also rendered as "null"
        // -----------------------------------------------------------------
        StringWriter swExplicitNull = new StringWriter();
        JsonWriter writerExplicitNull = new JsonWriter(swExplicitNull);
        writerExplicitNull.writeImpl(null, false);
        assertEquals("null", swExplicitNull.toString());
    }
}
