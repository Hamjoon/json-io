package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonWriter#writeImpl(Object, boolean)}.
 */
public class JsonWriter_writeImpl_13_SDTest {

    // Simple POJO used for testing
    public static class Person {
        public String name;
        public int age;

        public Person() {} // default ctor for json-io

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testWriteImpl() throws IOException {
        // 1. Test normal object without type information
        Person p = new Person("Alice", 30);
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        JsonWriter jw1 = new JsonWriter(baos1);
        jw1.writeImpl(p, false);
        String json1 = baos1.toString(StandardCharsets.UTF_8.name());

        // The JSON should contain the fields but not the @type tag
        assertTrue("JSON should contain name field", json1.contains("\"name\":\"Alice\""));
        assertTrue("JSON should contain age field", json1.contains("\"age\":30"));
        assertFalse("JSON should not contain @type when showType is false", json1.contains("@type"));

        // 2. Test same object with type information
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter jw2 = new JsonWriter(baos2);
        jw2.writeImpl(p, true);
        String json2 = baos2.toString(StandardCharsets.UTF_8.name());

        // The JSON should now contain the @type tag with the fully‑qualified class name
        String expectedTypeTag = "\"@type\":\"" + Person.class.getName() + "\"";
        assertTrue("JSON should contain @type tag when showType is true", json2.contains(expectedTypeTag));
        // Still contains the fields
        assertTrue(json2.contains("\"name\":\"Alice\""));
        assertTrue(json2.contains("\"age\":30"));

        // 3. Test null handling (should output literal null)
        ByteArrayOutputStream baos3 = new ByteArrayOutputStream();
        JsonWriter jw3 = new JsonWriter(baos3);
        jw3.writeImpl(null, false);
        String json3 = baos3.toString(StandardCharsets.UTF_8.name());
        assertEquals("null", json3.trim());
    }
}
