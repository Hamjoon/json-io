package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter.JsonClassWriter;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class JsonWriterTest {

    /* ----------------------------------------------------------------------
     * Minimal WriteOptions implementation used for the tests.
     * ---------------------------------------------------------------------- */
    private static class MinimalWriteOptions implements WriteOptions {
        private final boolean prettyPrint;
        private final boolean shortMetaKeys;
        private final boolean writeLongsAsStrings;
        private final boolean allowNanAndInfinity;
        private final boolean neverShowingType;
        private final boolean alwaysShowingType;

        MinimalWriteOptions(boolean prettyPrint, boolean shortMetaKeys,
                            boolean writeLongsAsStrings,
                            boolean allowNanAndInfinity,
                            boolean neverShowingType,
                            boolean alwaysShowingType) {
            this.prettyPrint = prettyPrint;
            this.shortMetaKeys = shortMetaKeys;
            this.writeLongsAsStrings = writeLongsAsStrings;
            this.allowNanAndInfinity = allowNanAndInfinity;
            this.neverShowingType = neverShowingType;
            this.alwaysShowingType = alwaysShowingType;
        }

        @Override public boolean isPrettyPrint() { return prettyPrint; }
        @Override public boolean isWriteLongsAsStrings() { return writeLongsAsStrings; }
        @Override public boolean isSkipNullFields() { return false; }
        @Override public boolean isForceMapOutputAsTwoArrays() { return false; }
        @Override public boolean isAllowNanAndInfinity() { return allowNanAndInfinity; }
        @Override public boolean isEnumPublicFieldsOnly() { return false; }
        @Override public boolean isEnumSetWrittenOldWay() { return false; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getLruSize() { return 0; }
        @Override public ClassLoader getClassLoader() { return Thread.currentThread().getContextClassLoader(); }
        @Override public boolean isShortMetaKeys() { return shortMetaKeys; }
        @Override public String getTypeNameAlias(String typeName) { return typeName; }
        @Override public Map<String, String> aliases() { return Collections.emptyMap(); }
        @Override public boolean isAlwaysShowingType() { return alwaysShowingType; }
        @Override public boolean isNeverShowingType() { return neverShowingType; }
        @Override public boolean isMinimalShowingType() { return false; }
        @Override public boolean isCustomWrittenClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomWrittenClass(Class<?> clazz) { return false; }
        @Override public List<Accessor> getAccessorsForClass(Class<?> c) {
            List<Accessor> list = new ArrayList<>();
            for (Field f : c.getDeclaredFields()) {
                f.setAccessible(true);
                list.add(Accessor.createFieldAccessor(f, f.getName()));
            }
            return list;
        }
        @Override public boolean isLongDateFormat() { return false; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public JsonClassWriter getCustomWriter(Class<?> c) { return null; }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) {
            Map<String, Field> map = new HashMap<>();
            for (Field f : c.getDeclaredFields()) {
                f.setAccessible(true);
                map.put(f.getName(), f);
            }
            return map;
        }
        @Override public Object getCustomOption(String key) { return null; }
        @Override public Set<String> getIncludedFields(Class<?> c) { return Collections.emptySet(); }
        @Override public Set<String> getExcludedFields(Class<?> c) { return Collections.emptySet(); }
    }

    private JsonWriter createWriter(MinimalWriteOptions opts) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        return new JsonWriter(baos, opts);
    }

    /* ----------------------------------------------------------------------
     * Helper to obtain the JSON output from a JsonWriter after a write.
     * ---------------------------------------------------------------------- */
    private String getOutput(JsonWriter writer) throws IOException {
        writer.flush();
        // The underlying writer is a FastWriter wrapping an OutputStreamWriter.
        // Use reflection to get the underlying ByteArrayOutputStream.
        try {
            java.lang.reflect.Field outField = JsonWriter.class.getDeclaredField("out");
            outField.setAccessible(true);
            Object fastWriter = outField.get(writer);
            java.lang.reflect.Field writerField = fastWriter.getClass().getDeclaredField("out");
            writerField.setAccessible(true);
            OutputStreamWriter osw = (OutputStreamWriter) writerField.get(fastWriter);
            java.lang.reflect.Field bosField = OutputStreamWriter.class.getDeclaredField("out");
            bosField.setAccessible(true);
            ByteArrayOutputStream bos = (ByteArrayOutputStream) bosField.get(osw);
            return bos.toString("UTF-8");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* ----------------------------------------------------------------------
     * 1. Pretty‑print tab handling (tabIn / newLine / tabOut)
     * ---------------------------------------------------------------------- */
    @Test
    public void testPrettyPrintTabMethods() throws IOException {
        MinimalWriteOptions opts = new MinimalWriteOptions(true, true,
                false, true, false, false);
        JsonWriter writer = createWriter(opts);
        writer.tabIn();                // depth = 1, writes newline + two spaces
        writer.out.write("X");         // write a marker
        writer.tabOut();               // depth back to 0, writes newline (no spaces)
        writer.out.write("Y");
        writer.flush();

        String result = getOutput(writer);
        String nl = System.lineSeparator();
        // Expected: newline + two spaces + X + newline + Y
        String expected = nl + "  " + "X" + nl + "Y";
        assertEquals(expected, result);
    }

    /* ----------------------------------------------------------------------
     * 2. writeImpl for primitive long when WriteLongsAsStrings = true
     * ---------------------------------------------------------------------- */
    @Test
    public void testWriteLongAsStringWithType() throws IOException {
        MinimalWriteOptions opts = new MinimalWriteOptions(false, false,
                true, true, false, false);
        JsonWriter writer = createWriter(opts);
        writer.writeImpl(Long.valueOf(123L), true);
        String json = getOutput(writer);
        // Should contain the @type for long and the numeric value as a string
        assertTrue(json.contains("\"@type\":\"long\""));
        assertTrue(json.contains("123"));
    }

    /* ----------------------------------------------------------------------
     * 3. writeImpl for an int[] array (primitive array handling)
     * ---------------------------------------------------------------------- */
    @Test
    public void testWriteIntArray() throws IOException {
        JsonWriter writer = createWriter(new MinimalWriteOptions(false, false,
                false, true, false, false));
        writer.writeImpl(new int[]{5, 6, 7}, false);
        String json = getOutput(writer);
        assertEquals("[5,6,7]", json);
    }

    /* ----------------------------------------------------------------------
     * 4. writeImpl for an empty Object[] array
     * ---------------------------------------------------------------------- */
    @Test
    public void testWriteEmptyObjectArray() throws IOException {
        JsonWriter writer = createWriter(new MinimalWriteOptions(false, false,
                false, true, false, false));
        writer.writeImpl(new Object[]{}, false);
        String json = getOutput(writer);
        assertEquals("[]", json);
    }

    /* ----------------------------------------------------------------------
     * 5. writeImpl for an empty collection
     * ---------------------------------------------------------------------- */
    @Test
    public void testWriteEmptyCollection() throws IOException {
        JsonWriter writer = createWriter(new MinimalWriteOptions(false, false,
                false, true, false, false));
        writer.writeImpl(Collections.emptyList(), false);
        String json = getOutput(writer);
        assertEquals("[]", json);
    }

    /* ----------------------------------------------------------------------
     * 6. writeImpl for a Map with only String keys (optimised object form)
     * ---------------------------------------------------------------------- */
    @Test
    public void testWriteMapWithStringKeys() throws IOException {
        JsonWriter writer = createWriter(new MinimalWriteOptions(false, false,
                false, true, false, false));
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", "text");
        writer.writeImpl(map, false);
        String json = getOutput(writer);
        // Order is preserved by LinkedHashMap
        assertEquals("{\"a\":1,\"b\":\"text\"}", json);
    }

    /* ----------------------------------------------------------------------
     * 7. ensureJsonPrimitiveKeys static method
     * ---------------------------------------------------------------------- */
    @Test
    public void testEnsureJsonPrimitiveKeys() {
        Map<String, Integer> ok = new HashMap<>();
        ok.put("x", 1);
        ok.put("y", 2);
        assertTrue(JsonWriter.ensureJsonPrimitiveKeys(ok));

        Map<Object, Integer> bad = new HashMap<>();
        bad.put(1, 1);
        bad.put("y", 2);
        assertFalse(JsonWriter.ensureJsonPrimitiveKeys(bad));
    }

    /* ----------------------------------------------------------------------
     * 8. writeJsonUtf8String – verify escaping of control characters,
     *    quotes, backslashes and a non‑ASCII character.
     * ---------------------------------------------------------------------- */
    @Test
    public void testWriteJsonUtf8StringEscaping() throws IOException {
        StringWriter sw = new StringWriter();
        String source = "line1\nline2\t\"quote\"\\backslash\u00A9";
        JsonWriter.writeJsonUtf8String(sw, source);
        String result = sw.toString();

        // Expected JSON string (quotes already added by method)
        String expected = "\"line1\\nline2\\t\\\"quote\\\"\\\\backslash©\"";
        assertEquals(expected, result);
    }

    /* ----------------------------------------------------------------------
     * 9. writeEnumSet – simple enum set handling
     * ---------------------------------------------------------------------- */
    private enum Color { RED, GREEN, BLUE }

    @Test
    public void testWriteEnumSet() throws IOException {
        JsonWriter writer = createWriter(new MinimalWriteOptions(false, false,
                false, true, false, false));
        EnumSet<Color> set = EnumSet.of(Color.GREEN);
        writer.writeImpl(set, false);
        String json = getOutput(writer);
        // Should contain the enum name and the @items array
        assertTrue(json.contains("\"GREEN\""));
        assertTrue(json.contains("\"@items\":["));
    }

    /* ----------------------------------------------------------------------
     * 10. writeObject for a simple POJO (field handling)
     * ---------------------------------------------------------------------- */
    public static class Person {
        private String name;
        private int age;
        public Person(String n, int a) { this.name = n; this.age = a; }
    }

    @Test
    public void testWriteObjectPojo() throws IOException {
        JsonWriter writer = createWriter(new MinimalWriteOptions(false, false,
                false, true, false, false));
        Person p = new Person("Bob", 30);
        writer.writeImpl(p, false);
        String json = getOutput(writer);
        // Both fields must be present
        assertTrue(json.contains("\"name\":\"Bob\""));
        assertTrue(json.contains("\"age\":30"));
    }

    /* ----------------------------------------------------------------------
     * 11. writeJsonObjectMapWithStringKeys – JsonObject acting as a map
     * ---------------------------------------------------------------------- */
    @Test
    public void testWriteJsonObjectMapWithStringKeys() throws IOException {
        JsonWriter writer = createWriter(new MinimalWriteOptions(false, false,
                false, true, false, false));
        JsonObject jo = new JsonObject();
        jo.put("x", 10);
        jo.put("y", "yval");
        writer.writeImpl(jo, false);
        String json = getOutput(writer);
        // Expected compact map representation
        assertTrue(json.contains("\"x\":10"));
        assertTrue(json.contains("\"y\":\"yval\""));
        // No meta‑keys like "@keys"
        assertFalse(json.contains("@keys"));
    }

    /* ----------------------------------------------------------------------
     * 12. writeCollectionElement – handling of primitives, strings and objects
     * ---------------------------------------------------------------------- */
    @Test
    public void testWriteCollectionElementVariousTypes() throws IOException {
        JsonWriter writer = createWriter(new MinimalWriteOptions(false, false,
                false, true, false, false));
        List<Object> list = Arrays.asList(
                true,
                3.14,
                42L,
                "hello",
                new Person("Ann", 22)
        );
        writer.writeImpl(list, false);
        String json = getOutput(writer);
        // Verify primitive representations
        assertTrue(json.contains("true"));
        assertTrue(json.contains("3.14"));
        assertTrue(json.contains("42"));
        assertTrue(json.contains("\"hello\""));
        // Verify nested object serialization
        assertTrue(json.contains("\"name\":\"Ann\""));
        assertTrue(json.contains("\"age\":22"));
    }

    /* ----------------------------------------------------------------------
     * 13. writeOptionalReference – ensure that a second reference to the same
     *     object is emitted as a @ref.
     * ---------------------------------------------------------------------- */
    @Test
    public void testWriteOptionalReference() throws IOException {
        JsonWriter writer = createWriter(new MinimalWriteOptions(false, false,
                false, true, false, false));
        List<Object> inner = new ArrayList<>();
        inner.add("first");
        List<Object> outer = new ArrayList<>();
        outer.add(inner);
        outer.add(inner); // second reference to same list

        writer.writeImpl(outer, false);
        String json = getOutput(writer);
        // The first occurrence should be a normal array, the second a reference
        assertTrue(json.contains("\"@ref\""));
    }

    /* ----------------------------------------------------------------------
     * 14. writeBasicString – simple wrapper that writes a quoted string
     * ---------------------------------------------------------------------- */
    @Test
    public void testWriteBasicString() throws IOException {
        StringWriter sw = new StringWriter();
        JsonWriter.writeBasicString(sw, "simple");
        assertEquals("\"simple\"", sw.toString());
    }

    /* ----------------------------------------------------------------------
     * 15. isForceType – various combinations of declared vs actual type
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsForceTypeLogic() throws IOException {
        JsonWriter writer = createWriter(new MinimalWriteOptions(false, false,
                false, true, false, false));

        // Primitive int declared, Integer actual – should force type
        assertTrue(writer.isForceType(Integer.class, int.class));

        // Same class – no need to force
        assertFalse(writer.isForceType(String.class, String.class));

        // Enum declared as Enum, actual as specific enum – should force if not the declared enum class
        assertTrue(writer.isForceType(Color.GREEN.getClass(), Enum.class));

        // Primitive long with writeLongsAsStrings false – should not force
        MinimalWriteOptions opts = new MinimalWriteOptions(false, false,
                false, true, false, false);
        JsonWriter w2 = createWriter(opts);
        assertFalse(w2.isForceType(Long.class, long.class));
    }
}
