package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter.JsonClassWriter;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Writer;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class JsonWriterTest {

    /* ------------------------------------------------------------
     * Helper classes used in many tests
     * ------------------------------------------------------------ */
    public static class Person {
        public String name;
        public int age;

        public Person() {}
        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    public static class Node {
        public String id;
        public Node next;

        public Node(String id) { this.id = id; }
    }

    public enum Color { RED, GREEN, BLUE }

    /* ------------------------------------------------------------
     * 1. Basic POJO serialization – verify field order, @type handling
     * ------------------------------------------------------------ */
    @Test
    public void testWriteSimplePojo_defaultOptions() throws IOException {
        Person p = new Person("Alice", 30);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);               // default WriteOptions
        writer.write(p);
        writer.close();

        String json = baos.toString("UTF-8");
        // Default options always show @type (unless suppressed)
        assertTrue("Should contain @type", json.contains("\"@type\""));
        assertTrue("Should contain name field", json.contains("\"name\":\"Alice\""));
        assertTrue("Should contain age field", json.contains("\"age\":30"));
        // No pretty‑print, so no line‑separator should appear
        assertFalse("Should not contain newline when prettyPrint is off", json.contains(System.lineSeparator()));
    }

    /* ------------------------------------------------------------
     * 2. Primitive array handling – byte[], int[], boolean[]
     * ------------------------------------------------------------ */
    @Test
    public void testWritePrimitiveArrays() throws IOException {
        OutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        // byte array
        writer.write(new byte[]{1, -2, 127});
        writer.flush();
        String jsonBytes = out.toString();
        assertEquals("[1,-2,127]", jsonBytes.trim());

        // int array
        out = new ByteArrayOutputStream();
        writer = new JsonWriter(out);
        writer.write(new int[]{10, 20, 30});
        writer.flush();
        assertEquals("[10,20,30]", out.toString().trim());

        // boolean array
        out = new ByteArrayOutputStream();
        writer = new JsonWriter(out);
        writer.write(new boolean[]{true, false, true});
        writer.flush();
        assertEquals("[true,false,true]", out.toString().trim());
    }

    /* ------------------------------------------------------------
     * 3. Collection serialization with pretty‑print and short meta‑keys
     * ------------------------------------------------------------ */
    @Test
    public void testWriteCollection_prettyPrintShortMeta() throws IOException {
        List<String> list = Arrays.asList("a", "b", "c");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        WriteOptions options = WriteOptionsBuilder.builder()
                .setPrettyPrint(true)
                .setShortMetaKeys(true)
                .build();

        JsonWriter writer = new JsonWriter(baos, options);
        writer.write(list);
        writer.close();

        String json = baos.toString("UTF-8");
        // Should contain line breaks and indentation
        assertTrue(json.contains("\n"));
        // With short meta‑keys, array items are under "@e"
        assertTrue(json.contains("\"@e\":["));
    }

    /* ------------------------------------------------------------
     * 4. Map with String keys – optimized single‑object output
     * ------------------------------------------------------------ */
    @Test
    public void testWriteMapWithStringKeys_optimized() throws IOException {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        JsonWriter writer = new JsonWriter(baos);
        writer.write(map);
        writer.close();

        String json = baos.toString("UTF-8");
        // Optimized form: {"one":1,"two":2}
        assertTrue(json.startsWith("{"));
        assertTrue(json.contains("\"one\":1"));
        assertTrue(json.contains("\"two\":2"));
        // Should NOT contain "@k" or "@keys"
        assertFalse(json.contains("@k"));
        assertFalse(json.contains("@keys"));
    }

    /* ------------------------------------------------------------
     * 5. Map with non‑String keys – falls back to two‑array representation
     * ------------------------------------------------------------ */
    @Test
    public void testWriteMapWithNonStringKeys_twoArrayForm() throws IOException {
        Map<Integer, String> map = new LinkedHashMap<>();
        map.put(1, "one");
        map.put(2, "two");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        JsonWriter writer = new JsonWriter(baos);
        writer.write(map);
        writer.close();

        String json = baos.toString("UTF-8");
        // Should contain "@k" (short) or "@keys" (long) depending on default meta‑keys
        assertTrue(json.contains("@k") || json.contains("@keys"));
        // Keys array should contain 1 and 2 as numbers
        assertTrue(json.contains("1"));
        assertTrue(json.contains("2"));
        // Items array should contain the string values
        assertTrue(json.contains("\"one\""));
        assertTrue(json.contains("\"two\""));
    }

    /* ------------------------------------------------------------
     * 6. Cyclic reference handling – @id and @ref generation
     * ------------------------------------------------------------ */
    @Test
    public void testCyclicReference_idAndRef() throws IOException {
        Node a = new Node("A");
        Node b = new Node("B");
        a.next = b;
        b.next = a;               // cycle

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(a);
        writer.close();

        String json = baos.toString("UTF-8");
        // First object should contain an @id
        assertTrue(json.contains("\"@id\""));
        // Second occurrence (b.next) should be a @ref to the first id
        assertTrue(json.contains("\"@ref\""));
        // Verify that the same id number appears in both places
        String id = json.replaceAll(".*\"@id\":(\\d+).*", "$1");
        assertTrue(json.contains("\"@ref\":" + id));
    }

    /* ------------------------------------------------------------
     * 7. EnumSet serialization – both short and long meta‑key handling
     * ------------------------------------------------------------ */
    @Test
    public void testWriteEnumSet() throws IOException {
        EnumSet<Color> set = EnumSet.of(Color.RED, Color.BLUE);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Use options that write enum set the new way (short meta‑keys)
        WriteOptions options = WriteOptionsBuilder.builder()
                .setShortMetaKeys(true)
                .setEnumSetWrittenOldWay(false)
                .build();

        JsonWriter writer = new JsonWriter(baos, options);
        writer.write(set);
        writer.close();

        String json = baos.toString("UTF-8");
        // Should contain "@type":"java.util.EnumSet"
        assertTrue(json.contains("\"@type\":\"java.util.EnumSet\""));
        // Items should be string names of the enum constants
        assertTrue(json.contains("\"RED\""));
        assertTrue(json.contains("\"BLUE\""));
    }

    /* ------------------------------------------------------------
     * 8. Null handling and security‑type exclusions
     * ------------------------------------------------------------ */
    @Test
    public void testWriteNullAndSecurityTypes() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(null);
        writer.write(new ProcessBuilder());   // should become "null"
        writer.close();

        String json = baos.toString("UTF-8");
        // Two "null" literals back‑to‑back
        assertEquals("nullnull", json);
    }

    /* ------------------------------------------------------------
     * 9. writeJsonUtf8String – escaping of control characters
     * ------------------------------------------------------------ */
    @Test
    public void testWriteJsonUtf8StringEscapes() throws IOException {
        String special = "Line1\nLine2\t\"Quote\"\\Backslash\u0001";
        Writer w = new java.io.StringWriter();
        JsonWriter.writeJsonUtf8String(w, special);
        String result = w.toString();

        // Expected escaped form
        String expected = "\"Line1\\nLine2\\t\\\"Quote\\\"\\\\Backslash\\u0001\"";
        assertEquals(expected, result);
    }

    /* ------------------------------------------------------------
     * 10. ensureJsonPrimitiveKeys static utility
     * ------------------------------------------------------------ */
    @Test
    public void testEnsureJsonPrimitiveKeys() {
        Map<String, Integer> mapString = new HashMap<>();
        mapString.put("a", 1);
        assertTrue(JsonWriter.ensureJsonPrimitiveKeys(mapString));

        Map<Object, Integer> mapMixed = new HashMap<>();
        mapMixed.put(1, 2);
        mapMixed.put("b", 3);
        assertFalse(JsonWriter.ensureJsonPrimitiveKeys(mapMixed));
    }

    /* ------------------------------------------------------------
     * 11. writeObject with bodyOnly = true – used by custom writers
     * ------------------------------------------------------------ */
    @Test
    public void testWriteObject_bodyOnly() throws IOException {
        Person p = new Person("Bob", 45);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        // Directly invoke writeObject with bodyOnly = true
        writer.writeObject(p, true, true);
        writer.close();

        String json = baos.toString("UTF-8");
        // No surrounding braces because bodyOnly = true
        assertFalse(json.startsWith("{"));
        assertTrue(json.contains("\"name\":\"Bob\""));
        assertTrue(json.contains("\"age\":45"));
    }

    /* ------------------------------------------------------------
     * 12. writeOptionalReference – second write emits a @ref
     * ------------------------------------------------------------ */
    @Test
    public void testWriteOptionalReferenceEmitsRef() throws IOException {
        Person p = new Person("Cathy", 22);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        // First write – should emit full object with @id
        writer.write(p);
        // Second write – should emit only a reference
        writer.write(p);
        writer.close();

        String json = baos.toString("UTF-8");
        // Two occurrences: first object with @id, second with @ref
        assertTrue(json.indexOf("\"@id\"") < json.indexOf("\"@ref\""));
    }

    /* ------------------------------------------------------------
     * 13. writeArray with custom type (non‑Object[]), verify @type output
     * ------------------------------------------------------------ */
    @Test
    public void testWriteArrayWithNonObjectComponent() throws IOException {
        int[] ints = {5, 10, 15};
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Force type output via options
        WriteOptions options = WriteOptionsBuilder.builder()
                .setAlwaysShowingType(true)
                .build();

        JsonWriter writer = new JsonWriter(baos, options);
        writer.write(ints);
        writer.close();

        String json = baos.toString("UTF-8");
        // Since int[] is not Object[], a @type field must be present
        assertTrue(json.contains("\"@type\""));
        // Items should be under "@items" (long meta‑key default)
        assertTrue(json.contains("\"@items\":[5,10,15]"));
    }

    /* ------------------------------------------------------------
     * 14. writeMapBody with skip‑null‑fields option
     * ------------------------------------------------------------ */
    @Test
    public void testWriteMapSkipNullFields() throws IOException {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("present", "yes");
        map.put("absent", null);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        WriteOptions options = WriteOptionsBuilder.builder()
                .setSkipNullFields(true)
                .build();

        JsonWriter writer = new JsonWriter(baos, options);
        writer.write(map);
        writer.close();

        String json = baos.toString("UTF-8");
        // Null value should be omitted entirely
        assertTrue(json.contains("\"present\":\"yes\""));
        assertFalse(json.contains("\"absent\""));
    }

    /* ------------------------------------------------------------
     * 15. writeCollectionElement for primitive wrappers and strings
     * ------------------------------------------------------------ */
    @Test
    public void testWriteCollectionElementVariousTypes() throws IOException {
        List<Object> list = new ArrayList<>();
        list.add(true);                // Boolean
        list.add(3.14);                // Double
        list.add(123L);               // Long
        list.add("text");             // String
        list.add(new Person("Dave", 40)); // POJO

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(list);
        writer.close();

        String json = baos.toString("UTF-8");
        // Verify primitives are written directly
        assertTrue(json.contains("true"));
        assertTrue(json.contains("3.14"));
        // Long may be written as number (default) – ensure it's present
        assertTrue(json.contains("123"));
        // String is quoted
        assertTrue(json.contains("\"text\""));
        // POJO fields appear
        assertTrue(json.contains("\"name\":\"Dave\""));
        assertTrue(json.contains("\"age\":40"));
    }

    /* ------------------------------------------------------------
     * 16. verify tab/indentation logic with pretty‑print disabled
     * ------------------------------------------------------------ */
    @Test
    public void testTabMethodsDoNothingWhenPrettyPrintOff() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        // Directly call tabIn / tabOut / newLine – they should not affect output
        writer.tabIn();
        writer.newLine();
        writer.tabOut();

        // Write a simple array after the no‑op tabs
        writer.write(new int[]{1,2});
        writer.close();

        String json = baos.toString("UTF-8");
        // No newline characters should be present
        assertFalse(json.contains("\n"));
        assertEquals("[1,2]", json.trim());
    }

    /* ------------------------------------------------------------
     * 17. verify writePrimitive for Double NaN/Infinity handling
     * ------------------------------------------------------------ */
    @Test
    public void testWritePrimitiveDoubleNaNInfinity() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        WriteOptions options = WriteOptionsBuilder.builder()
                .setAllowNanAndInfinity(false)   // disallow
                .build();

        JsonWriter writer = new JsonWriter(baos, options);
        List<Double> list = Arrays.asList(Double.NaN, Double.POSITIVE_INFINITY, 1.23);
        writer.write(list);
        writer.close();

        String json = baos.toString("UTF-8");
        // NaN and Infinity become null, regular value stays
        assertTrue(json.contains("null"));
        assertTrue(json.contains("1.23"));
        // Exactly two nulls (for NaN and +Inf)
        assertEquals(2, json.split("null").length - 1);
    }

    /* ------------------------------------------------------------
     * 18. verify writeLongsAsStrings option
     * ------------------------------------------------------------ */
    @Test
    public void testWriteLongsAsStringsOption() throws IOException {
        List<Long> list = Arrays.asList(1234567890123L, 42L);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        WriteOptions options = WriteOptionsBuilder.builder()
                .setWriteLongsAsStrings(true)
                .build();

        JsonWriter writer = new JsonWriter(baos, options);
        writer.write(list);
        writer.close();

        String json = baos.toString("UTF-8");
        // Longs should be quoted strings because of the option
        assertTrue(json.contains("\"1234567890123\""));
        assertTrue(json.contains("\"42\""));
    }

    /* ------------------------------------------------------------
     * 19. verify that JsonWriter correctly handles empty collections
     * ------------------------------------------------------------ */
    @Test
    public void testWriteEmptyCollection() throws IOException {
        List<String> empty = Collections.emptyList();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(empty);
        writer.close();

        String json = baos.toString("UTF-8");
        // Empty collection without type/meta‑keys should be "[]"
        assertEquals("[]", json.trim());
    }

    /* ------------------------------------------------------------
     * 20. verify writeObject with bodyOnly = false includes braces
     * ------------------------------------------------------------ */
    @Test
    public void testWriteObjectFullObjectStructure() throws IOException {
        Person p = new Person("Eve", 27);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.writeObject(p, true, false);
        writer.close();

        String json = baos.toString("UTF-8");
        assertTrue(json.startsWith("{"));
        assertTrue(json.endsWith("}"));
        // Should contain @type and fields
        assertTrue(json.contains("\"@type\""));
        assertTrue(json.contains("\"name\":\"Eve\""));
        assertTrue(json.contains("\"age\":27"));
    }
}
