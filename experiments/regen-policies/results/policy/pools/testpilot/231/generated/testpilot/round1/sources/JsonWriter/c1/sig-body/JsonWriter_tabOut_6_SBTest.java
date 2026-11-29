package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@code JsonWriter#tabOut()} method.
 * The method is expected to write a single tab character to the underlying writer.
 */
public class JsonWriter_tabOut_6_SBTest {

    @Test
    public void testTabOut() throws Exception {
        // Create a JsonWriter instance via reflection (no public constructor is available)
        Constructor<JsonWriter> ctor = JsonWriter.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        JsonWriter writer = ctor.newInstance();

        // Replace the private 'out' field with a StringWriter we can inspect
        StringWriter sw = new StringWriter();
        Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(writer, sw);

        // Invoke the method under test
        writer.tabOut();

        // Verify that exactly one tab character was written
        assertEquals("\t", sw.toString());
    }
}
