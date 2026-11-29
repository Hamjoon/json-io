package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests for {@link JsonWriter#writeObject(Object, boolean, boolean)}.
 */
public class JsonWriter_writeObject_15_SBDTest {

    /** Simple POJO used for testing. */
    public static class Simple {
        public int x = 5;
        public String y = "test";
    }

    @Test
    public void testWriteObject() throws IOException {
        // Arrange – a StringWriter to capture JSON output and a JsonWriter instance.
        StringWriter sw = new StringWriter();
        JsonWriter writer = new JsonWriter(sw);

        Simple obj = new Simple();

        // Act – write the object with type information and full object (not bodyOnly).
        writer.writeObject(obj, true, false);
        writer.flush(); // ensure all data is written
        String jsonWithType = sw.toString();

        // Assert – the output must start with '{' and end with '}' and contain the @type field.
        assertThat(jsonWithType, startsWith("{"));
        assertThat(jsonWithType, endsWith("}"));
        assertThat(jsonWithType, containsString("\"@type\":\"" + Simple.class.getName() + "\""));
        assertThat(jsonWithType, containsString("\"x\":5"));
        assertThat(jsonWithType, containsString("\"y\":\"test\""));

        // Act – write the same object but without type information and bodyOnly = true.
        sw.getBuffer().setLength(0); // clear the StringWriter
        writer.writeObject(obj, false, true);
        writer.flush();
        String jsonBodyOnly = sw.toString();

        // Assert – bodyOnly should omit the surrounding braces and the @type field.
        assertThat(jsonBodyOnly, not(startsWith("{")));
        assertThat(jsonBodyOnly, not(containsString("@type")));
        // The fields should still be present, separated by commas.
        assertThat(jsonBodyOnly, both(containsString("\"x\":5")).and(containsString("\"y\":\"test\"")));
    }
}
