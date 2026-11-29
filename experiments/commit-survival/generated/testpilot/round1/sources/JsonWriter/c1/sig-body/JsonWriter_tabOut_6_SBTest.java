package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.IOException;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_SBTest {

    @Test
    public void testTabOut() throws IOException {
        // Arrange: a StringWriter to capture the output of JsonWriter
        StringWriter sink = new StringWriter();
        JsonWriter writer = new JsonWriter(sink);

        // Act: invoke the method under test
        writer.tabOut();

        // Assert: the writer should have emitted a single tab character
        assertEquals("\t", sink.toString());
    }
}
