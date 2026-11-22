package com.cedarsoftware.io;
import com.cedarsoftware.io.reflect.Accessor;


import org.junit.Test;
import org.junit.Before;
import java.io.*;
import java.util.*;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonWriterTest {

    private JsonWriter writer;
    private ByteArrayOutputStream out;
    private SimpleWriteOptions options;

    @Before
    public void setUp() {
        out = new ByteArrayOutputStream();
        options = new SimpleWriteOptions();
        writer = new JsonWriter(out, options);
    }

    /* ----------------------------------------------------------------------
     * Helper classes & utilities
     * ---------------------------------------------------------------------- */

    /** Minimal WriteOptions implementation used by the tests. */
    private static class SimpleWriteOptions implements WriteOptions {
        private final Map<Class<?>, JsonWriter.JsonClassWriter> customWriters = new HashMap<>();

        void addCustomWriter(Class<?> c, JsonWriter.JsonClassWriter w) {
            customWriters.put(c, w);
        }

        @Override public boolean isPrettyPrint() { return false; }
        @Override public boolean isWriteLongsAsStrings() { return false; }
        @Override public boolean isSkipNullFields() { return false; }
        @Override public boolean isForceMapOutputAsTwoArrays() { return false; }
        @Override public boolean isAllowNanAndInfinity() { return true; }
        @Override public boolean isEnumPublicFieldsOnly() { return false; }
        @Override public boolean isEnumSetWrittenOldWay() { return false; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getLruSize() { return 0; }
        @Override public ClassLoader getClassLoader() { return null; }
        @Override public boolean isShortMetaKeys() { return false; }
        @Override public String getTypeNameAlias(String typeName) { return typeName; }
        @Override public Map<String, String> aliases() { return Collections.emptyMap(); }
        @Override public boolean isAlwaysShowingType() { return false; }
        @Override public boolean isNeverShowingType() { return false; }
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
        @Override public JsonWriter.JsonClassWriter getCustomWriter(Class<?> c) {
            return customWriters.get(c);
        }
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

    /** Simple POJO used for various serialization tests. */
    public static class SimpleBean {
        public int a;
        public String b;
        public SimpleBean() {}
        public SimpleBean(int a, String b) { this.a = a; this.b = b; }
    }

    /** Class used to test cyclic references. */
    public static class Node {
        public Node next;
        public String name;
        public Node(String name) { this.name = name; }
    }

    /** Enum for EnumSet tests. */
    private enum Color { RED, GREEN, BLUE }

    /** Custom writer that outputs a constant JSON fragment. */
    public static class MyCustomWriter implements JsonWriter.JsonClassWriter {
        @Override
        public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
            output.write("{\"my\":42}");
        }
    }

    /** Utility to obtain the JSON string produced by the current writer. */
    private String json() {
        writer.flush();
        return out.toString();
    }

    /* ----------------------------------------------------------------------
     * 1. Public method extraction verification (basic sanity test)
     * ---------------------------------------------------------------------- */
    @Test
    public void testPublicMethodsExistence() {
        Set<String> expected = new HashSet<>(Arrays.asList(
                "JsonWriter(OutputStream)",
                "JsonWriter(OutputStream,WriteOptions)",
                "getWriteOptions",
                "getObjVisited",
                "getObjsReferenced",
                "tabIn",
                "newLine",
                "tabOut",
                "writeUsingCustomWriter",
                "writeArrayElementIfMatching",
                "write",
                "writeImpl",
                "flush",
                "close"
        ));

        Set<String> actual = new HashSet<>();
        for (java.lang.reflect.Method m : JsonWriter.class.getDeclaredMethods()) {
            if (java.lang.reflect.Modifier.isPublic(m.getModifiers())) {
                actual.add(m.getName() + "(" + String.join(",", Arrays.stream(m.getParameterTypes())
                        .map(Class::getSimpleName).toArray(String[]::new)) + ")");
            }
        }
        // Verify that at least the expected signatures are present.
        for (String sig : expected) {
            assertTrue("Missing method: " + sig, actual.stream().anyMatch(s -> s.startsWith(sig)));
        }
    }

    /* ----------------------------------------------------------------------
     * 2. Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testWriteNullProducesNull() {
        writer.write(null);
        assertEquals("null", json());
    }

    @Test
    public void testWriteSimpleBean() {
        SimpleBean bean = new SimpleBean(5, "test");
        writer.write(bean);
        // default output includes @type because of default options
        assertThat(json(), containsString("\"a\":5"));
        assertThat(json(), containsString("\"b\":\"test\""));
    }

    @Test
    public void testWriteIntArray() {
        int[] data = {1, 2, 3};
        writer.write(data);
        assertEquals("[1,2,3]", json());
    }

    @Test
    public void testWriteEmptyIntArray() {
        int[] empty = new int[0];
        writer.write(empty);
        assertEquals("[]", json());
    }

    @Test
    public void testWriteByteArrayEscaping() {
        byte[] bytes = {0, -1, 127};
        writer.write(bytes);
        // byteStrings maps each byte to its decimal string representation
        assertEquals("[0,-1,127]", json());
    }

    @Test
    public void testWriteCollectionWithNulls() {
        List<String> list = Arrays.asList("first", null, "third");
        writer.write(list);
        assertEquals("[\"first\",null,\"third\"]", json());
    }

    @Test
    public void testWriteMapWithStringKeys() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        writer.write(map);
        assertEquals("{\"one\":1,\"two\":2}", json());
    }

    @Test
    public void testWriteMapWithNonStringKeys() {
        Map<Object, String> map = new LinkedHashMap<>();
        map.put(10, "ten");
        map.put(true, "bool");
        writer.write(map);
        // Expected two‑array form because keys are not all strings
        assertThat(json(), containsString("\"@k\":[10,true]"));
        assertThat(json(), containsString("\"@e\":[\"ten\",\"bool\"]"));
    }

    @Test
    public void testEnsureJsonPrimitiveKeysUtility() {
        Map<String, Integer> good = new HashMap<>();
        good.put("a", 1);
        assertTrue(JsonWriter.ensureJsonPrimitiveKeys(good));

        Map<Object, Integer> bad = new HashMap<>();
        bad.put(1, 1);
        assertFalse(JsonWriter.ensureJsonPrimitiveKeys(bad));
    }

    @Test
    public void testWriteJsonUtf8StringEscaping() throws IOException {
        String raw = "a\"b\\c\n\r\t\b\f\u001F\u007F";
        StringWriter sw = new StringWriter();
        JsonWriter.writeJsonUtf8String(sw, raw);
        String expected = "\"a\\\"b\\\\c\\n\\r\\t\\b\\f\\u001f\\u007f\"";
        assertEquals(expected, sw.toString());
    }

    @Test
    public void testWriteBasicString() throws IOException {
        StringWriter sw = new StringWriter();
        JsonWriter.writeBasicString(sw, "hello");
        assertEquals("\"hello\"", sw.toString());
    }

    /* ----------------------------------------------------------------------
     * 3. Edge‑case & exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testWriteArrayElementIfMatching_MismatchedClass() {
        // array component type is Integer, element is String – should return false
        boolean result = writer.writeArrayElementIfMatching(Integer.class, "string", false, new OutputStreamWriter(new ByteArrayOutputStream()));
        assertFalse(result);
    }

    @Test
    public void testWriteUsingCustomWriter() throws IOException {
        // Register a custom writer for SimpleBean
        options.addCustomWriter(SimpleBean.class, new MyCustomWriter());

        SimpleBean bean = new SimpleBean(1, "x");
        writer.write(bean);
        // Custom writer writes a constant fragment
        assertEquals("{\"my\":42}", json());
    }

    @Test
    public void testCyclicReferenceProducesIdAndRef() {
        Node n1 = new Node("first");
        Node n2 = new Node("second");
        n1.next = n2;
        n2.next = n1; // cycle

        writer.write(n1);
        String result = json();

        // Verify that an @id appears for the first node and an @ref for the second occurrence
        assertThat(result, containsString("\"@id\":"));
        assertThat(result, containsString("\"@ref\":"));
    }

    @Test
    public void testEnumSetSerialization() {
        EnumSet<Color> set = EnumSet.of(Color.RED, Color.BLUE);
        writer.write(set);
        String result = json();

        // Should contain the enum type and items
        assertThat(result, containsString("\"@type\":\"java.util.EnumSet\""));
        assertThat(result, containsString("\"RED\""));
        assertThat(result, containsString("\"BLUE\""));
    }

    @Test
    public void testWriteLongAsStringOption() {
        // Enable the option to write longs as quoted strings
        options = new SimpleWriteOptions() {
            @Override public boolean isWriteLongsAsStrings() { return true; }
        };
        writer = new JsonWriter(out, options);
        Long value = 123456789L;
        writer.write(value);
        String result = json();

        // Expected format: {"@type":"long","@value":"123456789"} (exact format may vary)
        assertThat(result, containsString("\"@type\":\"long\""));
        assertThat(result, containsString("\"123456789\""));
    }

    @Test(expected = JsonIoException.class)
    public void testWriteUsingCustomWriterThrowsWhenWriterFails() {
        // Custom writer that deliberately throws IOException
        JsonWriter.JsonClassWriter badWriter = new JsonWriter.JsonClassWriter() {
            @Override public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
                throw new IOException("boom");
            }
        };
        options.addCustomWriter(SimpleBean.class, badWriter);
        SimpleBean bean = new SimpleBean(1, "x");
        // This should wrap the IOException in JsonIoException
        writer.write(bean);
    }

    /* ----------------------------------------------------------------------
     * 4. Tests exercising private utility methods via reflection
     * ---------------------------------------------------------------------- */

    @Test
    public void testWriteIdAndTypeViaReflection() throws Exception {
        // Force a referenced object to ensure writeId is invoked.
        SimpleBean bean = new SimpleBean(7, "seven");
        // First write to establish reference
        writer.write(bean);
        // Reset output buffer
        out.reset();
        // Write the same bean again – should emit @ref
        writer.write(bean);
        String result = json();
        assertThat(result, containsString("\"@ref\":"));
    }

    @Test
    public void testIsForceTypeLogic() throws Exception {
        java.lang.reflect.Method method = JsonWriter.class.getDeclaredMethod("isForceType", Class.class, Class.class);
        method.setAccessible(true);

        // Primitive vs wrapper – should not force type
        boolean same = (boolean) method.invoke(writer, int.class, int.class);
        assertFalse(same);

        // Different declared type – should force
        boolean different = (boolean) method.invoke(writer, Integer.class, Number.class);
        assertTrue(different);
    }
}
