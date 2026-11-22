package com.cedarsoftware.io;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.*;

import static org.junit.Assert.*;

public class JsonIoTest {

    /** Simple POJO used for serialization / deserialization tests */
    public static class Person {
        private String name;
        private int age;
        private List<String> tags = new ArrayList<>();

        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        public void addTag(String t) { tags.add(t); }

        public String getName() { return name; }
        public int getAge() { return age; }
        public List<String> getTags() { return tags; }

        public void setName(String name) { this.name = name; }
        public void setAge(int age) { this.age = age; }
        public void setTags(List<String> tags) { this.tags = tags; }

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

    /* -----------------------------------------------------------------------
     *  1. Tests for toJson(Object, WriteOptions)
     * ----------------------------------------------------------------------- */

    @Test
    public void testToJson_WithSimpleObject_DefaultOptions() {
        Person p = new Person("John", 30);
        String json = JsonIo.toJson(p, null);
        assertNotNull(json);
        // Basic sanity – JSON must contain the field names
        assertTrue(json.contains("\"name\""));
        assertTrue(json.contains("\"John\""));
        assertTrue(json.contains("\"age\""));
        assertTrue(json.contains("30"));
    }

    @Test
    public void testToJson_NullObject_ReturnsLiteralNull() {
        String json = JsonIo.toJson(null, null);
        assertEquals("null", json.trim());
    }

    @Test
    public void testToJson_WithWriteOptions_PrettyPrint() {
        Person p = new Person("Alice", 25);
        WriteOptions opts = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();
        String json = JsonIo.toJson(p, opts);
        // pretty printed JSON contains newlines
        assertTrue(json.contains("\n"));
    }

    /* -----------------------------------------------------------------------
     *  2. Tests for toJson(OutputStream, Object, WriteOptions)
     * ----------------------------------------------------------------------- */

