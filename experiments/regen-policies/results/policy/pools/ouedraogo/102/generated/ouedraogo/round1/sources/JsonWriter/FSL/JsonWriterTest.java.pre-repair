package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter.JsonClassWriter;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;

import static org.junit.Assert.*;

public class JsonWriterTest {

    // Simple POJO used for reference tests
    public static class Simple {
        public String value;
        public Simple(String v) { this.value = v; }
    }

    @Test
    public void testWriteBasicString() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        JsonWriter.writeBasicString(writer.out, "hello");
        writer.flush();
        assertEquals("\"hello\"", baos.toString("UTF-8"));
    }

    @Test
    public void testWriteJsonUtf8StringEscaping() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        // string containing quote, backslash, newline, carriage return, tab, backspace, formfeed and a control char (0x01)
        String src = "Quote:\" Backslash:\\ NewLine:\n Carriage:\r Tab:\t Backspace:\b FormFeed:\f Ctrl:\u0001";
        JsonWriter.writeJsonUtf8String(writer.out, src);
        writer.flush();
        String json = baos.toString("UTF-8");
        // verify that special characters are escaped
        assertTrue(json.startsWith("\""));
        assertTrue(json.endsWith("\""));
        assertTrue(json.contains("\\\""));   // escaped quote
        assertTrue(json.contains("\\\\"));   // escaped backslash
        assertTrue(json.contains("\\n"));    // escaped newline
        assertTrue(json.contains("\\r"));    // escaped carriage return
        assertTrue(json.contains("\\t"));    // escaped tab
        assertTrue(json.contains("\\b"));    // escaped backspace
        assertTrue(json.contains("\\f"));    // escaped formfeed
        assertTrue(json.contains("\\u0001")); // escaped control char
    }

    @Test
    public void testEnsureJsonPrimitiveKeys() {
        Map<String, Integer> map1 = new LinkedHashMap<>();
        map1.put("a", 1);
        map1.put("b", 2);
        assertTrue(JsonWriter.ensureJsonPrimitiveKeys(map1));

        Map<Object, Integer> map2 = new LinkedHashMap<>();
        map2.put(1, 10);
        map2.put("c", 20);
        assertFalse(JsonWriter.ensureJsonPrimitiveKeys(map2));
    }

    @Test
    public void testWritePrimitiveArrays() throws IOException {
        // byte[]
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        JsonWriter w1 = new JsonWriter(baos1);
        w1.write(new byte[]{1, -2, 3});
        w1.flush();
        assertEquals("[1,-2,3]", baos1.toString("UTF-8"));

        // int[]
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter w2 = new JsonWriter(baos2);
        w2.write(new int[]{10, 20, 30});
        w2.flush();
        assertEquals("[10,20,30]", baos2.toString("UTF-8"));

        // boolean[]
        ByteArrayOutputStream baos3 = new ByteArrayOutputStream();
        JsonWriter w3 = new JsonWriter(baos3);
        w3.write(new boolean[]{true, false, true});
        w3.flush();
        assertEquals("[true,false,true]", baos3.toString("UTF-8"));
    }

    @Test
    public void testWriteObjectArrayWithStrings() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(new String[]{"alpha", "beta"});
        writer.flush();
        assertEquals("[\"alpha\",\"beta\"]", baos.toString("UTF-8"));
    }

    @Test
    public void testWriteEmptyArray() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(new int[0]);
        writer.flush();
        assertEquals("[]", baos.toString("UTF-8"));
    }

    @Test
    public void testWriteCollection() throws IOException {
        List<Integer> list = Arrays.asList(5, 6, 7);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(list);
        writer.flush();
        assertEquals("[5,6,7]", baos.toString("UTF-8"));
    }

    @Test
    public void testWriteMapWithStringKeys() throws IOException {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("x", 100);
        map.put("y", 200);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(map);
        writer.flush();
        // Order is insertion order for LinkedHashMap
        assertEquals("{\"x\":100,\"y\":200}", baos.toString("UTF-8"));
    }

    @Test
    public void testWriteMapWithNonStringKeysFallsBackToTwoArrays() throws IOException {
        Map<Object, Integer> map = new LinkedHashMap<>();
        map.put(1, 10);
        map.put("key", 20);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(map);
        writer.flush();
        String json = baos.toString("UTF-8");
        // Should contain the meta‑keys "@keys" and "@items"
        assertTrue(json.contains("\"@keys\""));
        assertTrue(json.contains("\"@items\""));
    }

    @Test
    public void testReferenceHandlingWithRepeatedObject() throws IOException {
        Simple a = new Simple("value");
        List<Object> list = new ArrayList<>();
        list.add(a);
        list.add(a); // same instance twice

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(list);
        writer.flush();

        String json = baos.toString("UTF-8");
        // The first occurrence must have an @id field, the second a @ref field
        assertTrue(json.contains("\"@id\""));
        assertTrue(json.contains("\"@ref\""));
        // Verify that the value field appears only once
        assertEquals(1, json.split("\"value\"").length - 1);
    }

    @Test
    public void testWriteEnumSet() throws IOException {
        EnumSet<Day> days = EnumSet.of(Day.MONDAY, Day.WEDNESDAY);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(days);
        writer.flush();

        String json = baos.toString("UTF-8");
        // Should contain the enum type and the items array with the enum names
        assertTrue(json.contains("\"@type\":\"java.util.EnumSet\"") || json.contains("\"@type\":\"java.util.EnumSet\""));
        assertTrue(json.contains("\"@items\""));
        assertTrue(json.contains("\"MONDAY\""));
        assertTrue(json.contains("\"WEDNESDAY\""));
    }

    // Simple enum used for the enum‑set test
    public enum Day { MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY }
}
