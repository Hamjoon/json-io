package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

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
        StringWriter sw1 = new StringWriter();
        JsonWriter jw1 = new JsonWriter(sw1);
        jw1.writeImpl(p, false);
        String json1 = sw1.toString();

        // The JSON should contain the fields but not the @type tag
        assertTrue("JSON should contain name field", json1.contains("\"name\":\"Alice\""));
        assertTrue("JSON should contain age field", json1.contains("\"age\":30"));
        assertFalse("JSON should not contain @type when showType is false", json1.contains("@type"));

        // 2. Test same object with type information
        StringWriter sw2 = new StringWriter();
        JsonWriter jw2 = new JsonWriter(sw2);
        jw2.writeImpl(p, true);
        String json2 = sw2.toString();

        // The JSON should now contain the @type tag with the fully‑qualified class name
        String expectedTypeTag = "\"@type\":\"" + Person.class.getName() + "\"";
        assertTrue("JSON should contain @type tag when showType is true", json2.contains(expectedTypeTag));
        // Still contains the fields
        assertTrue(json2.contains("\"name\":\"Alice\""));
        assertTrue(json2.contains("\"age\":30"));

        // 3. Test null handling (should output literal null)
        StringWriter sw3 = new StringWriter();
        JsonWriter jw3 = new JsonWriter(sw3);
        jw3.writeImpl(null, false);
        String json3 = sw3.toString();
        assertEquals("null", json3.trim());
    }
}