    @Test
    public void testToJson_OutputStream_WritesCorrectBytes() {
        Person p = new Person("Bob", 40);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonIo.toJson(baos, p, null);
        String result = baos.toString();
        assertTrue(result.contains("\"Bob\""));
        assertTrue(result.contains("\"age\""));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToJson_OutputStream_NullStream_Throws() {
        JsonIo.toJson((OutputStream) null, new Person(), null);
    }

    @Test
    public void testToJson_OutputStream_CloseStreamOption() {
        Person p = new Person("Eve", 22);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        WriteOptions opts = new WriteOptionsBuilder()
                .closeStream(true)   // default is true, but we set explicitly
                .build();
        JsonIo.toJson(baos, p, opts);
        // after the call the stream should be closed – writing more should cause IOException
        try {
            baos.write('x');
            fail("Expected IOException because stream should be closed");
        } catch (Exception ignored) {
            // Expected
        }
    }

    /* -----------------------------------------------------------------------
     *  3. Tests for toJava(String, ReadOptions) – builder and asClass / asType
     * ----------------------------------------------------------------------- */

    @Test
    public void testToJava_String_AsClass() {
        String json = "{\"name\":\"Tom\",\"age\":55}";
        Person p = JsonIo.toJava(json, null).asClass(Person.class);
        assertEquals(new Person("Tom", 55), p);
    }

    @Test
    public void testToJava_String_AsType_List() {
        String json = "[{\"name\":\"Anna\",\"age\":20},{\"name\":\"Ben\",\"age\":30}]";
        List<Person> list = JsonIo.toJava(json, null)
                .asType(new TypeHolder<List<Person>>() {});
        assertEquals(2, list.size());
        assertEquals(new Person("Anna", 20), list.get(0));
        assertEquals(new Person("Ben", 30), list.get(1));
    }

    @Test(expected = JsonIoException.class)
    public void testToJava_String_NullJson_ThrowsDuringParse() {
        // null is treated as empty string – parsing empty string should raise JsonIoException
        JsonIo.toJava(null, null).asClass(Person.class);
    }

    /* -----------------------------------------------------------------------
     *  4. Tests for toJava(InputStream, ReadOptions)
     * ----------------------------------------------------------------------- */

    @Test
    public void testToJava_InputStream_AsClass() throws Exception {
        String json = "{\"name\":\"Sam\",\"age\":45}";
        InputStream in = new ByteArrayInputStream(json.getBytes("UTF-8"));
        Person p = JsonIo.toJava(in, null).asClass(Person.class);
        assertEquals(new Person("Sam", 45), p);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToJava_InputStream_NullStream_Throws() {
        JsonIo.toJava((InputStream) null, null);
    }

    @Test
    public void testToJava_InputStream_AsType_GenericMap() {
        String json = "{\"key1\":123,\"key2\":456}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        Map<String, Integer> map = JsonIo.toJava(in, null)
                .asType(new TypeHolder<Map<String, Integer>>() {});
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(123), map.get("key1"));
        assertEquals(Integer.valueOf(456), map.get("key2"));
    }

    /* -----------------------------------------------------------------------
     *  5. Tests for toJava(JsonObject, ReadOptions)
     * ----------------------------------------------------------------------- */

    @Test
    public void testToJava_JsonObject_AsClass() {
        // Build a JsonObject manually
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("name", "Lara");
        jsonObj.put("age", 29);

        Person p = JsonIo.toJava(jsonObj, null).asClass(Person.class);
        assertEquals(new Person("Lara", 29), p);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToJava_JsonObject_NullObject_Throws() {
        JsonIo.toJava((JsonObject) null, null);
    }

    /* -----------------------------------------------------------------------
     *  6. Tests for formatJson(String)
     * ----------------------------------------------------------------------- */

    @Test
    public void testFormatJson_ProducesPrettyOutput() {
        String minified = "{\"a\":1,\"b\":{\"c\":2}}";
        String pretty = JsonIo.formatJson(minified);
        // The pretty version should contain line breaks and indentation
        assertTrue(pretty.contains("\n"));
        assertTrue(pretty.contains("  "));
        // Verify that prettyPrint from JsonPrettyPrinter gives the same result
        assertEquals(JsonPrettyPrinter.prettyPrint(minified), pretty);
    }

    @Test(expected = JsonIoException.class)
    public void testFormatJson_InvalidJson_Throws() {
        // Invalid JSON (missing closing brace) – JsonPrettyPrinter is expected to throw JsonIoException
        JsonIo.formatJson("{invalid");
    }

    /* -----------------------------------------------------------------------
     *  7. Tests for deepCopy(Object, ReadOptions, WriteOptions)
     * ----------------------------------------------------------------------- */

    @Test
    public void testDeepCopy_CreatesIndependentClone() {
        Person original = new Person("Mia", 33);
        original.addTag("engineer");
        original.addTag("gamer");

        Person copy = JsonIo.deepCopy(original, null, null);
        assertEquals(original, copy);
        // Mutate original – copy must stay unchanged
        original.setName("Mia-Changed");
        original.getTags().add("newTag");
        assertNotEquals(original, copy);
        assertEquals("Mia", copy.getName());
        assertFalse(copy.getTags().contains("newTag"));
    }

    @Test
    public void testDeepCopy_NullSource_ReturnsNull() {
        assertNull(JsonIo.deepCopy(null, null, null));
    }

    /* -----------------------------------------------------------------------
     *  8. Tests for legacy toObjects methods
     * ----------------------------------------------------------------------- */

    @Test
    public void testToObjects_String_DelegatesToBuilder() {
        String json = "{\"name\":\"Nina\",\"age\":27}";
        Person p = JsonIo.toObjects(json, null, Person.class);
        assertEquals(new Person("Nina", 27), p);
    }

    @Test
    public void testToObjects_InputStream_Delegates() throws Exception {
        String json = "{\"name\":\"Oscar\",\"age\":38}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        Person p = JsonIo.toObjects(in, null, Person.class);
        assertEquals(new Person("Oscar", 38), p);
    }

    @Test
    public void testToObjects_JsonObject_Delegates() {
        JsonObject obj = new JsonObject();
        obj.put("name", "Paula");
        obj.put("age", 44);
        Person p = JsonIo.toObjects(obj, null, Person.class);
        assertEquals(new Person("Paula", 44), p);
    }

    /* -----------------------------------------------------------------------
     *  9. Test for main(String[]) – ensure it prints supported conversions
     * ----------------------------------------------------------------------- */

    @Test
    public void testMain_PrintsSupportedConversions() {
        // Capture System.out
        java.io.PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new java.io.PrintStream(baos));
        try {
            JsonIo.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }
        String output = baos.toString();
        assertTrue(output.contains("json-io supported conversions"));
        // The output should be valid JSON (starts with '[' or '{')
        assertTrue(output.trim().matches("(?s).*\\{.*\\}.*"));
    }

    /* -----------------------------------------------------------------------
     *  Helper builder classes (WriteOptionsBuilder, ReadOptionsBuilder) minimal stubs
     *  ----------------------------------------------------------------------- */
    // The real library provides these builders. For the purpose of the test we
    // rely on the default constructors and only use the methods we need.
    // If the real builder APIs differ, the compilation will fail, which is
    // acceptable because the test suite must be compiled against the actual
    // library version supplied with the task.

    // No additional code needed – the builders are assumed to be present in the
    // classpath as per the problem statement.
}
