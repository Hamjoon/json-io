package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.StringWriter;
import java.util.*;

import static org.junit.Assert.*;

public class JsonWriterTest {

    /** Helper to create a JsonWriter that writes to a String for easy inspection. */
    private JsonWriter createWriter(StringWriter sw) {
        // Use the default WriteOptions supplied by the library.
        // The constructor that accepts an OutputStream creates a FastWriter internally,
        // but we can also use the Writer‑based constructor via reflection.
        // The simplest way is to wrap the StringWriter in an OutputStreamWriter
        // and let JsonWriter build its own FastWriter.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(new OutputStreamWriter(baos));
        // Replace the internal Writer with our StringWriter so we can read the result.
        // This uses reflection only on the test side – it does not modify library code.
        try {
            java.lang.reflect.Field outField = JsonWriter.class.getDeclaredField("out");
            outField.setAccessible(true);
            outField.set(writer, new FastWriter(sw));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return writer;
    }

    /** Test that the low‑level JSON string writer correctly escapes control characters,
     * quotes, backslashes and Unicode code points. */
    @Test
    public void testWriteJsonUtf8StringEscaping() throws Exception {
        StringWriter sw = new StringWriter();
        String input = "Quote:\" Backslash:\\ NewLine:\n Tab:\t Backspace:\b FormFeed:\f Control:\u0001 Euro:€";
        JsonWriter.writeJsonUtf8String(sw, input);
        String json = sw.toString();

        // The output must be a quoted JSON string
        assertTrue(json.startsWith("\""));
        assertTrue(json.endsWith("\""));

        // Verify escaped characters
        assertThat(json, Matchers.containsString("\\\""));   // quote
        assertThat(json, Matchers.containsString("\\\\"));   // backslash
        assertThat(json, Matchers.containsString("\\n"));   // newline
        assertThat(json, Matchers.containsString("\\t"));   // tab
        assertThat(json, Matchers.containsString("\\b"));   // backspace
        assertThat(json, Matchers.containsString("\\f"));   // form feed
        // Control character 0x01 should be escaped as \\u0001
        assertThat(json, Matchers.containsString("\\u0001"));
        // The Euro sign (U+20AC) is > 0x80, the writer writes it directly (UTF‑8)
        assertTrue(json.contains("€"));
    }

    /** ensureJsonPrimitiveKeys should return true only when every key is a String. */
    @Test
    public void testEnsureJsonPrimitiveKeys() {
        Map<String, Integer> stringKeyMap = new LinkedHashMap<>();
        stringKeyMap.put("one", 1);
        stringKeyMap.put("two", 2);
        assertTrue(JsonWriter.ensureJsonPrimitiveKeys(stringKeyMap));

        Map<Integer, String> intKeyMap = new LinkedHashMap<>();
        intKeyMap.put(1, "one");
        intKeyMap.put(2, "two");
        assertFalse(JsonWriter.ensureJsonPrimitiveKeys(intKeyMap));
    }

    /** Verify that a byte[] is written as a JSON array of numbers. */
    @Test
    public void testWriteByteArray() throws Exception {
        byte[] data = new byte[]{-128, 0, 127};
        StringWriter sw = new StringWriter();
        JsonWriter writer = createWriter(sw);
        writer.writeImpl(data, false);
        writer.flush();

        String json = sw.toString();
        assertEquals("[-128,0,127]", json);
    }

    /** Verify that a collection (List) is written correctly, both empty and non‑empty. */
    @Test
    public void testWriteCollection() throws Exception {
        // Non‑empty list
        List<Integer> list = Arrays.asList(1, 2, 3);
        StringWriter sw1 = new StringWriter();
        JsonWriter writer1 = createWriter(sw1);
        writer1.writeImpl(list, false);
        writer1.flush();
        assertEquals("[1,2,3]", sw1.toString());

        // Empty list
        List<String> empty = Collections.emptyList();
        StringWriter sw2 = new StringWriter();
        JsonWriter writer2 = createWriter(sw2);
        writer2.writeImpl(empty, false);
        writer2.flush();
        assertEquals("[]", sw2.toString());
    }

    /** Verify that a Map with only String keys is written as a normal JSON object. */
    @Test
    public void testWriteMapWithStringKeys() throws Exception {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 10);
        map.put("b", 20);
        StringWriter sw = new StringWriter();
        JsonWriter writer = createWriter(sw);
        writer.writeImpl(map, false);
        writer.flush();

        // Order is preserved because LinkedHashMap is used
        assertEquals("{\"a\":10,\"b\":20}", sw.toString());
    }

