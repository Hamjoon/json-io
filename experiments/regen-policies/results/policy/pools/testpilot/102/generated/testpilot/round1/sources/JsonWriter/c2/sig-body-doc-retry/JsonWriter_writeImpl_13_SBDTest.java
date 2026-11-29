package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link JsonWriter#writeImpl(Object, boolean)}.
 */
public class JsonWriter_writeImpl_13_SBDTest {

    @Test
    public void testWriteImpl() throws Exception {
        // -----------------------------------------------------------------
        // 1. Objects that must be written as the literal "null"
        // -----------------------------------------------------------------
        ByteArrayOutputStream baosNull = new ByteArrayOutputStream();
        JsonWriter writerNull = new JsonWriter(baosNull);
        // ProcessBuilder is one of the prohibited types listed in writeImpl
        writerNull.writeImpl(new ProcessBuilder(), true);
        assertEquals("null", baosNull.toString(StandardCharsets.UTF_8.name()));

        // -----------------------------------------------------------------
        // 2. Normal objects are written as proper JSON values
        // -----------------------------------------------------------------
        ByteArrayOutputStream baosInt = new ByteArrayOutputStream();
        JsonWriter writerInt = new JsonWriter(baosInt);
        writerInt.writeImpl(123, true);               // an Integer should be rendered as a JSON number
        assertEquals("123", baosInt.toString(StandardCharsets.UTF_8.name()));

        // -----------------------------------------------------------------
        // 3. Null reference is also rendered as "null"
        // -----------------------------------------------------------------
        ByteArrayOutputStream baosExplicitNull = new ByteArrayOutputStream();
        JsonWriter writerExplicitNull = new JsonWriter(baosExplicitNull);
        writerExplicitNull.writeImpl(null, false);
        assertEquals("null", baosExplicitNull.toString(StandardCharsets.UTF_8.name()));
    }
}
