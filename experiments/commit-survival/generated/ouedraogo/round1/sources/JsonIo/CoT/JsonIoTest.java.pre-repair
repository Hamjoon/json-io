package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import com.cedarsoftware.util.FastByteArrayInputStream;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.*;

import static org.junit.Assert.*;

public class JsonIoTest {

    /** Simple POJO used for (de)serialization tests */
    public static class Person {
        private String name;
        private int age;
        private List<String> tags = new ArrayList<>();

        // default constructor required for deserialization
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        public void addTag(String tag) {
            tags.add(tag);
        }

        public String getName() { return name; }
        public int getAge() { return age; }
        public List<String> getTags() { return tags; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age &&
                    Objects.equals(name, p.name) &&
                    Objects.equals(tags, p.tags);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age, tags);
        }
    }

    // -------------------------------------------------------------------------
    // 1. Public method signatures extracted from JsonIo
    // -------------------------------------------------------------------------
    // public static String toJson(Object srcObject, WriteOptions writeOptions)
    // public static void toJson(OutputStream out, Object source, WriteOptions writeOptions)
    // public static <T> T toObjects(String json, ReadOptions readOptions, Class<T> rootType)
    // public static <T> T toObjects(InputStream in, ReadOptions readOptions, Class<T> rootType)
    // public static <T> T toObjects(JsonObject jsonObject, ReadOptions readOptions, Class<T> rootType)
    // public static String formatJson(String json)
    // public static <T> T deepCopy(Object source, ReadOptions readOptions, WriteOptions writeOptions)
    // public static void main(String[] args)
    // @Deprecated public static ReadOptionsBuilder getReadOptionsBuilder(Map<String, Object> optionalArgs)
    // @Deprecated public static WriteOptionsBuilder getWriteOptionsBuilder(Map<String, Object> optionalArgs)

    // -------------------------------------------------------------------------
    // 2. Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testToJsonStringSimpleObject() {
        Person p = new Person("Bob", 42);
        String json = JsonIo.toJson(p, null);
        assertNotNull(json);
        // The JSON must contain the fields (order not guaranteed)
        assertTrue(json.contains("\"name\""));
        assertTrue(json.contains("\"Bob\""));
        assertTrue(json.contains("\"age\""));
        assertTrue(json.contains("42"));
    }

    @Test
    public void testToJsonWithNullObject() {
        String json = JsonIo.toJson(null, null);
        // JsonWriter writes literal "null" for a null source
        assertEquals("null", json.trim());
    }

    @Test
    public void testToJsonOutputStreamClosesByDefault() throws IOException {
        Person p = new Person("Alice", 30);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonIo.toJson(baos, p, null); // default closeStream = true

        // After the call the stream is closed – writing again should throw IOException
        try {
            baos.write('x');
            fail("Expected IOException because the stream should be closed");
        } catch (IOException expected) {
            // expected
        }

        String json = baos.toString("UTF-8");
        assertTrue(json.contains("\"Alice\""));
        assertTrue(json.contains("30"));
    }

    @Test
    public void testToJsonOutputStreamDoNotCloseWhenOptionSet() throws IOException {
        Person p = new Person("Eve", 25);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        WriteOptions opts = new WriteOptionsBuilder().closeStream(false).build();
        JsonIo.toJson(baos, p, opts);

        // Stream must still be open – we can write extra data
        baos.write('\n');
        String result = baos.toString("UTF-8");
        assertTrue(result.contains("\"Eve\""));
        assertTrue(result.contains("25"));
        assertTrue(result.endsWith("\n"));
    }

    @Test
    public void testToJsonOutputStreamNullThrowsException() {
        try {
            JsonIo.toJson((OutputStream) null, new Person(), null);
            fail("Expected IllegalArgumentException because OutputStream is null");
        } catch (IllegalArgumentException | JsonIoException e) {
            // Expected – Convention.throwIfNull throws IllegalArgumentException
        }
    }

    @Test
    public void testToObjectsFromString() {
        Person original = new Person("Carol", 55);
        String json = JsonIo.toJson(original, null);
        Person copy = JsonIo.toObjects(json, null, Person.class);
        assertEquals(original, copy);
        assertNotSame(original, copy);
    }

    @Test
    public void testToObjectsFromStringWithNullJson() {
        // JsonIo replaces null with empty string and then attempts to parse – this should throw
        try {
            JsonIo.toObjects((String) null, null, Person.class);
            fail("Expected JsonIoException for empty JSON");
        } catch (JsonIoException e) {
            // expected
        }
    }

    @Test
    public void testToObjectsFromInputStream() throws IOException {
        Person original = new Person("Dave", 40);
        String json = JsonIo.toJson(original, null);
        InputStream in = new FastByteArrayInputStream(json.getBytes("UTF-8"));
        Person copy = JsonIo.toObjects(in, null, Person.class);
        assertEquals(original, copy);
    }

    @Test
    public void testToObjectsFromInputStreamNullThrowsException() {
        try {
            JsonIo.toObjects((InputStream) null, null, Person.class);
            fail("Expected IllegalArgumentException because InputStream is null");
        } catch (IllegalArgumentException | JsonIoException e) {
            // expected
        }
    }

    @Test
    public void testToObjectsFromJsonObject() {
        // Serialize a Person, read back as JsonObject, then convert that JsonObject back to Person
        Person original = new Person("Frank", 28);
        original.addTag("vip");
        String json = JsonIo.toJson(original, null);

        // Force native JsonObject output
        ReadOptions roNative = new ReadOptionsBuilder().returnAsNativeJsonObjects().build();
        JsonObject jsonObj = JsonIo.toObjects(json, roNative, JsonObject.class);
        assertNotNull(jsonObj);
        assertTrue(jsonObj.isMap());

        // Convert the JsonObject back to a typed Person
        Person result = JsonIo.toObjects(jsonObj, new ReadOptionsBuilder().build(), Person.class);
        assertEquals(original, result);
    }

    @Test
    public void testFormatJsonPrettyPrint() {
        String compact = "{\"a\":1,\"b\":[true,false]}";
        String pretty = JsonIo.formatJson(compact);
        // pretty version must contain line breaks and indentation
        assertTrue(pretty.contains("\n"));
        assertTrue(pretty.contains("  "));
        // Ensure it still parses back to the same structure
        JsonObject obj = JsonIo.toObjects(pretty, new ReadOptionsBuilder().returnAsNativeJsonObjects().build(), JsonObject.class);
        assertEquals(1L, obj.get("a"));
        List<?> b = (List<?>) obj.get("b");
        assertEquals(Arrays.asList(true, false), b);
    }

    @Test
    public void testDeepCopyNullSourceReturnsNull() {
        Person copy = JsonIo.deepCopy(null, null, null);
        assertNull(copy);
    }

    @Test
    public void testDeepCopyCreatesIndependentCopy() {
        Person original = new Person("Grace", 33);
        original.addTag("admin");
        Person copy = JsonIo.deepCopy(original, null, null);
        assertEquals(original, copy);
        assertNotSame(original, copy);
        // Mutate copy and ensure original is unchanged
        copy.addTag("newTag");
        assertNotEquals(original.getTags(), copy.getTags());
    }

    // -------------------------------------------------------------------------
    // 3. Edge‑case & exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetReadOptionsBuilderWithNullMap() {
        ReadOptionsBuilder builder = JsonIo.getReadOptionsBuilder(null);
        assertNotNull(builder);
        // The builder should produce a default ReadOptions instance
        ReadOptions ro = builder.build();
        assertNotNull(ro);
    }

    @Test
    public void testGetWriteOptionsBuilderWithNullMap() {
        WriteOptionsBuilder builder = JsonIo.getWriteOptionsBuilder(null);
        assertNotNull(builder);
        WriteOptions wo = builder.build();
        assertNotNull(wo);
    }

    @Test
    public void testGetReadOptionsBuilderCustomOptionPropagation() {
        Map<String, Object> map = new HashMap<>();
        map.put("CUSTOM_OPTION", "value123");
        ReadOptionsBuilder builder = JsonIo.getReadOptionsBuilder(map);
        ReadOptions ro = builder.build();
        assertEquals("value123", ro.getCustomOption("CUSTOM_OPTION"));
    }

    @Test
    public void testGetWriteOptionsBuilderCustomOptionPropagation() {
        Map<String, Object> map = new HashMap<>();
        map.put("CUSTOM_WRITE", 987);
        WriteOptionsBuilder builder = JsonIo.getWriteOptionsBuilder(map);
        WriteOptions wo = builder.build();
        assertEquals(987, wo.getCustomOption("CUSTOM_WRITE"));
    }

    @Test
    public void testToObjectsWithInvalidJsonThrowsJsonIoException() {
        String badJson = "{ this is not valid json }";
        try {
            JsonIo.toObjects(badJson, null, Person.class);
            fail("Expected JsonIoException for malformed JSON");
        } catch (JsonIoException e) {
            // Expected exception
        }
    }

    @Test
    public void testToJsonWithWriteOptionsThatDisablePrettyPrint() {
        Person p = new Person("Helen", 22);
        WriteOptions opts = new WriteOptionsBuilder().prettyPrint(false).build();
        String json = JsonIo.toJson(p, opts);
        // No line breaks should be present
        assertFalse(json.contains("\n"));
        // Still contains the data
        assertTrue(json.contains("\"Helen\""));
    }

    @Test
    public void testToJsonWithWriteOptionsShortMetaKeys() {
        Person p = new Person("Ian", 19);
        WriteOptions opts = new WriteOptionsBuilder().shortMetaKeys(true).build();
        String json = JsonIo.toJson(p, opts);
        // Short meta keys cause @type to become @t etc.; check that @t appears
        assertTrue(json.contains("@t"));
    }

    // -------------------------------------------------------------------------
    // 4. Main method sanity check (does not throw)
    // -------------------------------------------------------------------------

    @Test
    public void testMainDoesNotThrow() {
        // The main method prints supported conversions – we just ensure it runs without exception
        JsonIo.main(new String[0]);
    }
}