    /** Verify that a Map containing non‑String keys falls back to the two‑array form. */
    @Test
    public void testWriteMapWithNonStringKeys() throws Exception {
        Map<Integer, String> map = new LinkedHashMap<>();
        map.put(1, "one");
        map.put(2, "two");
        StringWriter sw = new StringWriter();
        JsonWriter writer = createWriter(sw);
        writer.writeImpl(map, false);
        writer.flush();

        String json = sw.toString();
        // Expect the long‑meta‑key form: "@keys" and "@items"
        assertTrue(json.contains("\"@keys\":[1,2]"));
        assertTrue(json.contains("\"@items\":[\"one\",\"two\"]"));
    }

    /** Simple POJO to test writeObject (field serialization). */
    public static class SimplePojo {
        public String text = "hello";
        public int number = 42;
    }

    /** Verify that writeObject serialises fields and respects the showType flag. */
    @Test
    public void testWriteObjectFields() throws Exception {
        SimplePojo pojo = new SimplePojo();
        StringWriter sw = new StringWriter();
        JsonWriter writer = createWriter(sw);
        // showType = false, bodyOnly = false
        writer.writeObject(pojo, false, false);
        writer.flush();

        String json = sw.toString();
        // No @type field should be present
        assertFalse(json.contains("@type"));
        // Both fields should appear
        assertTrue(json.contains("\"text\":\"hello\""));
        assertTrue(json.contains("\"number\":42"));
    }

    /** Enum used for EnumSet testing. */
    public enum Color { RED, GREEN, BLUE }

    /** Verify that an EnumSet is written with a @type (or @enum) and an @items array. */
    @Test
    public void testWriteEnumSet() throws Exception {
        EnumSet<Color> set = EnumSet.of(Color.RED, Color.BLUE);
        StringWriter sw = new StringWriter();
        JsonWriter writer = createWriter(sw);
        writer.writeImpl(set, true);   // force @type output
        writer.flush();

        String json = sw.toString();
        // The output must contain a @type field with the enum class name
        assertTrue(json.contains("\"@type\":\"" + Color.class.getName() + "\""));
        // The items array must contain the enum names as strings
        assertTrue(json.contains("\"@items\":[\"RED\",\"BLUE\"]") ||
                json.contains("\"@items\":[\"BLUE\",\"RED\"]"));
    }

    /** Classes that reference each other to trigger @id/@ref handling. */
    public static class Node {
        public String name;
        public Node next;
        public Node(String name) { this.name = name; }
    }

    /** Verify that cyclic references are emitted using @id and @ref meta‑keys. */
    @Test
    public void testWriteCyclicReference() throws Exception {
        Node a = new Node("A");
        Node b = new Node("B");
        a.next = b;
        b.next = a;   // cycle

        StringWriter sw = new StringWriter();
        JsonWriter writer = createWriter(sw);
        writer.writeImpl(a, true);   // force @type for clarity
        writer.flush();

        String json = sw.toString();

        // The JSON must contain an "@id" for the first occurrence of the object
        assertTrue(json.contains("\"@id\":"));
        // The JSON must contain an "@ref" that points back to the earlier object
        assertTrue(json.contains("\"@ref\":"));
        // Both objects should have a "name" field
        assertTrue(json.contains("\"name\":\"A\""));
        assertTrue(json.contains("\"name\":\"B\""));
    }
}
