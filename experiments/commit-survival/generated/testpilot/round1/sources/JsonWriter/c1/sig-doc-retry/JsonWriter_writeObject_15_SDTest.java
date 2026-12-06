package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonWriter#writeObject(Object, boolean, boolean)}.
 */
public class JsonWriter_writeObject_15_SDTest {

    /** Simple POJO used for serialization tests. */
    public static class Person {
        public String name;
        public int age;

        public Person() { }               // needed for reflection‑based serialization
        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testWriteObject() throws IOException {
        // --------------------------------------------------------------------
        // 1. Serialize with type information and full object (no bodyOnly)
        // --------------------------------------------------------------------
        Person p = new Person("Alice", 30);
        ByteArrayOutputStream baosFull = new ByteArrayOutputStream();
        JsonWriter writerFull = new JsonWriter(baosFull);
        writerFull.writeObject(p, true, false);
        String jsonFull = baosFull.toString(StandardCharsets.UTF_8.name());

        // The JSON must contain the @type field, the name and age fields,
        // and be wrapped in braces because bodyOnly == false.
        assertThat(jsonFull, Matchers.containsString("@type"));
        assertThat(jsonFull, Matchers.containsString("\"name\":\"Alice\""));
        assertThat(jsonFull, Matchers.containsString("\"age\":30"));
        assertTrue("Full JSON should start with '{' and end with '}'",
                jsonFull.trim().startsWith("{") && jsonFull.trim().endsWith("}"));

        // --------------------------------------------------------------------
        // 2. Serialize without type information and bodyOnly == true
        // --------------------------------------------------------------------
        ByteArrayOutputStream baosBody = new ByteArrayOutputStream();
        JsonWriter writerBody = new JsonWriter(baosBody);
        writerBody.writeObject(p, false, true);
        String jsonBody = baosBody.toString(StandardCharsets.UTF_8.name());

        // No @type field must be present.
        assertThat(jsonBody, Matchers.not(Matchers.containsString("@type")));

        // Body‑only output must contain the fields but must NOT be wrapped in braces.
        assertThat(jsonBody, Matchers.containsString("\"name\":\"Alice\""));
        assertThat(jsonBody, Matchers.containsString("\"age\":30"));
        String trimmed = jsonBody.trim();
        assertFalse("Body‑only JSON should not start with '{'", trimmed.startsWith("{"));
        assertFalse("Body‑only JSON should not end with '}'", trimmed.endsWith("}"));
    }
}
