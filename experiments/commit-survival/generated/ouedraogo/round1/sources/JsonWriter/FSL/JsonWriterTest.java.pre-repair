package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter.JsonClassWriter;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class JsonWriterTest {

    // -------------------------------------------------------------------------
    // Helper POJOs used in the tests
    // -------------------------------------------------------------------------
    public static class SimpleBean {
        public String name;
        public int count;

        public SimpleBean() { }

        public SimpleBean(String name, int count) {
            this.name = name;
            this.count = count;
        }
    }

    // -------------------------------------------------------------------------
    // 1. ensureJsonPrimitiveKeys – static utility
    // -------------------------------------------------------------------------
    @Test
    public void testEnsureJsonPrimitiveKeys() {
        Map<String, Integer> good = new HashMap<>();
        good.put("a", 1);
        good.put("b", 2);
        assertTrue(JsonWriter.ensureJsonPrimitiveKeys(good));

        Map<Object, Integer> bad = new HashMap<>();
        bad.put(1, 10);
        bad.put("c", 20);
        assertFalse(JsonWriter.ensureJsonPrimitiveKeys(bad));
    }

    // -------------------------------------------------------------------------
    // 2. writeBasicString – writes a quoted string without escaping
    // -------------------------------------------------------------------------
    @Test
    public void testWriteBasicString() throws Exception {
        StringWriter sw = new StringWriter();
        JsonWriter.writeBasicString(sw, "hello");
        assertEquals("\"hello\"", sw.toString());
    }

    // -------------------------------------------------------------------------
    // 3. writeJsonUtf8String – special‑character escaping
    // -------------------------------------------------------------------------
    @Test
    public void testWriteJsonUtf8StringEscapes() throws Exception {
        StringWriter sw = new StringWriter();
        String src = "a\b\f\n\r\t\\\""+(char)1;   // includes backspace, formfeed, newline, carriage‑return, tab, backslash, quote, and a control char (0x01)
        JsonWriter.writeJsonUtf8String(sw, src);
        // Expected: a\b\f\n\r\t\\\" and 0x01 as \u0001
        String expected = "\"a\\b\\f\\n\\r\\t\\\\\\\"\\u0001\"";
        assertEquals(expected, sw.toString());
    }

    // -------------------------------------------------------------------------
    // 4. Primitive array handling (byte[], int[], boolean[])
    // -------------------------------------------------------------------------
    @Test
    public void testWritePrimitiveByteArray() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        byte[] data = new byte[] { 1, -2, 0 };
        writer.writeImpl(data, false);
        writer.flush();
        assertEquals("[1,-2,0]", baos.toString("UTF-8"));
    }

    @Test
    public void testWritePrimitiveIntArray() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        int[] data = new int[] { 10, 20, 30 };
        writer.writeImpl(data, false);
        writer.flush();
        assertEquals("[10,20,30]", baos.toString("UTF-8"));
    }

    @Test
    public void testWritePrimitiveBooleanArray() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        boolean[] data = new boolean[] { true, false, true };
        writer.writeImpl(data, false);
        writer.flush();
        assertEquals("[true,false,true]", baos.toString("UTF-8"));
    }

    // -------------------------------------------------------------------------
    // 5. Empty collection handling
    // -------------------------------------------------------------------------
    @Test
    public void testWriteEmptyCollection() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        List<String> empty = Collections.emptyList();
        writer.writeImpl(empty, false);
        writer.flush();
        assertEquals("[]", baos.toString("UTF-8"));
    }

    // -------------------------------------------------------------------------
    // 6. Map with only String keys – should be written as a normal JSON object
    // -------------------------------------------------------------------------
    @Test
    public void testWriteMapWithStringKeys() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        writer.writeImpl(map, false);
        writer.flush();
        // Order is deterministic because we used LinkedHashMap
        assertEquals("{\"one\":1,\"two\":2}", baos.toString("UTF-8"));
    }

    // -------------------------------------------------------------------------
    // 7. Map with non‑String keys – falls back to two‑array representation
    // -------------------------------------------------------------------------
    @Test
    public void testWriteMapWithNonStringKeys() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        Map<Integer, String> map = new LinkedHashMap<>();
        map.put(10, "ten");
        map.put(20, "twenty");
        writer.writeImpl(map, false);
        writer.flush();
        String json = baos.toString("UTF-8");
        // Expect something like {"@keys":[10,20],"@items":["ten","twenty"]}
        assertTrue(json.contains("\"@keys\":[10,20]"));
        assertTrue(json.contains("\"@items\":[\"ten\",\"twenty\"]"));
    }

    // -------------------------------------------------------------------------
    // 8. Simple bean serialization – field order follows accessor list (reflection order)
    // -------------------------------------------------------------------------
    @Test
    public void testWriteSimpleBean() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        SimpleBean bean = new SimpleBean("bob", 42);
        writer.writeImpl(bean, false);
        writer.flush();
        // The default writer does not output @type for simple beans when showType==false
        // Expected JSON: {"name":"bob","count":42}
        assertEquals("{\"name\":\"bob\",\"count\":42}", baos.toString("UTF-8"));
    }

    // -------------------------------------------------------------------------
    // 9. Reference handling – same object appears twice in a collection
    // -------------------------------------------------------------------------
    @Test
    public void testWriteCollectionWithRepeatedReference() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        SimpleBean bean = new SimpleBean("alice", 7);
        List<SimpleBean> list = new ArrayList<>();
        list.add(bean);
        list.add(bean); // same instance twice

        writer.write(list);   // public write() performs tracing + serialization
        String json = baos.toString("UTF-8");

        // The first occurrence must contain an @id, the second a @ref
        assertTrue(json.contains("\"@id\":1"));
        assertTrue(json.contains("\"@ref\":1"));
        // Both objects must contain the bean fields
        assertTrue(json.contains("\"name\":\"alice\""));
        assertTrue(json.contains("\"count\":7"));
    }

    // -------------------------------------------------------------------------
    // 10. Array of objects with forced type (non‑Object[] array)
    // -------------------------------------------------------------------------
    @Test
    public void testWriteObjectArrayWithTypeInfo() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        SimpleBean[] array = new SimpleBean[] {
                new SimpleBean("x", 1),
                new SimpleBean("y", 2)
        };
        // writeImpl with showType = true forces a @type entry because the array type is not Object[]
        writer.writeImpl(array, true);
        writer.flush();
        String json = baos.toString("UTF-8");
        // Must contain a @type entry with the full class name of the array
        assertTrue(json.contains("\"@type\":\"" + SimpleBean[].class.getName() + "\""));
        // Verify that the items are written as an array
        assertTrue(json.contains("\"@items\":["));
        assertTrue(json.contains("\"name\":\"x\""));
        assertTrue(json.contains("\"name\":\"y\""));
    }

    // -------------------------------------------------------------------------
    // 11. Verify that writeChar correctly escapes control characters (indirectly via writeJsonUtf8String)
    // -------------------------------------------------------------------------
    @Test
    public void testWriteCharEscapingViaJsonUtf8String() throws Exception {
        StringWriter sw = new StringWriter();
        // Include a backspace (0x08) and a Unicode character > 0x7F
        String src = "\b\u00A9";
        JsonWriter.writeJsonUtf8String(sw, src);
        // Backspace -> \b, © (U+00A9) should be emitted as is because writer uses UTF‑8
        assertEquals("\"\\b©\"", sw.toString());
    }
}
