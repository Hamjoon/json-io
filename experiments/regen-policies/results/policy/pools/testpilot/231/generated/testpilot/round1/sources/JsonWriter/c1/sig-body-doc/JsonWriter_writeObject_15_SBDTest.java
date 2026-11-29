package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonWriterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests for {@link JsonWriter#writeObject(Object, boolean, boolean)}.
 */
public class JsonWriter_writeObject_15_SBDTest {

    /** Simple POJO used for serialization tests. */
    public static class Person {
        private String name;
        private int age;

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testWriteObject() throws IOException {
        // --------------------------------------------------------------------
        // 1) showType = true, bodyOnly = false  (full object with @type)
        // --------------------------------------------------------------------
        StringWriter sw1 = new StringWriter();
        JsonWriterOptions opts1 = new JsonWriterOptions();
        opts1.setPrettyPrint(false);               // compact output for easy assertions
        JsonWriter writer1 = new JsonWriter(sw1, opts1);

        Person p = new Person("Alice", 25);
        writer1.writeObject(p, true, false);
        String json1 = sw1.toString();

        // basic structural checks
        assertTrue("JSON should start with '{'", json1.trim().startsWith("{"));
        assertTrue("JSON should end with '}'", json1.trim().endsWith("}"));
        // presence of @type and fields
        assertThat(json1, Matchers.containsString("\"@type\":\"" + Person.class.getName() + "\""));
        assertThat(json1, Matchers.containsString("\"name\":\"Alice\""));
        assertThat(json1, Matchers.containsString("\"age\":25"));

        // --------------------------------------------------------------------
        // 2) showType = false, bodyOnly = false (full object without @type)
        // --------------------------------------------------------------------
        StringWriter sw2 = new StringWriter();
        JsonWriter writer2 = new JsonWriter(sw2, opts1);
        writer2.writeObject(p, false, false);
        String json2 = sw2.toString();

        assertTrue("JSON should start with '{'", json2.trim().startsWith("{"));
        assertTrue("JSON should end with '}'", json2.trim().endsWith("}"));
        assertThat(json2, Matchers.not(Matchers.containsString("@type")));
        assertThat(json2, Matchers.containsString("\"name\":\"Alice\""));
        assertThat(json2, Matchers.containsString("\"age\":25"));

        // --------------------------------------------------------------------
        // 3) showType = true, bodyOnly = true (no surrounding braces, but @type present)
        // --------------------------------------------------------------------
        StringWriter sw3 = new StringWriter();
        JsonWriter writer3 = new JsonWriter(sw3, opts1);
        writer3.writeObject(p, true, true);
        String json3 = sw3.toString();

        // No opening or closing braces
        assertFalse("JSON should not contain opening brace when bodyOnly=true", json3.contains("{"));
        assertFalse("JSON should not contain closing brace when bodyOnly=true", json3.contains("}"));
        // Still contains @type and fields
        assertThat(json3, Matchers.containsString("\"@type\":\"" + Person.class.getName() + "\""));
        assertThat(json3, Matchers.containsString("\"name\":\"Alice\""));
        assertThat(json3, Matchers.containsString("\"age\":25"));
    }
}
