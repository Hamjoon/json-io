package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo.JavaObjectBuilder;
import com.cedarsoftware.io.JsonIo.JavaStringBuilder;
import com.cedarsoftware.io.JsonIo.JavaStreamBuilder;
import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.*;

import static org.junit.Assert.*;

public class JsonIoTest {

    /** Simple POJO used for deep‑copy and toObjects tests. */
    public static class Person {
        private String name;
        private int age;

        // No‑arg constructor required for deserialization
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

    /* ------------------------------------------------------------
       1. Public method list (extracted from JsonIo)
       ------------------------------------------------------------
       public static String toJson(Object srcObject, WriteOptions writeOptions)
       public static void toJson(OutputStream out, Object source, WriteOptions writeOptions)
       public static JavaStringBuilder toJava(String json, ReadOptions readOptions)
       public static JavaStreamBuilder toJava(InputStream in, ReadOptions readOptions)
       public static JavaObjectBuilder toJava(JsonObject jsonObject, ReadOptions readOptions)
       public static String formatJson(String json)
       public static <T> T deepCopy(Object source, ReadOptions readOptions, WriteOptions writeOptions)
       public static <T> T toObjects(String json, ReadOptions readOptions, Class<T> rootType)
       public static <T> T toObjects(InputStream in, ReadOptions readOptions, Class<T> rootType)
       public static <T> T toObjects(JsonObject jsonObject, ReadOptions readOptions, Class<T> rootType)
       public static void main(String[] args)
    */

    /* ------------------------------------------------------------
       2. Basic functionality tests
       ------------------------------------------------------------ */

    @Test
    public void testToJsonSimpleMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("name", "Alice");
        map.put("age", 30);
        String json = JsonIo.toJson(map, null);
        // The order is preserved because we used LinkedHashMap
        assertEquals("{\"name\":\"Alice\",\"age\":30}", json);
    }

    @Test
    public void testToJsonNullObjectReturnsLiteralNull() {
        String json = JsonIo.toJson(null, null);
        assertEquals("null", json);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToJsonOutputStreamNullThrows() {
        JsonIo.toJson((OutputStream) null, new Object(), null);
    }

    @Test
    public void testToJsonWritesToOutputStreamAndClosesWhenDefault() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Map<String, String> map = new HashMap<>();
        map.put("k", "v");
        JsonIo.toJson(baos, map, null); // default options close the stream
        // After close, writing more bytes should cause an IOException
        try {
            baos.write('x');
            fail("Expected IOException because stream should be closed");
        } catch (Exception ignored) {
        }
        String json = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("{\"k\":\"v\"}", json);
    }

    @Test
    public void testFormatJsonPrettyPrints() {
        String minified = "{\"name\":\"Bob\",\"age\":25,\"address\":{\"city\":\"NY\",\"zip\":\"10001\"}}";
        String pretty = JsonIo.formatJson(minified);
        // The pretty printer inserts newlines and indentation – we just check for a newline
        assertTrue(pretty.contains("\n"));
        // And that the original keys are still present
        assertTrue(pretty.contains("\"name\""));
        assertTrue(pretty.contains("\"address\""));
    }

    @Test
    public void testDeepCopyCreatesIndependentObject() {
        Person original = new Person("John", 40);
        Person copy = JsonIo.deepCopy(original, null, null);
        assertNotSame(original, copy);
        assertEquals(original, copy);

        // Mutate original and verify copy does not change
        original.setName("Jane");
        assertEquals("John", copy.getName());
    }

    @Test
    public void testToObjectsDeprecatedStringPath() {
        String json = "{\"name\":\"Emma\",\"age\":22}";
        Person p = JsonIo.toObjects(json, null, Person.class);
        assertNotNull(p);
        assertEquals("Emma", p.getName());
        assertEquals(22, p.getAge());
    }

    @Test
    public void testToObjectsDeprecatedInputStreamPath() throws Exception {
        String json = "{\"name\":\"Liam\",\"age\":31}";
        ByteArrayInputStream bais = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        Person p = JsonIo.toObjects(bais, null, Person.class);
        assertNotNull(p);
        assertEquals("Liam", p.getName());
        assertEquals(31, p.getAge());
    }

    @Test
    public void testToObjectsDeprecatedJsonObjectPath() {
        // Build a JsonObject manually (it implements Map)
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("name", "Olivia");
        jsonObj.put("age", 28);
        Person p = JsonIo.toObjects(jsonObj, null, Person.class);
        assertNotNull(p);
        assertEquals("Olivia", p.getName());
        assertEquals(28, p.getAge());
    }

    /* ------------------------------------------------------------
       3. Edge‑case & exception tests
       ------------------------------------------------------------ */

    @Test
    public void testJavaStringBuilderParsesToMap() {
        String json = "{\"a\":1,\"b\":\"x\"}";
        JavaStringBuilder builder = JsonIo.toJava(json, null);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = builder.asClass(Map.class);
        assertEquals(2, map.size());
        assertEquals(1, ((Number) map.get("a")).intValue());
        assertEquals("x", map.get("b"));
    }

    @Test
    public void testJavaStringBuilderWithNullJsonProducesEmptyStringAndEmptyMap() {
        JavaStringBuilder builder = JsonIo.toJava(null, null);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = builder.asClass(Map.class);
        // Empty JSON string results in an empty Map (no exception)
        assertTrue(map.isEmpty());
    }

    @Test
    public void testJavaStreamBuilderParsesFromInputStream() throws Exception {
        String json = "{\"x\":10,\"y\":20}";
        ByteArrayInputStream bais = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        JavaStreamBuilder builder = JsonIo.toJava(bais, null);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = builder.asClass(Map.class);
        assertEquals(2, map.size());
        assertEquals(10, ((Number) map.get("x")).intValue());
        assertEquals(20, ((Number) map.get("y")).intValue());
    }

    @Test
    public void testJavaObjectBuilderConvertsJsonObjectToPojo() {
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("name", "Noah");
        jsonObj.put("age", 45);
        JavaObjectBuilder builder = JsonIo.toJava(jsonObj, null);
        Person p = builder.asClass(Person.class);
        assertNotNull(p);
        assertEquals("Noah", p.getName());
        assertEquals(45, p.getAge());
    }

    @Test(expected = JsonIoException.class)
    public void testFormatJsonWithInvalidInputThrowsException() {
        // Invalid JSON (missing closing brace) – JsonPrettyPrinter is expected to throw JsonIoException
        JsonIo.formatJson("{\"invalid\":123");
    }

    @Test
    public void testDeepCopyWithNullSourceReturnsNull() {
        Object copy = JsonIo.deepCopy(null, null, null);
        assertNull(copy);
    }

    /* ------------------------------------------------------------
       4. Additional sanity checks for the main method (no assertions,
          just ensure it runs without throwing)
       ------------------------------------------------------------ */
    @Test
    public void testMainRunsWithoutException() {
        JsonIo.main(new String[0]); // should log supported conversions, no exception expected
    }
}
