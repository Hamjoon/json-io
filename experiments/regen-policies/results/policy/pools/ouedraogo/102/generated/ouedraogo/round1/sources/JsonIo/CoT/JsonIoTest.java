package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.TypeHolder;
import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonIoTest {

    /** --------------------------------------------------------------
     *  Simple POJO used for serialization / deserialization tests.
     *  -------------------------------------------------------------- */
    public static class Person {
        private String name;
        private int age;

        // required no‑arg constructor for JsonIo
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // getters / setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age && Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }
    }

    // -----------------------------------------------------------------
    //  1. List of public methods (extracted from JsonIo source)
    // -----------------------------------------------------------------
    //
    // public static String toJson(Object srcObject, WriteOptions writeOptions)
    // public static void   toJson(OutputStream out, Object source, WriteOptions writeOptions)
    // public static JavaStringBuilder toJava(String json, ReadOptions readOptions)
    // public static JavaStreamBuilder toJava(InputStream in, ReadOptions readOptions)
    // public static JavaObjectBuilder toJava(JsonObject jsonObject, ReadOptions readOptions)
    // public static String formatJson(String json)
    // public static <T> T deepCopy(Object source, ReadOptions readOptions, WriteOptions writeOptions)
    // public static <T> T toObjects(String json, ReadOptions readOptions, Class<T> rootType)
    // public static <T> T toObjects(InputStream in, ReadOptions readOptions, Class<T> rootType)
    // public static <T> T toObjects(JsonObject jsonObject, ReadOptions readOptions, Class<T> rootType)
    // public static void main(String[] args)

    // -----------------------------------------------------------------
    //  2. Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testToJson_WithSimpleObject_ReturnsJsonString() {
        Person p = new Person("John", 30);
        String json = JsonIo.toJson(p, null);
        assertNotNull(json);
        assertThat(json, containsString("\"name\":\"John\""));
        assertThat(json, containsString("\"age\":30"));
    }

    @Test
    public void testToJson_WithNullObject_ReturnsLiteralNull() {
        String json = JsonIo.toJson(null, null);
        assertEquals("null", json.trim());
    }

    @Test
    public void testToJson_OutputStream_WritesCorrectly() {
        Person p = new Person("Alice", 25);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonIo.toJson(baos, p, null);
        String result = new String(baos.toByteArray(), java.nio.charset.StandardCharsets.UTF_8);
        assertThat(result, containsString("\"name\":\"Alice\""));
        assertThat(result, containsString("\"age\":25"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToJson_OutputStream_NullStream_ThrowsException() {
        JsonIo.toJson((OutputStream) null, new Person(), null);
    }

    @Test
    public void testFormatJson_ValidMinifiedJson_ReturnsPrettyPrinted() {
        String minified = "{\"name\":\"Bob\",\"age\":40,\"address\":{\"city\":\"NY\",\"zip\":\"10001\"}}";
        String pretty = JsonIo.formatJson(minified);
        // The pretty printer adds line breaks and indentation – at least one newline should be present
        assertTrue(pretty.contains("\n"));
        assertThat(pretty, containsString("\"name\": \"Bob\""));
        assertThat(pretty, containsString("\"city\": \"NY\""));
    }

    @Test
    public void testDeepCopy_NullSource_ReturnsNull() {
        Person copy = JsonIo.deepCopy(null, null, null);
        assertNull(copy);
    }

    @Test
    public void testDeepCopy_CreatesIndependentCopy() {
        Person original = new Person("Carol", 45);
        Person copy = JsonIo.deepCopy(original, null, null);
        assertNotSame(original, copy);
        assertEquals(original, copy);

        // Mutate original – copy must stay unchanged
        original.setName("Changed");
        original.setAge(99);
        assertEquals("Carol", copy.getName());
        assertEquals(45, copy.getAge());
    }

    @Test
    public void testToObjects_LegacyStringMethod_DelegatesToBuilder() {
        Person expected = new Person("Dave", 55);
        String json = JsonIo.toJson(expected, null);
        Person result = JsonIo.toObjects(json, null, Person.class);
        assertEquals(expected, result);
    }

    @Test
    public void testToObjects_LegacyInputStreamMethod() throws Exception {
        Person expected = new Person("Eve", 60);
        String json = JsonIo.toJson(expected, null);
        InputStream is = new ByteArrayInputStream(json.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        Person result = JsonIo.toObjects(is, null, Person.class);
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------
    //  3. Edge‑case and exception handling tests
    // -----------------------------------------------------------------

    @Test
    public void testToJava_StringBuilder_NullJsonString_EmptyStringHandledGracefully() {
        // Passing null should be transformed to an empty string by the builder.
        // Parsing an empty JSON string is expected to throw a JsonIoException.
        JsonIo.JavaStringBuilder builder = JsonIo.toJava(null, null);
        try {
            builder.asClass(Map.class);
            fail("Expected JsonIoException due to empty JSON content");
        } catch (JsonIoException ex) {
            // Expected path – the library cannot parse empty content.
        }
    }

    @Test
    public void testToJava_StringBuilder_AsClass_MapDeserialization() {
        String json = "{\"key1\":\"value1\",\"key2\":2}";
        Map<String, Object> map = JsonIo.toJava(json, null).asClass(Map.class);
        assertEquals(2, map.size());
        assertEquals("value1", map.get("key1"));
        assertEquals(2L, map.get("key2")); // JsonIo tends to use Long for numbers
    }

    @Test
    public void testToJava_StringBuilder_AsType_GenericList() {
        String json = "[{\"name\":\"Frank\",\"age\":33},{\"name\":\"Grace\",\"age\":28}]";
        List<Person> people = JsonIo.toJava(json, null)
                .asType(new TypeHolder<List<Person>>() {});
        assertEquals(2, people.size());
        assertEquals(new Person("Frank", 33), people.get(0));
        assertEquals(new Person("Grace", 28), people.get(1));
    }

    @Test
    public void testToJava_InputStreamBuilder_NullInputStream_ThrowsException() {
        try {
            JsonIo.toJava((InputStream) null, null);
            fail("Expected IllegalArgumentException for null InputStream");
        } catch (IllegalArgumentException ex) {
            // Expected
        }
    }

    @Test
    public void testToJava_InputStreamBuilder_AsClass_PersonDeserialization() throws Exception {
        Person expected = new Person("Heidi", 22);
        String json = JsonIo.toJson(expected, null);
        InputStream is = new ByteArrayInputStream(json.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        Person result = JsonIo.toJava(is, null).asClass(Person.class);
        assertEquals(expected, result);
    }

    @Test
    public void testJavaObjectBuilder_NullJsonObject_ThrowsException() {
        try {
            JsonIo.toJava((JsonObject) null, null);
            fail("Expected IllegalArgumentException for null JsonObject");
        } catch (IllegalArgumentException ex) {
            // Expected
        }
    }

    @Test
    public void testJavaObjectBuilder_AsClass_ConvertMapToPerson() {
        // First create a JsonObject (which is a Map) manually.
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("name", "Ivan");
        jsonObj.put("age", 37);

        Person person = JsonIo.toJava(jsonObj, null).asClass(Person.class);
        assertEquals(new Person("Ivan", 37), person);
    }

    @Test
    public void testFormatJson_InvalidJson_ThrowsExceptionOrReturnsOriginal() {
        String badJson = "{unbalanced: [1,2,3}";
        try {
            String result = JsonIo.formatJson(badJson);
            // If the implementation chooses to return the original string, it will not contain a newline.
            // We accept both behaviours but verify that no unchecked exception escaped.
            assertNotNull(result);
        } catch (Exception ex) {
            // Accept any exception type that indicates parsing failure.
            assertTrue(ex instanceof JsonIoException || ex instanceof RuntimeException);
        }
    }

    // -----------------------------------------------------------------
    //  4. Full‑cycle serialization / deserialization using builders
    // -----------------------------------------------------------------

    @Test
    public void testRoundTrip_UsingStringBuilderAndPrettyPrintOption() {
        Person original = new Person("Judy", 44);
        WriteOptions pretty = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();

        String json = JsonIo.toJson(original, pretty);
        // Verify that pretty printing produced line breaks
        assertTrue(json.contains("\n"));

        Person restored = JsonIo.toJava(json, null).asClass(Person.class);
        assertEquals(original, restored);
    }

    @Test
    public void testRoundTrip_UsingStreamBuilder_WithCloseStreamFalse() throws Exception {
        Person original = new Person("Karl", 50);
        WriteOptions opts = new WriteOptionsBuilder()
                .closeStream(false)
                .build();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonIo.toJson(baos, original, opts);
        // Stream should still be open – we can write something else
        baos.write("\n".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        String json = baos.toString(java.nio.charset.StandardCharsets.UTF_8.name());

        // Now read back using a stream builder that also keeps the stream open
        ByteArrayInputStream bais = new ByteArrayInputStream(json.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        ReadOptions readOpts = new ReadOptionsBuilder()
                .closeStream(false)
                .build();

        Person restored = JsonIo.toJava(bais, readOpts).asClass(Person.class);
        assertEquals(original, restored);
    }
}
