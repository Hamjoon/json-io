package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.IOException;

import static org.junit.Assert.*;

public class JsonWriter_tabIn_4_SBTest {

    @Test
    public void testTabIn() throws IOException {
        // Arrange: a StringWriter to capture the output of JsonWriter
        StringWriter sink = new StringWriter();
        JsonWriter writer = new JsonWriter(sink);

        // Act: invoke the method under test
        writer.tabIn();

        // Assert: the writer should have written exactly one tab character
        assertEquals("\t", sink.toString());
    }
}
