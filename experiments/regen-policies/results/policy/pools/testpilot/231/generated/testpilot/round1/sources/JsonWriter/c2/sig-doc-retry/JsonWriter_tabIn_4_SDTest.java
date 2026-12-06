package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabIn_4_SDTest {

    @Test
    public void testTabIn() throws Exception {
        // Arrange – a JsonWriter that pretty‑prints (uses indentation)
        ByteArrayOutputStream sink = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(sink, true);   // true → pretty‑print mode

        // Act – increase indentation then decrease it
        writer.tabOut();   // should write a newline followed by some spaces
        writer.tabIn();    // should write a newline followed by fewer (or no) spaces

        // Convert the written bytes to a String
        String out = sink.toString(StandardCharsets.UTF_8.name());

        // The output must contain two newline characters
        int firstNL = out.indexOf('\n');
        int secondNL = out.indexOf('\n', firstNL + 1);
        assertTrue("Expected at least two newlines in output", firstNL >= 0 && secondNL > firstNL);

        // Count the spaces after each newline
        int spacesAfterFirst = secondNL - firstNL - 1;               // chars between the two newlines
        int spacesAfterSecond = out.length() - secondNL - 1;        // chars after the second newline

        // The first newline (after tabOut) must be followed by more spaces than the second (after tabIn)
        assertTrue("tabIn should reduce indentation", spacesAfterFirst > spacesAfterSecond);
    }
}
