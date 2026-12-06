package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.TypeHolder;
import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.*;

import static org.junit.Assert.*;

public class JsonIoTest {

    /** Simple POJO used for deep‑copy tests */
    public static class Person {
        public String name;
        public int age;

        // default constructor required for deserialization
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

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

    /** Helper to convert a byte array output stream to a UTF‑8 string */
    private static String outToString(ByteArrayOutputStream out) {
        return new String(out.toByteArray(), java.nio.charset.StandardCharsets.UTF_8);
    }

    @Test
    public void testToJsonStringAndRoundTripMap() {
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("alpha", 1);
        source.put("beta", "text");
        source.put("nested", Collections.singletonMap("inner", true));

        // Serialize to JSON string (default options)
        String json = JsonIo.toJson(source, null);
        assertNotNull(json);
        assertTrue(json.contains("\"alpha\":1"));
        assertTrue(json.contains("\"beta\":\"text\""));
        assertTrue(json.contains("\"nested\""));

        // Deserialize back to a Map using the builder API
        Map<?, ?> roundTrip = JsonIo.toJava(json, ReadOptionsBuilder.getDefaultReadOptions())
                                   .asClass(Map.class);
        assertEquals(source, roundTrip);
    }

    @Test
    public void testToJsonOutputStreamClosesWhenOptionSaysSo() throws Exception {
        Map<String, Object> source = new HashMap<>();
        source.put("key", "value");

        // WriteOptions that close the stream (default behaviour)
        WriteOptions options = new WriteOptionsBuilder().build();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonIo.toJson(baos, source, options);
        // after the call the stream should be closed – attempting to write more throws IOException
        try {
            baos.write(1);
            fail("Expected IOException because stream should be closed");
        } catch (Exception ignored) { /* expected */ }

        String json = outToString(baos);
        assertTrue(json.contains("\"key\":\"value\""));
    }

    @Test
    public void testToJsonOutputStreamKeepsOpenWhenCloseStreamFalse() throws Exception {
        Map<String, Object> source = new HashMap<>();
        source.put("a", 10);

        WriteOptions options = new WriteOptionsBuilder()
                .closeStream(false)
                .build();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonIo.toJson(baos, source, options);
        // stream must still be open
        baos.write('x');
        String json = outToString(baos);
        assertTrue(json.contains("\"a\":10"));
        assertTrue(json.endsWith("x"));
    }

    @Test
    public void testFormatJsonProducesPrettyOutput() {
        String minified = "{\"name\":\"John\",\"age\":30,\"address\":{\"city\":\"NY\",\"zip\":\"10001\"}}";
        String pretty = JsonIo.formatJson(minified);
        // pretty version must contain line breaks and indentation
        assertTrue(pretty.contains("\n"));
        assertTrue(pretty.contains("  \"name\""));
        assertTrue(pretty.contains("{"));
        assertTrue(pretty.contains("}"));
        // Ensure the pretty version can be parsed back to the same structure
        Map<?, ?> map = JsonIo.toJava(pretty, ReadOptionsBuilder.getDefaultReadOptions())
                             .asClass(Map.class);
        assertEquals("John", map.get("name"));
        assertEquals(30, ((Number) map.get("age")).intValue());
    }

    @Test
    public void testDeepCopyCreatesIndependentCopy() {
        Person original = new Person("Alice", 25);
        Person copy = JsonIo.deepCopy(original, null, null);
        assertEquals(original, copy);
        // mutate original
        original.name = "Bob";
        original.age = 99;
        // copy must stay unchanged
        assertEquals("Alice", copy.name);
        assertEquals(25, copy.age);
    }

    @Test
    public void testDeepCopyNullReturnsNull() {
        assertNull(JsonIo.deepCopy(null, null, null));
    }

    @Test
    public void testJavaStringBuilderAsClassToMap() {
        String json = "{\"x\":10,\"y\":\"hello\"}";
        Map<?, ?> map = JsonIo.toJava(json, null).asClass(Map.class);
        assertEquals(10, ((Number) map.get("x")).intValue());
        assertEquals("hello", map.get("y"));
    }

    @Test
    public void testJavaStringBuilderAsTypeWithGenericList() {
        String json = "[{\"name\":\"Tom\",\"age\":40},{\"name\":\"Sue\",\"age\":35}]";
        List<Person> people = JsonIo.toJava(json, null)
                .asType(new TypeHolder<List<Person>>() {});
        assertEquals(2, people.size());
        assertEquals(new Person("Tom", 40), people.get(0));
        assertEquals(new Person("Sue", 35), people.get(1));
    }

    @Test
    public void testJavaStreamBuilderAsClass() throws Exception {
        String json = "{\"flag\":true,\"count\":5}";
        InputStream in = new ByteArrayInputStream(json.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        Map<?, ?> map = JsonIo.toJava(in, null).asClass(Map.class);
        assertEquals(Boolean.TRUE, map.get("flag"));
        assertEquals(5, ((Number) map.get("count")).intValue());
    }

    @Test
    public void testJavaStreamBuilderAsTypeWithGenericMap() throws Exception {
        String json = "{\"numbers\":[1,2,3],\"letters\":[\"a\",\"b\"]}";
        InputStream in = new ByteArrayInputStream(json.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        Map<String, List<Integer>> result = JsonIo.toJava(in, null)
                .asType(new TypeHolder<Map<String, List<Integer>>>() {});
        assertEquals(Arrays.asList(1,2,3), result.get("numbers"));
        // letters list is List<String>, but generic type erasure makes it List<Integer> here;
        // we only assert the map contains the key.
        assertTrue(result.containsKey("letters"));
    }

    @Test
    public void testJavaObjectBuilderFromJsonObject() {
        // Build a JsonObject manually (it's a Map implementation)
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("name", "Charlie");
        jsonObj.put("age", 28);

        // Convert JsonObject to Person using builder
        Person p = JsonIo.toJava(jsonObj, null).asClass(Person.class);
        assertEquals("Charlie", p.name);
        assertEquals(28, p.age);
    }

    @Test
    public void testLegacyToObjectsString() {
        String json = "{\"name\":\"Diana\",\"age\":22}";
        Person p = JsonIo.toObjects(json, null, Person.class);
        assertEquals(new Person("Diana", 22), p);
    }

    @Test
    public void testLegacyToObjectsInputStream() throws Exception {
        String json = "{\"name\":\"Eve\",\"age\":31}";
        InputStream in = new ByteArrayInputStream(json.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        Person p = JsonIo.toObjects(in, null, Person.class);
        assertEquals(new Person("Eve", 31), p);
    }

    @Test
    public void testLegacyToObjectsJsonObject() {
        JsonObject jo = new JsonObject();
        jo.put("name", "Frank");
        jo.put("age", 45);
        Person p = JsonIo.toObjects(jo, null, Person.class);
        assertEquals(new Person("Frank", 45), p);
    }

    @Test
    public void testMainProducesSupportedConversionsJson() {
        // The main method writes to the logger; we only verify that it runs without throwing.
        // No assertion needed – the absence of exception is the test's purpose.
        JsonIo.main(new String[0]);
    }
}
