package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter.JsonClassWriter;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static com.cedarsoftware.io.JsonValue.ID;
import static com.cedarsoftware.io.JsonValue.REF;
import static org.junit.Assert.*;

public class JsonWriterTest {

    /** Simple POJO used in several tests */
    public static class Node {
        public String name;
        public Node next;

        public Node(String name) {
            this.name = name;
        }
    }

    /** Helper to obtain the JSON string written by JsonWriter */
    private String writeToJson(Object obj) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(obj);
        writer.flush();
        return baos.toString(StandardCharsets.UTF_8.name());
    }

    /** 1. ensureJsonPrimitiveKeys – all‑string keys should return true */
    @Test
    public void testEnsureJsonPrimitiveKeys_AllStringKeys() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        assertTrue(JsonWriter.ensureJsonPrimitiveKeys(map));
    }

    /** 2. ensureJsonPrimitiveKeys – a non‑string key should return false */
    @Test
    public void testEnsureJsonPrimitiveKeys_NonStringKey() {
        Map<Object, Integer> map = new LinkedHashMap<>();
        map.put(1, 10);               // Integer key
        map.put("two", 20);
        assertFalse(JsonWriter.ensureJsonPrimitiveKeys(map));
    }

    /** 3. writeJsonUtf8String – verify escaping of control characters */
    @Test
    public void testWriteJsonUtf8String_Escaping() throws IOException {
        String input = "line1\nline2\t\"quote\"\\backslash\b\f\r";
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter.writeJsonUtf8String(new java.io.OutputStreamWriter(baos, StandardCharsets.UTF_8), input);
        String json = baos.toString(StandardCharsets.UTF_8.name());
        // The output must be a quoted JSON string with proper escapes
        assertEquals("\"line1\\nline2\\t\\\"quote\\\"\\\\backslash\\b\\f\\r\"", json);
    }

    /** 4. writeBasicString – simple string without any escaping */
    @Test
    public void testWriteBasicString() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter.writeBasicString(new java.io.OutputStreamWriter(baos, StandardCharsets.UTF_8), "simple");
        String json = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("\"simple\"", json);
    }

    /** 5. Empty collection should be written as [] (no object wrapper) */
    @Test
    public void testWriteEmptyCollection() throws IOException {
        List<Integer> empty = new ArrayList<>();
        String json = writeToJson(empty);
        assertEquals("[]", json);
    }

    /** 6. Empty array should be written as [] */
    @Test
    public void testWriteEmptyArray() throws IOException {
        int[] empty = new int[0];
        String json = writeToJson(empty);
        assertEquals("[]", json);
    }

    /** 7. Byte array – verify that negative values are correctly mapped via byteStrings */
    @Test
    public void testWriteByteArray() throws IOException {
        byte[] data = new byte[] { -128, -1, 0, 1, 127 };
        String json = writeToJson(data);
        // Expected JSON: [-128,-1,0,1,127]  (no quotes because primitive array)
        assertEquals("[-128,-1,0,1,127]", json);
    }

    /** 8. Map with only String keys should be written as a normal JSON object */
    @Test
    public void testWriteMapWithStringKeys() throws IOException {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        String json = writeToJson(map);
        // Order is preserved by LinkedHashMap
        assertEquals("{\"a\":1,\"b\":2}", json);
    }

    /** 9. Map with non‑String keys should be written using @keys / @items arrays */
    @Test
    public void testWriteMapWithNonStringKeys() throws IOException {
        Map<Integer, String> map = new LinkedHashMap<>();
        map.put(10, "ten");
        map.put(20, "twenty");
        String json = writeToJson(map);
        // Must contain the meta‑keys "@keys" and "@items"
        assertTrue(json.contains("\"@keys\""));
        assertTrue(json.contains("\"@items\""));
        // Verify the keys array appears before the items array
        int keysIdx = json.indexOf("\"@keys\"");
        int itemsIdx = json.indexOf("\"@items\"");
        assertTrue(keysIdx < itemsIdx);
    }

    /** 10. Object graph with a shared reference should emit a @ref */
    @Test
    public void testWriteObjectGraphWithReference() throws IOException {
        Node shared = new Node("shared");
        Node a = new Node("a");
        Node b = new Node("b");
        a.next = shared;
        b.next = shared; // shared is referenced twice

        // Write an array containing both a and b
        Object[] root = new Object[] { a, b };
        String json = writeToJson(root);

        // The first occurrence of the shared node gets an @id, the second a @ref
        assertTrue(json.contains("\"@id\""));
        assertTrue(json.contains("\"@ref\""));
        // Ensure the @ref value matches the @id value (both are numbers)
        String idValue = json.replaceAll(".*\"@id\":(\\d+).*", "$1");
        String refValue = json.replaceAll(".*\"@ref\":(\\d+).*", "$1");
        assertEquals(idValue, refValue);
    }

    /** 11. EnumSet serialization – should contain an "@enum" field */
    @Test
    public void testWriteEnumSet() throws IOException {
        EnumSet<TestEnum> set = EnumSet.of(TestEnum.ONE, TestEnum.TWO);
        String json = writeToJson(set);
        assertTrue(json.contains("\"@enum\""));
        // Verify that the enum values appear in the "@items" array
        assertTrue(json.contains("\"ONE\""));
        assertTrue(json.contains("\"TWO\""));
    }

    /** Helper enum for EnumSet test */
    private enum TestEnum { ONE, TWO, THREE }

    /** 12. Verify that writeObject correctly outputs fields in order and handles nulls */
    @Test
    public void testWriteObjectFieldsAndNulls() throws IOException {
        Node node = new Node("root");
        node.next = null; // explicit null field
        String json = writeToJson(node);
        // Expected: {"name":"root","next":null}
        assertEquals("{\"name\":\"root\",\"next\":null}", json);
    }

    /** 13. Verify that writeArray correctly forces type when element type differs from declared type */
    @Test
    public void testWriteArrayForceType() throws IOException {
        Object[] array = new Object[] { "string", 42 }; // int is not assignable to Object[] element type
        String json = writeToJson(array);
        // Both elements should be written, the integer without quotes
        assertEquals("[\"string\",42]", json);
    }

    /** 14. Verify that writeCollection correctly handles a collection of mixed types */
    @Test
    public void testWriteCollectionMixedTypes() throws IOException {
        List<Object> list = new ArrayList<>();
        list.add("text");
        list.add(123);
        list.add(true);
        String json = writeToJson(list);
        assertEquals("[\"text\",123,true]", json);
    }
}
