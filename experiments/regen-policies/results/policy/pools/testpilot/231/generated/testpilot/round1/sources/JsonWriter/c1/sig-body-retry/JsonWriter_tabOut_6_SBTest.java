package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Tests the {@code JsonWriter#tabOut()} method.
 * The method is expected to write a single tab character to the underlying writer.
 */
public class JsonWriter_tabOut_6_SBTest {

    @Test
    public void testTabOut() throws Exception {
        // JsonWriter does not have a no‑arg constructor; use the constructor that accepts a Writer.
        Constructor<JsonWriter> ctor = JsonWriter.class.getDeclaredConstructor(Writer.class);
        ctor.setAccessible(true);

        // Use a StringWriter so we can inspect the output.
        StringWriter sw = new StringWriter();
        JsonWriter writer = ctor.newInstance(sw);

        // The tabOut method is not public; make it accessible via reflection.
        Method tabOut = JsonWriter.class.getDeclaredMethod("tabOut");
        tabOut.setAccessible(true);
        tabOut.invoke(writer);

        // Verify that exactly one tab character was written.
        assertEquals("\t", sw.toString());
    }
}
