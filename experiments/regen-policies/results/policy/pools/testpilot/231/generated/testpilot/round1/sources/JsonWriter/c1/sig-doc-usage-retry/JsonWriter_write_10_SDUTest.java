package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link JsonWriter#write(Object)} method.
 */
public class JsonWriter_write_10_SDUTest {

    /** Simple POJO used for JSON serialization testing. */
    public static class SimpleBean {
        public int x;
        public String y;

        public SimpleBean(int x, String y) {
            this.x = x;
            this.y = y;
        }
    }

    @Test
    public void testWrite() {
        // Arrange: create a bean with known values
        SimpleBean bean = new SimpleBean(42, "hello");

        // Act: serialize the bean to JSON using JsonWriter.write(Object)
        JsonWriter writer = new JsonWriter();   // create an instance
        writer.write(bean);                     // write the object
        String json = writer.toString();        // obtain the generated JSON

        // Assert: the JSON string should contain the type metadata and the bean's fields
        assertNotNull("JsonWriter.write returned null", json);
        assertThat(json,
                Matchers.allOf(
                        // type information is always emitted by json‑io
                        Matchers.containsString("@type"),
                        // field 'x' with its numeric value
                        Matchers.containsString("\"x\":42"),
                        // field 'y' with its string value (quotes escaped in JSON)
                        Matchers.containsString("\"y\":\"hello\"")
                ));
    }
}
