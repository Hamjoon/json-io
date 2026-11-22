package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIoTest {

    /** Simple POJO used for serialization / deserialization tests */
    public static class Person {
        public String name;
        public int age;

        // default constructor required for deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age && ((name == null && p.name == null) || (name != null && name.equals(p.name)));
        }

        @Override
        public int hashCode() {
            int result = (name != null ? name.hashCode() : 0);
            result = 31 * result + age;
            return result;
        }
    }

    /** Dummy class that does NOT implement JsonWriter.JsonClassWriter – used to provoke a ClassCastException */
    public static class NotAWriter { }

    /** -----------------------------------------------------------------------
     *  Tests for toJson(Object, WriteOptions)
     *  -------------------------------------------------------------------- */

    @Test
    public void testToJson_WithDefaultOptions() {
        Person p = new Person("Alice", 30);
        String json = JsonIo.toJson(p, null);
        assertNotNull(json);
        assertTrue(json.contains("\"name\":\"Alice\""));
        assertTrue(json.contains("\"age\":30"));
    }

    @Test
    public void testToJson_WithCustomWriteOptions() {
        Person p = new Person("Bob", 45);
        WriteOptions opts = new WriteOptionsBuilder()
                .prettyPrint(true)
                .showTypeInfoNever()
                .build();
        String json = JsonIo.toJson(p, opts);
        // prettyPrint adds newlines
        assertTrue(json.contains("\n"));
        // type info is suppressed – no @type field
        assertFalse(json.contains("@type"));
    }

    @Test(expected = JsonIoException.class)
    public void testToJson_ThrowsWhenWriterFails() {
        // Force a failure by passing an object that the writer cannot handle (e.g., a cyclic reference without proper handling)
        Object[] cyclic = new Object[1];
        cyclic[0] = cyclic; // self‑reference
        JsonIo.toJson(cyclic, null);
    }

    /** -----------------------------------------------------------------------
     *  Tests for toJson(OutputStream, Object, WriteOptions)
     *  -------------------------------------------------------------------- */

    @Test
    public void testToJson_OutputStream_ClosesByDefault() throws Exception {
        Person p = new Person("Carol", 22);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonIo.toJson(baos, p, null); // default closeStream = true
        // After the call the stream is closed – attempting to write should throw IOException
        try {
            baos.write(1);
            fail("Expected IOException because stream should be closed");
        } catch (Exception ignored) { }
        String json = baos.toString(StandardCharsets.UTF_8.name());
        assertTrue(json.contains("\"name\":\"Carol\""));
    }

    @Test
    public void testToJson_OutputStream_DoNotClose() throws Exception {
        Person p = new Person("Dave", 55);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        WriteOptions opts = new WriteOptionsBuilder()
                .closeStream(false)
                .build();
        JsonIo.toJson(baos, p, opts);
        // Stream should remain open
        baos.write(' ');
        String json = baos.toString(StandardCharsets.UTF_8.name()).trim();
        assertTrue(json.contains("\"name\":\"Dave\""));
    }

    @Test(expected = NullPointerException.class)
    public void testToJson_OutputStream_NullStream() {
        JsonIo.toJson((OutputStream) null, new Person(), null);
    }

    /** -----------------------------------------------------------------------
     *  Tests for toObjects(String, ReadOptions, Class<T>)
     *  -------------------------------------------------------------------- */

    @Test
    public void testToObjects_FromJsonString() {
        Person p = new Person("Eve", 40);
        String json = JsonIo.toJson(p, null);
        Person result = JsonIo.toObjects(json, null, Person.class);
        assertEquals(p, result);
    }

    @Test
    public void testToObjects_NullJsonStringTreatedAsEmpty() {
        // Empty JSON cannot be parsed into a Person – JsonIoException expected
        try {
            JsonIo.toObjects((String) null, null, Person.class);
            fail("Expected JsonIoException for empty JSON");
        } catch (JsonIoException e) {
            // expected
        }
    }

    @Test(expected = JsonIoException.class)
    public void testToObjects_MalformedJson() {
        String badJson = "{ name: \"Foo\" "; // missing closing brace
        JsonIo.toObjects(badJson, null, Person.class);
    }

    /** -----------------------------------------------------------------------
     *  Tests for toObjects(InputStream, ReadOptions, Class<T>)
     *  -------------------------------------------------------------------- */

    @Test
    public void testToObjects_FromInputStream() {
        Person p = new Person("Frank", 28);
        String json = JsonIo.toJson(p, null);
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        Person result = JsonIo.toObjects(in, null, Person.class);
        assertEquals(p, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToObjects_InputStream_Null() {
        JsonIo.toObjects((InputStream) null, null, Person.class);
    }

    /** -----------------------------------------------------------------------
     *  Tests for toObjects(JsonObject, ReadOptions, Class<T>)
     *  -------------------------------------------------------------------- */

    @Test
    public void testToObjects_FromJsonObject() {
        // Serialize to a JsonObject by first converting to a JSON string and then parsing it back as a JsonObject
        Person p = new Person("Grace", 33);
        String json = JsonIo.toJson(p, null);
        JsonObject jsonObj = (JsonObject) JsonIo.toObjects(json, new ReadOptionsBuilder().returnAsNativeJsonObjects().build(), JsonObject.class);
        Person result = JsonIo.toObjects(jsonObj, null, Person.class);
        assertEquals(p, result);
    }

    /** -----------------------------------------------------------------------
     *  Tests for formatJson(String)
     *  -------------------------------------------------------------------- */

    @Test
    public void testFormatJson_PrettyPrints() {
        String compact = "{\"a\":1,\"b\":[2,3]}";
        String pretty = JsonIo.formatJson(compact);
        assertTrue(pretty.contains("\n"));
        // The pretty printer should keep the same content (ignoring whitespace)
        assertEquals(JsonPrettyPrinter.prettyPrint(compact), pretty);
    }

    /** -----------------------------------------------------------------------
     *  Tests for deepCopy(Object, ReadOptions, WriteOptions)
     *  -------------------------------------------------------------------- */

    @Test
    public void testDeepCopy_SimpleObject() {
        Person p = new Person("Heidi", 44);
        Person copy = JsonIo.deepCopy(p, null, null);
        assertNotSame(p, copy);
        assertEquals(p, copy);
    }

    @Test
    public void testDeepCopy_NullReturnsNull() {
        assertNull(JsonIo.deepCopy(null, null, null));
    }

    /** -----------------------------------------------------------------------
     *  Tests for getReadOptionsBuilder(Map<String,Object>)
     *  -------------------------------------------------------------------- */

    @Test
    public void testGetReadOptionsBuilder_NullMap() {
        ReadOptionsBuilder builder = JsonIo.getReadOptionsBuilder(null);
        ReadOptions opts = builder.build();
        // Default: failOnUnknownType is false
        assertFalse(opts.isFailOnUnknownType());
    }

    @Test
    public void testGetReadOptionsBuilder_FailOnUnknownTypeTrue() {
        Map<String, Object> map = new HashMap<>();
        map.put(JsonIo.FAIL_ON_UNKNOWN_TYPE, true);
        ReadOptionsBuilder builder = JsonIo.getReadOptionsBuilder(map);
        ReadOptions opts = builder.build();
        assertTrue(opts.isFailOnUnknownType());
    }

    @Test
    public void testGetReadOptionsBuilder_UnknownObjectBoolean() {
        Map<String, Object> map = new HashMap<>();
        map.put(JsonIo.UNKNOWN_OBJECT, Boolean.TRUE);
        ReadOptionsBuilder builder = JsonIo.getReadOptionsBuilder(map);
        ReadOptions opts = builder.build();
        // Boolean TRUE should cause failOnUnknownType to be true per implementation
        assertTrue(opts.isFailOnUnknownType());
    }

    /** -----------------------------------------------------------------------
     *  Tests for getWriteOptionsBuilder(Map<String,Object>)
     *  -------------------------------------------------------------------- */

    @Test
    public void testGetWriteOptionsBuilder_NullMap() {
        WriteOptionsBuilder builder = JsonIo.getWriteOptionsBuilder(null);
        WriteOptions opts = builder.build();
        // default prettyPrint is false
        assertFalse(opts.isPrettyPrint());
    }

    @Test(expected = JsonIoException.class)
    public void testGetWriteOptionsBuilder_CustomWriterClassNotFound() {
        Map<String, Object> map = new HashMap<>();
        Map<String, Object> badMap = new HashMap<>();
        badMap.put("non.existent.ClassName", new Object());
        map.put(JsonIo.CUSTOM_WRITER_MAP, badMap);
        JsonIo.getWriteOptionsBuilder(map);
    }

    @Test(expected = JsonIoException.class)
    public void testGetWriteOptionsBuilder_CustomWriterClassWrongType() {
        Map<String, Object> map = new HashMap<>();
        Map<String, Object> badMap = new HashMap<>();
        badMap.put(NotAWriter.class.getName(), new Object()); // Object is not a JsonClassWriter
        map.put(JsonIo.CUSTOM_WRITER_MAP, badMap);
        JsonIo.getWriteOptionsBuilder(map);
    }

    /** -----------------------------------------------------------------------
     *  Tests for main(String[])
     *  -------------------------------------------------------------------- */

    @Test
    public void testMain_ExecutesWithoutException() {
        // The main method prints supported conversions – we just ensure it doesn't throw.
        JsonIo.main(new String[0]);
    }
}
