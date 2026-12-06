package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonWriter_write_10_SUTest {

    /** Simple POJO used for serialization */
    public static class Simple {
        public String foo = "bar";
        public int num = 42;
        // default constructor required by JsonWriter
        public Simple() {}
    }

    @Test
    public void testWrite() {
        // Arrange
        Simple obj = new Simple();

        // Act
        JsonWriter writer = new JsonWriter();   // create an instance
        writer.write(obj);                      // serialize the object
        String json = writer.toString();        // obtain the generated JSON

        // Assert – the JSON must contain the two fields with correct values
        assertNotNull("JsonWriter.write returned null", json);
        // JsonWriter may output fields in any order, so we check for both fragments
        assertThat(json, both(containsString("\"foo\":\"bar\""))
                         .and(containsString("\"num\":42")));
        // The output should start with '{' and end with '}'
        assertTrue("JSON should start with '{'", json.trim().startsWith("{"));
        assertTrue("JSON should end with '}'", json.trim().endsWith("}"));
    }
}
