package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo.JavaObjectBuilder;
import com.cedarsoftware.io.JsonIo.JavaStringBuilder;
import com.cedarsoftware.io.JsonIo.JavaStreamBuilder;
import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import com.cedarsoftware.util.LoggingConfig;
import org.junit.Test;

import java.io.*;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonIoTest {

    /* ------------------------------------------------------------
     *  Helper POJOs used by the tests
     * ------------------------------------------------------------ */
    public static class Person {
        private String name;
        private int age;

        // default constructor needed for deserialization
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

    /**
     * An OutputStream that always throws an IOException on write.
     */
    private static class BadOutputStream extends OutputStream {
        @Override
        public void write(int b) throws IOException {
            throw new IOException("forced failure");
        }
    }

    /* ------------------------------------------------------------
     *  1. Extracted public method signatures (for reference)
     * ------------------------------------------------------------
     *
     * public static String toJson(Object srcObject, WriteOptions writeOptions)
     * public static void toJson(OutputStream out, Object source, WriteOptions writeOptions)
     * public static JavaStringBuilder toJava(String json, ReadOptions readOptions)
     * public static JavaStreamBuilder toJava(InputStream in, ReadOptions readOptions)
     * public static JavaObjectBuilder toJava(JsonObject jsonObject, ReadOptions readOptions)
     * public static String formatJson(String json)
     * public static <T> T deepCopy(Object source, ReadOptions readOptions, WriteOptions writeOptions)
     * public static <T> T toObjects(String json, ReadOptions readOptions, Class<T> rootType)
     * public static <T> T toObjects(InputStream in, ReadOptions readOptions, Class<T> rootType)
     * public static <T> T toObjects(JsonObject jsonObject, ReadOptions readOptions, Class<T> rootType)
     *
     * + inner builder classes with asClass / asType methods
     */

    /* ------------------------------------------------------------
     *  2. Basic test cases for each public method
     * ------------------------------------------------------------ */

    @Test
    public void testToJson_StringOutput_DefaultOptions() {
        Person p = new Person("John", 30);
        String json = JsonIo.toJson(p, null);
        assertNotNull(json);
        // The JSON must contain the fields (exact format may vary, but name & age must appear)
        assertThat(json, both(containsString("\"name\"")).and(containsString("\"John\"")));
        assertThat(json, both(containsString("\"age\"")).and(containsString("30")));
    }

    @Test
    public void testToJson_OutputStream_CloseStreamTrue() throws IOException {
        Person p = new Person("Jane", 25);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        // use default options (which close the stream)
        JsonIo.toJson(baos, p, null);
        String result = baos.toString(StandardCharsets.UTF_8.name());
        assertThat(result, containsString("\"Jane\""));
        // stream is already closed – attempting to write again should cause an exception
        try {
            baos.write('x');
            fail("Expected IOException because stream should be closed");
        } catch (IOException ignored) {
        }
    }

    @Test
    public void testToJson_OutputStream_CloseStreamFalse() throws IOException {
        Person p = new Person("Bob", 40);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        // build write options with closeStream(false)
        WriteOptions opts = new WriteOptionsBuilder()
                .closeStream(false)
                .build();
        JsonIo.toJson(baos, p, opts);
        String result = baos.toString(StandardCharsets.UTF_8.name());
        assertThat(result, containsString("\"Bob\""));
        // stream must still be open
        baos.write('x');
        assertEquals('x', baos.toByteArray()[baos.size() - 1]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToJson_OutputStream_NullStream() {
        JsonIo.toJson((OutputStream) null, new Person("A", 1), null);
    }

    @Test(expected = JsonIoException.class)
    public void testToJson_OutputStream_WriterFailure() {
        // BadOutputStream will throw IOException, which JsonIo wraps in JsonIoException
        JsonIo.toJson(new BadOutputStream(), new Person("Bad", 0), null);
    }

    @Test
    public void testToJava_StringBuilder_AsClass_Map() {
        String json = "{\"a\":1,\"b\":2}";
        Map<String, Object> map = JsonIo.toJava(json, null).asClass(Map.class);
        assertEquals(2, map.size());
        assertEquals(1L, map.get("a")); // numbers are deserialized as Long by default
        assertEquals(2L, map.get("b"));
    }

    @Test
    public void testToJava_StringBuilder_AsClass_Pojo() {
        String json = "{\"name\":\"Alice\",\"age\":22}";
        Person p = JsonIo.toJava(json, null).asClass(Person.class);
        assertEquals(new Person("Alice", 22), p);
    }

    @Test
    public void testToJava_StringBuilder_AsType_GenericList() {
        String json = "[{\"name\":\"Tom\",\"age\":33},{\"name\":\"Sue\",\"age\":27}]";
        List<Person> list = JsonIo.toJava(json, null)
                .asType(new TypeHolder<List<Person>>() {});
        assertEquals(2, list.size());
        assertEquals(new Person("Tom", 33), list.get(0));
        assertEquals(new Person("Sue", 27), list.get(1));
    }

    @Test
    public void testToJava_InputStreamBuilder_AsClass() throws IOException {
        String json = "{\"name\":\"Mike\",\"age\":55}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        Person p = JsonIo.toJava(in, null).asClass(Person.class);
        assertEquals(new Person("Mike", 55), p);
    }

    @Test
    public void testToJava_InputStreamBuilder_AsType_GenericList() throws IOException {
        String json = "[{\"name\":\"Anna\",\"age\":44}]";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        List<Person> list = JsonIo.toJava(in, null)
                .asType(new TypeHolder<List<Person>>() {});
        assertEquals(1, list.size());
        assertEquals(new Person("Anna", 44), list.get(0));
    }

    @Test
    public void testToJava_JsonObjectBuilder_AsClass() {
        // First parse to a JsonObject (Map) using the builder
        String json = "{\"name\":\"Eve\",\"age\":29}";
        JsonObject jsonObj = (JsonObject) JsonIo.toJava(json, new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build())
                .asClass(JsonObject.class);
        // Now convert that JsonObject to a concrete Person
        Person p = JsonIo.toJava(jsonObj, null).asClass(Person.class);
        assertEquals(new Person("Eve", 29), p);
    }

    @Test
    public void testFormatJson_PrettyPrint() {
        String minified = "{\"x\":1,\"y\":{\"z\":2}}";
        String pretty = JsonIo.formatJson(minified);
        // The pretty version must contain line breaks and indentation
        assertThat(pretty, containsString("\n"));
        assertThat(pretty, containsString("  \"z\""));
        // Ensure it's still valid JSON by parsing back to a Map
        Map<String, Object> map = JsonIo.toJava(pretty, null).asClass(Map.class);
        assertEquals(1L, map.get("x"));
        Map<String, Object> y = (Map<String, Object>) map.get("y");
        assertEquals(2L, y.get("z"));
    }

    @Test
    public void testDeepCopy_NullSource() {
        assertNull(JsonIo.deepCopy(null, null, null));
    }

    @Test
    public void testDeepCopy_Pojo() {
        Person original = new Person("Original", 100);
        Person copy = JsonIo.deepCopy(original, null, null);
        assertEquals(original, copy);
        // Mutate original – copy must stay unchanged
        original.setName("Changed");
        assertEquals("Original", copy.getName());
    }

    @Test
    public void testToObjects_Deprecated_String() {
        String json = "{\"name\":\"Legacy\",\"age\":77}";
        Person p = JsonIo.toObjects(json, null, Person.class);
        assertEquals(new Person("Legacy", 77), p);
    }

    @Test
    public void testToObjects_Deprecated_InputStream() throws IOException {
        String json = "{\"name\":\"Streamed\",\"age\":88}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        Person p = JsonIo.toObjects(in, null, Person.class);
        assertEquals(new Person("Streamed", 88), p);
    }

    @Test
    public void testToObjects_Deprecated_JsonObject() {
        // Build a JsonObject manually
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("name", "JsonObj");
        jsonObj.put("age", 99);
        Person p = JsonIo.toObjects(jsonObj, null, Person.class);
        assertEquals(new Person("JsonObj", 99), p);
    }

    /* ------------------------------------------------------------
     *  3. Edge‑case and exception handling tests
     * ------------------------------------------------------------ */

    @Test
    public void testToJava_StringBuilder_NullJsonUsesEmptyString() {
        // Empty JSON should result in null (or throw); we assert that a JsonIoException is thrown
        try {
            JsonIo.toJava(null, null).asClass(Person.class);
            fail("Expected JsonIoException due to empty JSON");
        } catch (JsonIoException expected) {
            // expected path
        }
    }

    @Test
    public void testToJava_InputStreamBuilder_NullStreamThrows() {
        try {
            JsonIo.toJava((InputStream) null, null);
            fail("Expected IllegalArgumentException for null InputStream");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void testToJava_JsonObjectBuilder_NullObjectThrows() {
        try {
            JsonIo.toJava((JsonObject) null, null);
            fail("Expected IllegalArgumentException for null JsonObject");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void testFormatJson_NullInputThrowsNPE() {
        try {
            JsonIo.formatJson(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
        }
    }

    @Test
    public void testDeepCopy_WithCustomOptions() {
        // Provide custom read/write options to verify they are honoured (prettyPrint true)
        WriteOptions writeOpts = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();
        ReadOptions readOpts = new ReadOptionsBuilder()
                .returnAsJavaObjects()
                .build();

        Person original = new Person("Opts", 11);
        Person copy = JsonIo.deepCopy(original, readOpts, writeOpts);
        assertEquals(original, copy);
        // The JSON generated should be pretty (contains newline)
        String json = JsonIo.toJson(original, writeOpts);
        assertThat(json, containsString("\n"));
    }

    @Test
    public void testJavaStringBuilder_AsType_NullTypeHolder() {
        // Passing a null TypeHolder should cause a NullPointerException inside the builder
        try {
            JsonIo.toJava("{\"name\":\"NPE\"}", null).asType(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
        }
    }

    @Test
    public void testJavaStreamBuilder_AsType_NullTypeHolder() throws IOException {
        InputStream in = new ByteArrayInputStream("{\"name\":\"NPE\"}".getBytes(StandardCharsets.UTF_8));
        try {
            JsonIo.toJava(in, null).asType(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
        }
    }

    @Test
    public void testJavaObjectBuilder_AsType_NullTypeHolder() {
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("name", "NPE");
        jsonObj.put("age", 0);
        try {
            JsonIo.toJava(jsonObj, null).asType(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
        }
    }

    /* ------------------------------------------------------------
     *  4. Integration test – full round‑trip using all builder stages
     * ------------------------------------------------------------ */
    @Test
    public void testFullRoundTrip_JsonObjectIntermediate() {
        // 1) Serialize a POJO to JSON
        Person original = new Person("Round", 123);
        String json = JsonIo.toJson(original, null);

        // 2) Parse to JsonObject (intermediate map representation)
        JsonObject jsonObj = (JsonObject) JsonIo.toJava(json,
                new ReadOptionsBuilder().returnAsJsonObjects().build())
                .asClass(JsonObject.class);

        // 3) Modify the intermediate representation
        jsonObj.put("age", 124);

        // 4) Convert back to POJO
        Person modified = JsonIo.toJava(jsonObj, null).asClass(Person.class);
        assertEquals(124, modified.getAge());
        assertEquals("Round", modified.getName());
    }
}
