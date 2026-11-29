package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_SBTest {

    @Test
    public void testTabOut() {
        // Arrange – a StringWriter to capture the output of JsonWriter
        StringWriter stringWriter = new StringWriter();

        // JsonWriter provides a public constructor that accepts a Writer.
        // Use it directly – no reflection needed.
        JsonWriter writer = new JsonWriter(stringWriter);

        // Act – invoke the method under test
        writer.tabOut();

        // Assert – tabOut should have written a single tab character to the underlying writer
        assertEquals("tabOut() should emit a single tab character", "\t", stringWriter.toString());
    }
}
