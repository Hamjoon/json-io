package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo.JavaObjectBuilder;
import com.cedarsoftware.io.JsonIo.JavaStringBuilder;
import com.cedarsoftware.io.JsonIo.JavaStreamBuilder;
import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import com.cedarsoftware.util.FastByteArrayInputStream;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.*;

import static org.junit.Assert.*;

public class JsonIoTest {

    /** Simple POJO used throughout the tests */
    public static class Person {
        private String name;
        private int age;

        // Default constructor required for deserialization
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
            Person person = (Person) o;
            return age == person.age && Objects.equals(name, person.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }
    }

    /** ------------------------------------------------------------
     *  1. toJson(Object, WriteOptions) – normal usage and default options
     *  ------------------------------------------------------------ */
    @Test
    public void testToJsonStringDefaultOptions() {
        Person p = new Person("Alice", 28);
        String json = JsonIo.toJson(p, null); // null => default WriteOptions
        assertNotNull(json);
        assertTrue(json.contains("\"name\":\"Alice\""));
        assertTrue(json.contains("\"age\":28"));
    }

    /** ------------------------------------------------------------
     *  2. toJson(OutputStream, Object, WriteOptions) – default close behavior
     *  ------------------------------------------------------------ */
    @Test
    public void testToJsonOutputStreamDefaultClose() throws Exception {
        Person p = new Person("Bob", 35);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonIo.toJson(baos, p, null); // default WriteOptions (closeStream = true)
        String json = baos.toString("UTF-8");
        assertTrue(json.contains("\"name\":\"Bob\""));
        assertTrue(json.contains("\"age\":35"));
        // The stream is closed; attempting to write should raise an IOException.
        try {
            baos.write('x');
            fail("Expected IOException because stream should be closed");
        } catch (Exception ignored) {
            // Expected – the underlying JsonWriter closed the stream.
        }
    }

    /** ------------------------------------------------------------
     *  3. toJson(OutputStream, Object, WriteOptions) – keep stream open
     *  ------------------------------------------------------------ */
    @Test
    public void testToJsonOutputStreamNoClose() throws Exception {
        Person p1 = new Person("Carol", 22);
        Person p2 = new Person("Dave", 44);
        WriteOptions keepOpen = new WriteOptionsBuilder()
                .closeStream(false)
                .build();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonIo.toJson(baos, p1, keepOpen);
        JsonIo.toJson(baos, p2, keepOpen); // second write should succeed because stream stayed open

        String combined = baos.toString("UTF-8");
        assertTrue(combined.contains("\"name\":\"Carol\""));
        assertTrue(combined.contains("\"name\":\"Dave\""));
    }

    /** ------------------------------------------------------------
     *  4. toJava(String, ReadOptions) – asClass()
     *  ------------------------------------------------------------ */
    @Test
    public void testToJavaStringAsClass() {
        Person original = new Person("Eve", 31);
        String json = JsonIo.toJson(original, null);
        Person result = JsonIo.toJava(json, null).asClass(Person.class);
        assertEquals(original, result);
    }

    /** ------------------------------------------------------------
     *  5. toJava(String, ReadOptions) – asType() with generic List<Person>
     *  ------------------------------------------------------------ */
    @Test
    public void testToJavaStringAsTypeList() {
        List<Person> list = Arrays.asList(new Person("Frank", 40), new Person("Grace", 27));
        String json = JsonIo.toJson(list, null);
        TypeHolder<List<Person>> holder = new TypeHolder<List<Person>>() {};
        List<Person> result = JsonIo.toJava(json, null).asType(holder);
        assertEquals(list, result);
    }

    /** ------------------------------------------------------------
     *  6. toJava(InputStream, ReadOptions) – asClass()
     *  ------------------------------------------------------------ */
    @Test
    public void testToJavaInputStreamAsClass() throws Exception {
        Person original = new Person("Heidi", 55);
        String json = JsonIo.toJson(original, null);
        InputStream in = new ByteArrayInputStream(json.getBytes("UTF-8"));
        Person result = JsonIo.toJava(in, null).asClass(Person.class);
        assertEquals(original, result);
    }

    /** ------------------------------------------------------------
     *  7. toJava(InputStream, ReadOptions) – null InputStream throws
     *  ------------------------------------------------------------ */
    @Test(expected = IllegalArgumentException.class)
    public void testToJavaInputStreamNull() {
        JsonIo.toJava((InputStream) null, null);
    }

    /** ------------------------------------------------------------
     *  8. toJava(JsonObject, ReadOptions) – conversion from map to POJO
     *  ------------------------------------------------------------ */
    @Test
    public void testToJavaJsonObjectConversion() {
        // Build a JsonObject that mimics {"name":"Ivan","age":60}
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("name", "Ivan");
        jsonObj.put("age", 60);

        Person result = JsonIo.toJava(jsonObj, null).asClass(Person.class);
        assertEquals(new Person("Ivan", 60), result);
    }

