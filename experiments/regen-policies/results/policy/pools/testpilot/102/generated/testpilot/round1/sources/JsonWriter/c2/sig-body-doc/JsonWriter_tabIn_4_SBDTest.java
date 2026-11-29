package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_tabIn_4_SBDTest {

    @Test
    public void testTabIn() throws Exception {
        // Arrange: a StringWriter to capture the output of JsonWriter
        StringWriter capture = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(capture);

        // Act: invoke the method under test
        jsonWriter.tabIn();

        // Assert: the writer should have written exactly one tab character
        assertEquals("\t", capture.toString());
    }
}
