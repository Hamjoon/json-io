package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter.JsonClassWriter;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class JsonWriterTest {

    /* -------------------------------------------------
       Helper: a very small WriteOptions implementation
       ------------------------------------------------- */
    private static class SimpleWriteOptions implements WriteOptions {
        private final Map<Class<?>, List<Accessor>> accessorMap = new HashMap<>();
        private final Map<Class<?>, JsonClassWriter> customWriterMap = new HashMap<>();

        /* configuration flags – all false / defaults unless set explicitly */
        private boolean prettyPrint = false;
        private boolean writeLongsAsStrings = false;
        private boolean shortMetaKeys = false;
        private boolean neverShowType = false;
        private boolean alwaysShowType = false;
        private boolean forceMapAsTwoArrays = false;
        private boolean allowNanAndInfinity = true;
        private boolean skipNullFields = false;
        private boolean enumPublicFieldsOnly = false;

        SimpleWriteOptions setPrettyPrint(boolean v) { this.prettyPrint = v; return this; }
        SimpleWriteOptions setWriteLongsAsStrings(boolean v) { this.writeLongsAsStrings = v; return this; }
        SimpleWriteOptions setShortMetaKeys(boolean v) { this.shortMetaKeys = v; return this; }
        SimpleWriteOptions setNeverShowType(boolean v) { this.neverShowType = v; return this; }
        SimpleWriteOptions setAlwaysShowType(boolean v) { this.alwaysShowType = v; return this; }
        SimpleWriteOptions setForceMapAsTwoArrays(boolean v) { this.forceMapAsTwoArrays = v; return this; }
        SimpleWriteOptions setAllowNanAndInfinity(boolean v) { this.allowNanAndInfinity = v; return this; }
        SimpleWriteOptions setSkipNullFields(boolean v) { this.skipNullFields = v; return this; }
        SimpleWriteOptions setEnumPublicFieldsOnly(boolean v) { this.enumPublicFieldsOnly = v; return this; }

        SimpleWriteOptions addAccessors(Class<?> cls, List<Accessor> accessors) {
            accessorMap.put(cls, accessors);
            return this;
        }

        SimpleWriteOptions addCustomWriter(Class<?> cls, JsonClassWriter writer) {
            customWriterMap.put(cls, writer);
            return this;
        }

        @Override public boolean isPrettyPrint() { return prettyPrint; }
        @Override public boolean isWriteLongsAsStrings() { return writeLongsAsStrings; }
        @Override public boolean isSkipNullFields() { return skipNullFields; }
        @Override public boolean isForceMapOutputAsTwoArrays() { return forceMapAsTwoArrays; }
        @Override public boolean isAllowNanAndInfinity() { return allowNanAndInfinity; }
        @Override public boolean isEnumPublicFieldsOnly() { return enumPublicFieldsOnly; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getLruSize() { return 0; }
        @Override public ClassLoader getClassLoader() { return getClass().getClassLoader(); }
        @Override public boolean isShortMetaKeys() { return shortMetaKeys; }
        @Override public String getTypeNameAlias(String typeName) { return typeName; }
        @Override public Map<String, String> aliases() { return Collections.emptyMap(); }
        @Override public boolean isAlwaysShowingType() { return alwaysShowType; }
        @Override public boolean isNeverShowingType() { return neverShowType; }
        @Override public boolean isMinimalShowingType() { return false; }
        @Override public boolean isCustomWrittenClass(Class<?> clazz) { return customWriterMap.containsKey(clazz); }
        @Override public boolean isNotCustomWrittenClass(Class<?> clazz) { return !customWriterMap.containsKey(clazz); }
        @Override public List<Accessor> getAccessorsForClass(Class<?> c) { return accessorMap.getOrDefault(c, Collections.emptyList()); }
        @Override public boolean isLongDateFormat() { return false; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public JsonClassWriter getCustomWriter(Class<?> c) { return customWriterMap.get(c); }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public Object getCustomOption(String key) { return null; }
        @Override public Set<String> getIncludedFields(Class<?> c) { return Collections.emptySet(); }
        @Override public Set<String> getExcludedFields(Class<?> c) { return Collections.emptySet(); }
    }

    /* -------------------------------------------------
       1.  Public method signatures (extracted)
       ------------------------------------------------- */
    // The signatures are listed here for documentation purposes.
    // public JsonWriter(OutputStream out)
    // public JsonWriter(OutputStream out, WriteOptions writeOptions)
    // public WriteOptions getWriteOptions()
    // protected Map<Object, Long> getObjVisited()
    // public Map<Object, Long> getObjsReferenced()
    // public void tabIn() throws IOException
    // public void newLine() throws IOException
    // public void tabOut() throws IOException
    // public boolean writeUsingCustomWriter(Object o, boolean showType, Writer output)
    // public boolean writeArrayElementIfMatching(Class<?> arrayComponentClass, Object o, boolean showType, Writer output)
    // protected boolean writeCustom(Class<?> arrayComponentClass, Object o, boolean showType, Writer output) throws IOException
    // public void write(Object obj)
    // protected void traceReferences(Object root)
    // public static boolean ensureJsonPrimitiveKeys(Map map)
    // public static void writeBasicString(Writer writer, String s) throws IOException
    // public static void writeJsonUtf8String(Writer output, String s) throws IOException
    // public void writeObject(Object obj, boolean showType, boolean bodyOnly) throws IOException
    // public void writeImpl(Object obj, boolean showType) throws IOException
    // public void flush()
    // public void close()
    // private String getId(Object o)

    /* -------------------------------------------------
       2. Basic functionality tests
       ------------------------------------------------- */

    @Test
    public void testGetWriteOptionsReturnsProvidedInstance() throws IOException {
        SimpleWriteOptions opts = new SimpleWriteOptions().setPrettyPrint(true);
        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream(), opts);
        assertSame("getWriteOptions should return the instance supplied to the constructor",
                opts, writer.getWriteOptions());
    }

    @Test
    public void testTabIndentationWithPrettyPrint() throws IOException {
        SimpleWriteOptions opts = new SimpleWriteOptions().setPrettyPrint(true);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos, opts);

        writer.tabIn();      // depth = +1
        writer.newLine();   // depth unchanged, just newline+indent
        writer.tabOut();    // depth = 0, newline+no indent

        String out = baos.toString("UTF-8");
        // Expected pattern: newline + two spaces, newline + two spaces, newline + zero spaces
        String[] lines = out.split(System.lineSeparator());
        assertEquals("Three newline calls expected", 3, lines.length);
        assertEquals("First line should be empty (just newline)", "", lines[0]);
        assertEquals("Second line should contain two spaces", "  ", lines[1]);
        assertEquals("Third line should be empty (depth back to 0)", "", lines[2]);
    }

    @Test
    public void testWriteByteArrayProducesExpectedJson() throws IOException {
        SimpleWriteOptions opts = new SimpleWriteOptions();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos, opts);
        byte[] data = new byte[] { 1, -2, 3 };
        writer.write(data);
        String json = baos.toString("UTF-8");
        assertEquals("[1,-2,3]", json);
    }

    @Test
    public void testWriteNullObjectProducesNullString() throws IOException {
        SimpleWriteOptions opts = new SimpleWriteOptions();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos, opts);
        writer.write(null);
        assertEquals("null", baos.toString("UTF-8"));
    }

    @Test
    public void testEnsureJsonPrimitiveKeys() {
        Map<String, Integer> stringKeyMap = new HashMap<>();
        stringKeyMap.put("one", 1);
        assertTrue(JsonWriter.ensureJsonPrimitiveKeys(stringKeyMap));

        Map<Object, Integer> mixedKeyMap = new HashMap<>();
        mixedKeyMap.put(1, 1);
        mixedKeyMap.put("two", 2);
        assertFalse(JsonWriter.ensureJsonPrimitiveKeys(mixedKeyMap));
    }

    @Test
    public void testWriteBasicStringEscapesQuotesAndBackslash() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter.writeBasicString(new java.io.OutputStreamWriter(baos, java.nio.charset.StandardCharsets.UTF_8),
                "He said \"Hello\" \\ Test");
        String result = baos.toString("UTF-8");
        assertEquals("\"He said \\\"Hello\\\" \\\\ Test\"", result);
    }

    @Test
    public void testWriteJsonUtf8StringEscapesControlChars() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter.writeJsonUtf8String(new java.io.OutputStreamWriter(baos, java.nio.charset.StandardCharsets.UTF_8),
                "Line1\nLine2\t\b\f\r\"\\");
        String result = baos.toString("UTF-8");
        assertEquals("\"Line1\\nLine2\\t\\b\\f\\r\\\"\\\\\"", result);
    }

    /* -------------------------------------------------
       3.  Edge‑case / exception handling tests
       ------------------------------------------------- */

    @Test
    public void testWriteObjectWithCustomFields() throws IOException, NoSuchFieldException {
        // Simple POJO
        class Person {
            public String name;
            public int age;
            public Person(String n, int a) { name = n; age = a; }
        }

        // Build Accessors for the two fields
        Field fName = Person.class.getDeclaredField("name");
        Field fAge = Person.class.getDeclaredField("age");
        Accessor aName = Accessor.createFieldAccessor(fName, "name");
        Accessor aAge = Accessor.createFieldAccessor(fAge, "age");

        SimpleWriteOptions opts = new SimpleWriteOptions()
                .addAccessors(Person.class, Arrays.asList(aName, aAge));

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos, opts);
        Person p = new Person("Bob", 42);
        writer.write(p);
        String json = baos.toString("UTF-8");
        // Expected JSON: {"name":"Bob","age":42}
        assertTrue(json.contains("\"name\":\"Bob\""));
        assertTrue(json.contains("\"age\":42"));
    }

    @Test
    public void testWriteMapWithStringKeysUsesObjectNotation() throws IOException {
        SimpleWriteOptions opts = new SimpleWriteOptions();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos, opts);
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        writer.write(map);
        String json = baos.toString("UTF-8");
        // Should be {"a":1,"b":2}
        assertEquals("{\"a\":1,\"b\":2}", json);
    }

    @Test
    public void testWriteMapWithNonStringKeysFallsBackToTwoArrayForm() throws IOException {
        SimpleWriteOptions opts = new SimpleWriteOptions();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos, opts);
        Map<Object, Integer> map = new LinkedHashMap<>();
        map.put(1, 100);
        map.put("two", 200);
        writer.write(map);
        String json = baos.toString("UTF-8");
        // Expected form: {"@k":[1,"two"],"@e":[100,200]}
        assertTrue(json.contains("\"@k\":[1,\"two\"]"));
        assertTrue(json.contains("\"@e\":[100,200]"));
    }

    @Test
    public void testWriteUsingCustomWriterWhenNoCustomWriterReturnsFalse() throws IOException {
        SimpleWriteOptions opts = new SimpleWriteOptions();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos, opts);
        // No custom writer registered for Integer
        boolean result = writer.writeUsingCustomWriter(5, true, new java.io.OutputStreamWriter(baos));
        assertFalse("writeUsingCustomWriter should return false when no custom writer is registered", result);
    }

    @Test
    public void testWriteArrayElementIfMatchingWithMismatchedClassReturnsFalse() throws IOException {
        SimpleWriteOptions opts = new SimpleWriteOptions();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos, opts);
        // Component class is Number, object is String (not assignable) → false
        boolean result = writer.writeArrayElementIfMatching(Number.class, "string", false,
                new java.io.OutputStreamWriter(baos));
        assertFalse("writeArrayElementIfMatching should return false when class is not assignable", result);
    }

    @Test
    public void testWriteImplHandlesSecuritySensitiveTypesAsNull() throws IOException {
        SimpleWriteOptions opts = new SimpleWriteOptions();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos, opts);
        // ProcessBuilder is one of the security‑sensitive types
        ProcessBuilder pb = new ProcessBuilder();
        writer.writeImpl(pb, true);
        assertEquals("null", baos.toString("UTF-8"));
    }

    /* -------------------------------------------------
       4.  Custom writer integration test
       ------------------------------------------------- */
    @Test
    public void testWriteUsingCustomWriterInvokesRegisteredWriter() throws IOException {
        // Custom writer that outputs a fixed token
        JsonClassWriter myWriter = new JsonClassWriter() {
            @Override
            public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
                output.write("{\"custom\":true}");
            }

            @Override
            public boolean hasPrimitiveForm(WriterContext context) {
                return false;
            }
        };

        SimpleWriteOptions opts = new SimpleWriteOptions()
                .addCustomWriter(String.class, myWriter)
                .setNeverShowType(false); // allow type handling

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos, opts);
        // The string class is now considered a custom‑written class
        boolean result = writer.writeUsingCustomWriter("any", false,
                new java.io.OutputStreamWriter(baos));
        assertTrue("Custom writer should be invoked and return true", result);
        String json = baos.toString("UTF-8");
        assertEquals("{\"custom\":true}", json);
    }

    /* -------------------------------------------------
       5.  Verify that writeObject respects bodyOnly flag
       ------------------------------------------------- */
    @Test
    public void testWriteObjectBodyOnlyDoesNotEmitBraces() throws IOException, NoSuchFieldException {
        class Simple {
            public int x = 7;
        }
        Field f = Simple.class.getDeclaredField("x");
        Accessor accessor = Accessor.createFieldAccessor(f, "x");
        SimpleWriteOptions opts = new SimpleWriteOptions()
                .addAccessors(Simple.class, Collections.singletonList(accessor));

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos, opts);
        Simple s = new Simple();
        writer.writeObject(s, false, true); // bodyOnly = true
        String out = baos.toString("UTF-8");
        // Body only should be just: "x":7   (no surrounding braces)
        assertEquals("\"x\":7", out);
    }

}
