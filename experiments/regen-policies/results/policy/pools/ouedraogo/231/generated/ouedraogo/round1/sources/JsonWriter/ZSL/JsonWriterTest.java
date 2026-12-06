package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter.JsonClassWriter;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Writer;
import java.util.*;

import static org.junit.Assert.*;

public class JsonWriterTest {

    /** Simple POJO used for object‑serialization tests. */
    public static class Person {
        public String name;
        public int age;
        public Person() {}
        public Person(String name, int age) { this.name = name; this.age = age; }
    }

    /** Simple cyclic structure to test @id/@ref handling. */
    public static class Node {
        public int value;
        public Node next;
        public Node(int v) { this.value = v; }
    }

    /** Helper to obtain the JSON string written by a JsonWriter. */
    private static String writeJson(Object obj) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(obj);
        writer.flush();
        return baos.toString("UTF-8");
    }

    @Test
    public void testWriteBasicString() throws IOException {
        Writer w = new java.io.StringWriter();
        JsonWriter.writeBasicString(w, "simple");
        assertEquals("\"simple\"", w.toString());
    }

    @Test
    public void testWriteJsonUtf8StringEscapes() throws IOException {
        Writer w = new java.io.StringWriter();
        String src = "quote\" back\\ slash\b backspace\f formfeed\n newline\r carriage\u0001 control";
        JsonWriter.writeJsonUtf8String(w, src);
        String json = w.toString();
        // Verify that special characters are escaped correctly.
        assertTrue(json.contains("\\\""));
        assertTrue(json.contains("\\\\"));
        assertTrue(json.contains("\\b"));
        assertTrue(json.contains("\\f"));
        assertTrue(json.contains("\\n"));
        assertTrue(json.contains("\\r"));
        assertTrue(json.contains("\\u0001"));
        // The string must start and end with a double‑quote.
        assertTrue(json.startsWith("\""));
        assertTrue(json.endsWith("\""));
    }

    @Test
    public void testEnsureJsonPrimitiveKeys() {
        Map<String, Integer> stringKeyMap = new HashMap<>();
        stringKeyMap.put("a", 1);
        assertTrue(JsonWriter.ensureJsonPrimitiveKeys(stringKeyMap));

        Map<Object, Integer> mixedKeyMap = new HashMap<>();
        mixedKeyMap.put(1, 2);
        mixedKeyMap.put("b", 3);
        assertFalse(JsonWriter.ensureJsonPrimitiveKeys(mixedKeyMap));
    }

    @Test
    public void testPrimitiveArraySerialization() throws IOException {
        // int[]
        String intJson = writeJson(new int[]{1, 2, 3});
        assertEquals("[1,2,3]", intJson);

        // byte[]
        String byteJson = writeJson(new byte[]{-1, 0, 1});
        assertEquals("[-1,0,1]", byteJson);

        // short[]
        String shortJson = writeJson(new short[]{5, 6});
        assertEquals("[5,6]", shortJson);

        // long[]
        String longJson = writeJson(new long[]{10L, 20L});
        assertEquals("[10,20]", longJson);

        // float[]
        String floatJson = writeJson(new float[]{1.5f, 2.5f});
        assertEquals("[1.5,2.5]", floatJson);

        // double[]
        String doubleJson = writeJson(new double[]{3.14, 2.71});
        assertEquals("[3.14,2.71]", doubleJson);

        // boolean[]
        String boolJson = writeJson(new boolean[]{true, false, true});
        assertEquals("[true,false,true]", boolJson);
    }

    @Test
    public void testObjectArraySerialization() throws IOException {
        String[] arr = new String[]{"alpha", null, "beta"};
        String json = writeJson(arr);
        assertEquals("[\"alpha\",null,\"beta\"]", json);
    }

    @Test
    public void testEmptyArraySerialization() throws IOException {
        String[] empty = new String[0];
        String json = writeJson(empty);
        assertEquals("[]", json);
    }

    @Test
    public void testCollectionSerialization() throws IOException {
        List<String> list = Arrays.asList("x", "y", "z");
        String json = writeJson(list);
        assertEquals("[\"x\",\"y\",\"z\"]", json);
    }

    @Test
    public void testMapWithStringKeysSerialization() throws IOException {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        String json = writeJson(map);
        // Order is preserved by LinkedHashMap.
        assertEquals("{\"one\":1,\"two\":2}", json);
    }

    @Test
    public void testMapWithNonStringKeysSerialization() throws IOException {
        Map<Integer, String> map = new LinkedHashMap<>();
        map.put(1, "a");
        map.put(2, "b");
        String json = writeJson(map);
        // Should use the two‑array representation with "@k" and "@e".
        assertTrue(json.contains("\"@k\":[1,2]"));
        assertTrue(json.contains("\"@e\":[\"a\",\"b\"]"));
    }

    @Test
    public void testPojoSerialization() throws IOException {
        Person p = new Person("Bob", 30);
        String json = writeJson(p);
        // Default WriteOptions does not emit @type, only fields.
        assertEquals("{\"name\":\"Bob\",\"age\":30}", json);
    }

    @Test
    public void testCyclicReferenceSerialization() throws IOException {
        Node a = new Node(1);
        Node b = new Node(2);
        a.next = b;
        b.next = a; // cycle

        String json = writeJson(a);
        // The output must contain a reference marker ("@ref" or short "@r").
        assertTrue(json.contains("@ref") || json.contains("@r"));
        // It must also contain an identifier ("@id" or short "@i").
        assertTrue(json.contains("@id") || json.contains("@i"));
    }

    @Test
    public void testWriteObjectWithNullSkipping() throws IOException {
        // Create a POJO with a null field and enable skip‑null via WriteOptions.
        Person p = new Person();
        p.name = null;
        p.age = 0;

        // Build custom WriteOptions that skip null fields.
        WriteOptions options = WriteOptionsBuilder.builder()
                .skipNullFields(true)
                .build();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos, options);
        writer.write(p);
        writer.flush();
        String json = baos.toString("UTF-8");

        // The null field should be omitted; only age remains.
        assertEquals("{\"age\":0}", json);
    }

    @Test
    public void testWritePrimitiveLongAsStringOption() throws IOException {
        // Create WriteOptions that force longs to be written as strings.
        WriteOptions options = WriteOptionsBuilder.builder()
                .writeLongsAsStrings(true)
                .build();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos, options);
        writer.write(1234567890123L);
        writer.flush();
        String json = baos.toString("UTF-8");

        // Long should be emitted as an object with a type and the string value.
        assertTrue(json.contains("\"@type\":\"long\""));
        assertTrue(json.contains("\"1234567890123\""));
    }

    @Test
    public void testWriteArrayWithForceTypeOnElements() throws IOException {
        // EnumSet is not exercised directly, but we can test that forcing type on array elements works.
        // Create an array of Number where declared type is Object[].
        Object[] arr = new Number[]{Integer.valueOf(5), Double.valueOf(6.7)};
        String json = writeJson(arr);
        // Both elements should be written without extra @type because they are native JSON types.
        assertEquals("[5,6.7]", json);
    }

    @Test
    public void testWriteJsonUtf8StringWithUnicode() throws IOException {
        Writer w = new java.io.StringWriter();
        // Include a BMP Unicode character (e.g., Greek alpha) and a supplementary character (e.g., emoji).
        String src = "α\uD83D\uDE00"; // Greek alpha + 😀
        JsonWriter.writeJsonUtf8String(w, src);
        String json = w.toString();
        // The characters should appear verbatim (UTF‑8 output) inside the quotes.
        assertEquals("\"α😀\"", json);
    }

    @Test
    public void testWriteJsonObjectArray() throws IOException {
        // Build a JsonObject that represents an array of integers.
        JsonObject jo = new JsonObject();
        jo.setItems(new Object[]{1, 2, 3});
        jo.setValue(null); // not a map or collection
        String json = writeJson(jo);
        assertEquals("[1,2,3]", json);
    }

    @Test
    public void testWriteJsonObjectMapWithStringKeys() throws IOException {
        JsonObject jo = new JsonObject();
        jo.put("a", 10);
        jo.put("b", 20);
        String json = writeJson(jo);
        // Should be serialized as a normal map because all keys are strings.
        assertEquals("{\"a\":10,\"b\":20}", json);
    }

    @Test
    public void testWriteJsonObjectMapWithNonStringKeys() throws IOException {
        JsonObject jo = new JsonObject();
        jo.put(1, "one");
        jo.put(2, "two");
        String json = writeJson(jo);
        // Non‑string keys force two‑array representation.
        assertTrue(json.contains("\"@k\":[1,2]"));
        assertTrue(json.contains("\"@e\":[\"one\",\"two\"]"));
    }

    @Test
    public void testWriteJsonObjectCollection() throws IOException {
        JsonObject jo = new JsonObject();
        jo.setItems(new Object[]{"x", "y"});
        jo.setValue(null);
        // Mark it as a collection
        jo.put(JsonValue.TYPE, List.class.getName());
        String json = writeJson(jo);
        assertEquals("[\"x\",\"y\"]", json);
    }
}
