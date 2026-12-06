package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabIn_4_SBDTest {

    @Test
    public void testTabIn() throws Exception {
        // Arrange: a ByteArrayOutputStream to capture the output of JsonWriter
        ByteArrayOutputStream capture = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(capture);

        // Act: invoke the method under test
        jsonWriter.tabIn();

        // Assert: the writer should have written exactly one tab character
        String result = new String(capture.toByteArray(), StandardCharsets.UTF_8);
        assertEquals("\t", result);
    }
}