    /** ------------------------------------------------------------
     *  9. formatJson – pretty printing
     *  ------------------------------------------------------------ */
    @Test
    public void testFormatJsonPrettyPrint() {
        String minified = "{\"name\":\"Judy\",\"age\":33,\"address\":{\"city\":\"Paris\",\"zip\":\"75001\"}}";
        String pretty = JsonIo.formatJson(minified);
        // The pretty version should contain newlines and indentation
        assertTrue(pretty.contains("\n"));
        assertTrue(pretty.contains("  \"name\""));
        // Ensure that pretty version is still valid JSON by parsing it back
        Person p = JsonIo.toJava(pretty, null).asClass(Person.class);
        assertEquals(new Person("Judy", 33), p);
    }

    /** ------------------------------------------------------------
     * 10. deepCopy – object independence
     *  ------------------------------------------------------------ */
    @Test
    public void testDeepCopyIndependence() {
        Person original = new Person("Karl", 45);
        Person copy = JsonIo.deepCopy(original, null, null);
        assertEquals(original, copy);
        // Mutate original
        original.setName("Liam");
        original.setAge(99);
        // Copy must remain unchanged
        assertEquals("Karl", copy.getName());
        assertEquals(45, copy.getAge());
    }

    /** ------------------------------------------------------------
     * 11. toObjects (String) – delegating to builder
     *  ------------------------------------------------------------ */
    @Test
    public void testToObjectsStringDelegation() {
        Person original = new Person("Mona", 29);
        String json = JsonIo.toJson(original, null);
        Person viaBuilder = JsonIo.toJava(json, null).asClass(Person.class);
        Person viaDeprecated = JsonIo.toObjects(json, null, Person.class);
        assertEquals(viaBuilder, viaDeprecated);
    }

    /** ------------------------------------------------------------
     * 12. toObjects (InputStream) – delegating to builder
     *  ------------------------------------------------------------ */
    @Test
    public void testToObjectsInputStreamDelegation() throws Exception {
        Person original = new Person("Nina", 38);
        String json = JsonIo.toJson(original, null);
        InputStream in = new ByteArrayInputStream(json.getBytes("UTF-8"));

        Person viaBuilder = JsonIo.toJava(in, null).asClass(Person.class);
        // Need a fresh stream for the deprecated call
        InputStream in2 = new ByteArrayInputStream(json.getBytes("UTF-8"));
        Person viaDeprecated = JsonIo.toObjects(in2, null, Person.class);
        assertEquals(viaBuilder, viaDeprecated);
    }

    /** ------------------------------------------------------------
     * 13. toObjects (JsonObject) – delegating to builder
     *  ------------------------------------------------------------ */
    @Test
    public void testToObjectsJsonObjectDelegation() {
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("name", "Olivia");
        jsonObj.put("age", 23);

        Person viaBuilder = JsonIo.toJava(jsonObj, null).asClass(Person.class);
        Person viaDeprecated = JsonIo.toObjects(jsonObj, null, Person.class);
        assertEquals(viaBuilder, viaDeprecated);
    }

    /** ------------------------------------------------------------
     * 14. toJson – null OutputStream should throw IllegalArgumentException
     *  ------------------------------------------------------------ */
    @Test(expected = IllegalArgumentException.class)
    public void testToJsonNullOutputStream() {
        JsonIo.toJson((OutputStream) null, new Person("Pam", 30), null);
    }

    /** ------------------------------------------------------------
     * 15. main – ensure it runs without throwing and produces output
     *  ------------------------------------------------------------ */
    @Test
    public void testMainRuns() throws Exception {
        // Capture System.out
        java.io.PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new java.io.PrintStream(baos));

        try {
            JsonIo.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }

        String output = baos.toString("UTF-8");
        assertTrue(output.contains("json-io supported conversions"));
    }

    /** ------------------------------------------------------------
     * 16. formatJson – handling of already pretty JSON (idempotence)
     *  ------------------------------------------------------------ */
    @Test
    public void testFormatJsonIdempotent() {
        String pretty = "{\n  \"a\":1,\n  \"b\":2\n}";
        String result = JsonIo.formatJson(pretty);
        // The pretty printer should leave a well‑formatted JSON unchanged (or at least still pretty)
        assertTrue(result.contains("\n"));
        assertTrue(result.contains("\"a\""));
    }

    /** ------------------------------------------------------------
     * 17. deepCopy with null source returns null
     *  ------------------------------------------------------------ */
    @Test
    public void testDeepCopyNullSource() {
        Person copy = JsonIo.deepCopy(null, null, null);
        assertNull(copy);
    }
}
