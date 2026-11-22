package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter.JsonClassWriter;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.io.*;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class JsonWriterTest {

    /* -----------------------------------------------------------------------
     * Helper classes and utilities
     * ---------------------------------------------------------------------*/

    /** Simple POJO used by several tests */
    public static class Person {
        public String name;
        public int age;

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    /** Class used to test custom writer registration */
    public static class CustomBean {
        public int id = 42;
    }

    /** Minimal delegating WriteOptions that forwards every call to a real delegate
     *  but allows us to override only the methods we need for a particular test. */
    private static class DelegatingWriteOptions implements WriteOptions {
        private final WriteOptions delegate;
        private final Map<Class<?>, JsonClassWriter> customWriters = new HashMap<>();

        DelegatingWriteOptions(WriteOptions delegate) {
            this.delegate = delegate;
        }

        /** Register a custom JsonClassWriter for a specific class */
        void addCustomWriter(Class<?> clazz, JsonClassWriter writer) {
            customWriters.put(clazz, writer);
        }

        /* -----  All methods simply delegate to the wrapped instance  ----- */
        @Override public boolean isPrettyPrint()                     { return delegate.isPrettyPrint(); }
        @Override public boolean isWriteLongsAsStrings()            { return delegate.isWriteLongsAsStrings(); }
        @Override public boolean isSkipNullFields()                 { return delegate.isSkipNullFields(); }
        @Override public boolean isForceMapOutputAsTwoArrays()      { return delegate.isForceMapOutputAsTwoArrays(); }
        @Override public boolean isAllowNanAndInfinity()            { return delegate.isAllowNanAndInfinity(); }
        @Override public boolean isEnumPublicFieldsOnly()           { return delegate.isEnumPublicFieldsOnly(); }
        @Override public boolean isEnumSetWrittenOldWay()           { return delegate.isEnumSetWrittenOldWay(); }
        @Override public boolean isCloseStream()                    { return delegate.isCloseStream(); }
        @Override public int getLruSize()                           { return delegate.getLruSize(); }
        @Override public ClassLoader getClassLoader()               { return delegate.getClassLoader(); }
        @Override public boolean isShortMetaKeys()                  { return delegate.isShortMetaKeys(); }
        @Override public String getTypeNameAlias(String typeName)   { return delegate.getTypeNameAlias(typeName); }
        @Override public Map<String, String> aliases()              { return delegate.aliases(); }
        @Override public boolean isAlwaysShowingType()              { return delegate.isAlwaysShowingType(); }
        @Override public boolean isNeverShowingType()               { return delegate.isNeverShowingType(); }
        @Override public boolean isMinimalShowingType()             { return delegate.isMinimalShowingType(); }
        @Override public boolean isCustomWrittenClass(Class<?> c)   { return delegate.isCustomWrittenClass(c); }
        @Override public boolean isNotCustomWrittenClass(Class<?> c){ return delegate.isNotCustomWrittenClass(c); }
        @Override public List<Accessor> getAccessorsForClass(Class<?> c){ return delegate.getAccessorsForClass(c); }
        @Override public boolean isLongDateFormat()                { return delegate.isLongDateFormat(); }
        @Override public boolean isNonReferenceableClass(Class<?> c){ return delegate.isNonReferenceableClass(c); }
        @Override public JsonClassWriter getCustomWriter(Class<?> c){ return customWriters.getOrDefault(c, delegate.getCustomWriter(c)); }
        @Override public void clearCaches()                         { delegate.clearCaches(); }
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c){ return delegate.getDeepDeclaredFields(c); }
        @Override public Object getCustomOption(String key)         { return delegate.getCustomOption(key); }
        @Override public Set<String> getIncludedFields(Class<?> c){ return delegate.getIncludedFields(c); }
        @Override public Set<String> getExcludedFields(Class<?> c){ return delegate.getExcludedFields(c); }
    }

    /** Simple custom writer that outputs {"custom":<id>} */
    private static final JsonClassWriter SIMPLE_CUSTOM_WRITER = new JsonClassWriter() {
        @Override public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
            CustomBean bean = (CustomBean) o;
            output.write("{\"custom\":");
            output.write(String.valueOf(bean.id));
            output.write('}');
        }

        @Override public boolean hasPrimitiveForm(WriterContext context) {
            return false;
        }

        @Override public String getTypeName(Object o) {
            return o.getClass().getSimpleName();
        }
    };

    /** Utility to create a JsonWriter with default options */
    private JsonWriter newWriter(OutputStream out) {
        // Use the library's default options
        WriteOptions defaultOpts = WriteOptionsBuilder.getDefaultWriteOptions();
        return new JsonWriter(out, defaultOpts);
    }

    /** Utility to create a JsonWriter with a delegating options that can be tweaked */
    private JsonWriter newWriter(OutputStream out, WriteOptions opts) {
        return new JsonWriter(out, opts);
    }

    /* -----------------------------------------------------------------------
     * 1. Basic primitive array handling
     * ---------------------------------------------------------------------*/

    @Test
    public void testWriteIntArray() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = newWriter(baos);
        writer.write(new int[]{5, -3, 0});
        writer.flush();
        assertEquals("[5,-3,0]", baos.toString("UTF-8"));
    }

    @Test
    public void testWriteByteArray() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = newWriter(baos);
        writer.write(new byte[]{-128, 0, 127});
        writer.flush();
        assertEquals("[-128,0,127]", baos.toString("UTF-8"));
    }

    @Test
    public void testWriteBooleanArray() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = newWriter(baos);
        writer.write(new boolean[]{true, false, true});
        writer.flush();
        assertEquals("[true,false,true]", baos.toString("UTF-8"));
    }

    /* -----------------------------------------------------------------------
     * 2. Object serialization (simple POJO)
     * ---------------------------------------------------------------------*/

    @Test
    public void testWriteSimpleObjectWithType() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = newWriter(baos);
        Person p = new Person("Alice", 28);
        writer.writeObject(p, true, false); // show @type
        writer.flush();

        String json = baos.toString("UTF-8");
        assertTrue(json.contains("\"@type\":\"" + Person.class.getName() + "\""));
        assertTrue(json.contains("\"name\":\"Alice\""));
        assertTrue(json.contains("\"age\":28"));
    }

    @Test
    public void testWriteSimpleObjectWithoutType() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = newWriter(baos);
        Person p = new Person("Bob", 35);
        writer.writeObject(p, false, false); // suppress @type
        writer.flush();

        String json = baos.toString("UTF-8");
        assertFalse(json.contains("@type"));
        assertTrue(json.contains("\"name\":\"Bob\""));
        assertTrue(json.contains("\"age\":35"));
    }

    /* -----------------------------------------------------------------------
     * 3. Reference handling (object appears twice)
     * ---------------------------------------------------------------------*/

    @Test
    public void testReferenceHandlingWithArray() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = newWriter(baos);
        Person shared = new Person("Carl", 42);
        Person[] arr = new Person[]{shared, shared};

        writer.write(arr);
        writer.flush();

        String json = baos.toString("UTF-8");
        // Expect first element to be a full object with @id, second element a @ref
        assertTrue(json.contains("\"@id\":"));
        assertTrue(json.contains("\"@ref\":"));
        // The two objects must not be identical strings (first contains fields, second only ref)
        assertTrue(json.indexOf("{\"@id\"") < json.indexOf("{\"@ref\""));
    }

    /* -----------------------------------------------------------------------
     * 4. Custom writer registration
     * ---------------------------------------------------------------------*/

    @Test
    public void testCustomWriterIsUsed() throws IOException {
        // Build a delegating options that knows about our custom writer
        WriteOptions defaultOpts = WriteOptionsBuilder.getDefaultWriteOptions();
        DelegatingWriteOptions opts = new DelegatingWriteOptions(defaultOpts);
        opts.addCustomWriter(CustomBean.class, SIMPLE_CUSTOM_WRITER);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = newWriter(baos, opts);
        writer.write(new CustomBean());
        writer.flush();

        String json = baos.toString("UTF-8");
        // The custom writer outputs {"custom":42}
        assertEquals("{\"custom\":42}", json);
    }

    /* -----------------------------------------------------------------------
     * 5. EnumSet handling
     * ---------------------------------------------------------------------*/

    private enum Color { RED, GREEN, BLUE }

    @Test
    public void testEnumSetSerialization() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = newWriter(baos);
        EnumSet<Color> set = EnumSet.of(Color.GREEN, Color.BLUE);
        writer.write(set);
        writer.flush();

        String json = baos.toString("UTF-8");
        // Expect @type for enum class and an @items array with the enum names
        assertTrue(json.contains("\"@type\":\"" + Color.class.getName() + "\""));
        assertTrue(json.contains("\"@items\":[\"GREEN\",\"BLUE\"]") ||
                   json.contains("\"@items\":[\"BLUE\",\"GREEN\"]"));
    }

    /* -----------------------------------------------------------------------
     * 6. Map with string keys vs non‑string keys
     * ---------------------------------------------------------------------*/

    @Test
    public void testEnsureJsonPrimitiveKeys() {
        Map<String, Integer> stringKeyMap = new LinkedHashMap<>();
        stringKeyMap.put("one", 1);
        stringKeyMap.put("two", 2);
        assertTrue(JsonWriter.ensureJsonPrimitiveKeys(stringKeyMap));

        Map<Object, Integer> mixedKeyMap = new LinkedHashMap<>();
        mixedKeyMap.put(1, 100);
        mixedKeyMap.put("two", 200);
        assertFalse(JsonWriter.ensureJsonPrimitiveKeys(mixedKeyMap));
    }

    /* -----------------------------------------------------------------------
     * 7. JSON string escaping – writeJsonUtf8String
     * ---------------------------------------------------------------------*/

    @Test
    public void testWriteJsonUtf8StringEscapes() throws IOException {
        String raw = "Quote:\" Backslash:\\ Control:\b\f\n\r\t Slash:/ \u00A9";
        StringWriter sw = new StringWriter();
        JsonWriter.writeJsonUtf8String(sw, raw);
        String escaped = sw.toString();

        // The result must start and end with quotes
        assertTrue(escaped.startsWith("\""));
        assertTrue(escaped.endsWith("\""));

        // Verify a few escaped sequences
        assertTrue(escaped.contains("\\\""));   // escaped quote
        assertTrue(escaped.contains("\\\\"));   // escaped backslash
        assertTrue(escaped.contains("\\b"));
        assertTrue(escaped.contains("\\f"));
        assertTrue(escaped.contains("\\n"));
        assertTrue(escaped.contains("\\r"));
        assertTrue(escaped.contains("\\t"));
        // The © character (U+00A9) is not escaped (UTF‑8 is allowed)
        assertTrue(escaped.contains("\u00A9"));
    }

    /* -----------------------------------------------------------------------
     * 8. writeBasicString – simple quoting without escaping
     * ---------------------------------------------------------------------*/

    @Test
    public void testWriteBasicString() throws IOException {
        StringWriter sw = new StringWriter();
        JsonWriter.writeBasicString(sw, "plain");
        assertEquals("\"plain\"", sw.toString());
    }

    /* -----------------------------------------------------------------------
     * 9. pretty‑print toggling – tabIn / tabOut / newLine
     * ---------------------------------------------------------------------*/

    private static class PrettyPrintOptions implements WriteOptions {
        private final WriteOptions delegate;
        PrettyPrintOptions(WriteOptions delegate) { this.delegate = delegate; }

        @Override public boolean isPrettyPrint() { return true; }
        // All other methods simply delegate
        @Override public boolean isWriteLongsAsStrings() { return delegate.isWriteLongsAsStrings(); }
        @Override public boolean isSkipNullFields() { return delegate.isSkipNullFields(); }
        @Override public boolean isForceMapOutputAsTwoArrays() { return delegate.isForceMapOutputAsTwoArrays(); }
        @Override public boolean isAllowNanAndInfinity() { return delegate.isAllowNanAndInfinity(); }
        @Override public boolean isEnumPublicFieldsOnly() { return delegate.isEnumPublicFieldsOnly(); }
        @Override public boolean isEnumSetWrittenOldWay() { return delegate.isEnumSetWrittenOldWay(); }
        @Override public boolean isCloseStream() { return delegate.isCloseStream(); }
        @Override public int getLruSize() { return delegate.getLruSize(); }
        @Override public ClassLoader getClassLoader() { return delegate.getClassLoader(); }
        @Override public boolean isShortMetaKeys() { return delegate.isShortMetaKeys(); }
        @Override public String getTypeNameAlias(String typeName) { return delegate.getTypeNameAlias(typeName); }
        @Override public Map<String, String> aliases() { return delegate.aliases(); }
        @Override public boolean isAlwaysShowingType() { return delegate.isAlwaysShowingType(); }
        @Override public boolean isNeverShowingType() { return delegate.isNeverShowingType(); }
        @Override public boolean isMinimalShowingType() { return delegate.isMinimalShowingType(); }
        @Override public boolean isCustomWrittenClass(Class<?> clazz) { return delegate.isCustomWrittenClass(clazz); }
        @Override public boolean isNotCustomWrittenClass(Class<?> clazz) { return delegate.isNotCustomWrittenClass(clazz); }
        @Override public List<Accessor> getAccessorsForClass(Class<?> c) { return delegate.getAccessorsForClass(c); }
        @Override public boolean isLongDateFormat() { return delegate.isLongDateFormat(); }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return delegate.isNonReferenceableClass(clazz); }
        @Override public JsonClassWriter getCustomWriter(Class<?> c) { return delegate.getCustomWriter(c); }
        @Override public void clearCaches() { delegate.clearCaches(); }
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return delegate.getDeepDeclaredFields(c); }
        @Override public Object getCustomOption(String key) { return delegate.getCustomOption(key); }
        @Override public Set<String> getIncludedFields(Class<?> c) { return delegate.getIncludedFields(c); }
        @Override public Set<String> getExcludedFields(Class<?> c) { return delegate.getExcludedFields(c); }
    }

    @Test
    public void testPrettyPrintAddsNewlinesAndIndentation() throws IOException {
        WriteOptions defaultOpts = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptions prettyOpts = new PrettyPrintOptions(defaultOpts);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = newWriter(baos, prettyOpts);
        List<Integer> list = Arrays.asList(1, 2, 3);
        writer.write(list);
        writer.flush();

        String json = baos.toString("UTF-8");
        // The pretty printed JSON should contain line breaks and two‑space indentation
        assertTrue(json.contains("\n"));
        assertTrue(json.contains("  \"@items\""));
    }

    /* -----------------------------------------------------------------------
     * 10. writeArrayElementIfMatching – custom writer for array elements
     * ---------------------------------------------------------------------*/

    @Test
    public void testWriteArrayElementIfMatchingUsesCustomWriter() throws IOException {
        // Register a custom writer for Integer
        WriteOptions defaultOpts = WriteOptionsBuilder.getDefaultWriteOptions();
        DelegatingWriteOptions opts = new DelegatingWriteOptions(defaultOpts);
        JsonClassWriter intWriter = new JsonClassWriter() {
            @Override public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
                output.write("{\"intVal\":" + o.toString() + "}");
            }
        };
        opts.addCustomWriter(Integer.class, intWriter);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = newWriter(baos, opts);

        Integer[] arr = new Integer[]{7, 8};
        writer.write(arr);
        writer.flush();

        String json = baos.toString("UTF-8");
        // Both elements should have been written by the custom writer
        assertTrue(json.contains("{\"intVal\":7}"));
        assertTrue(json.contains("{\"intVal\":8}"));
    }

    /* -----------------------------------------------------------------------
     * 11. writeOptionalReference – second reference becomes @ref
     * ---------------------------------------------------------------------*/

    @Test
    public void testWriteOptionalReferenceEmitsRef() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = newWriter(baos);
        List<Object> list = new ArrayList<>();
        Person p = new Person("Dana", 27);
        list.add(p);
        list.add(p); // second reference

        writer.write(list);
        writer.flush();

        String json = baos.toString("UTF-8");
        // Should contain both @id and @ref entries
        assertTrue(json.contains("\"@id\""));
        assertTrue(json.contains("\"@ref\""));
    }

    /* -----------------------------------------------------------------------
     * 12. writeMapWithStringKeys – map with only String keys writes as object
     * ---------------------------------------------------------------------*/

    @Test
    public void testWriteMapWithStringKeysProducesObjectNotation() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = newWriter(baos);
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        writer.write(map);
        writer.flush();

        String json = baos.toString("UTF-8");
        // Expected: {"a":1,"b":2} (order preserved because LinkedHashMap)
        assertEquals("{\"a\":1,\"b\":2}", json);
    }

    /* -----------------------------------------------------------------------
     * 13. writeMapWithStringKeys – map with non‑String key falls back to two‑array form
     * ---------------------------------------------------------------------*/

    @Test
    public void testWriteMapWithNonStringKeyFallsBackToTwoArrays() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = newWriter(baos);
        Map<Object, Integer> map = new LinkedHashMap<>();
        map.put(10, 100);
        map.put("ten", 10);
        writer.write(map);
        writer.flush();

        String json = baos.toString("UTF-8");
        // Should contain "@keys" and "@items"
        assertTrue(json.contains("\"@keys\""));
        assertTrue(json.contains("\"@items\""));
    }

    /* -----------------------------------------------------------------------
     * 14. writeJsonObjectArray – verify handling of null items and type forcing
     * ---------------------------------------------------------------------*/

    @Test
    public void testWriteJsonObjectArrayHandlesNullAndForceType() throws IOException {
        JsonObject jObj = new JsonObject();
        jObj.setItems(new Object[]{ "text", null, 5 });
        // raw type is Object[]
        jObj.setRawType(Object[].class);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = newWriter(baos);
        writer.write(jObj);
        writer.flush();

        String json = baos.toString("UTF-8");
        // The null entry must be written as literal null
        assertTrue(json.contains("\"text\""));
        assertTrue(json.contains("null"));
        // The integer should be written without type (primitive) but still present
        assertTrue(json.contains("5"));
    }

    /* -----------------------------------------------------------------------
     * 15. writeCollectionElement – primitive vs object handling
     * ---------------------------------------------------------------------*/

    @Test
    public void testWriteCollectionElementPrimitiveAndObject() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = newWriter(baos);
        List<Object> list = new ArrayList<>();
        list.add(true);               // Boolean
        list.add(3.14);               // Double
        list.add("hello");            // String
        list.add(new Person("Eve", 22)); // Object

        writer.write(list);
        writer.flush();

        String json = baos.toString("UTF-8");
        // Booleans and numbers are written directly
        assertTrue(json.contains("true"));
        assertTrue(json.contains("3.14"));
        // String must be quoted
        assertTrue(json.contains("\"hello\""));
        // The Person object should contain its fields
        assertTrue(json.contains("\"name\":\"Eve\""));
        assertTrue(json.contains("\"age\":22"));
    }

    /* -----------------------------------------------------------------------
     * 16. writeJsonObjectMapWithStringKeys – ensure empty map works
     * ---------------------------------------------------------------------*/

    @Test
    public void testWriteEmptyJsonObjectMapWithStringKeys() throws IOException {
        JsonObject jObj = new JsonObject();
        jObj.put("a", 1);
        jObj.remove("a"); // now empty

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = newWriter(baos);
        writer.write(jObj);
        writer.flush();

        String json = baos.toString("UTF-8");
        // Empty map should result in {} (no @type unless forced)
        assertEquals("{}", json);
    }

    /* -----------------------------------------------------------------------
     * 17. writeJsonObjectCollection – empty collection handling
     * ---------------------------------------------------------------------*/

    @Test
    public void testWriteEmptyJsonObjectCollection() throws IOException {
        JsonObject jObj = new JsonObject();
        jObj.setRawType(ArrayList.class); // declare collection type
        jObj.setItems(new Object[0]);    // empty items

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = newWriter(baos);
        writer.write(jObj);
        writer.flush();

        String json = baos.toString("UTF-8");
        // Empty collection should be [] (or {} with type if showType)
        assertTrue(json.equals("[]") || json.startsWith("{"));
    }

    /* -----------------------------------------------------------------------
     * 18. writeJsonObjectObject – null field skipping when option is enabled
     * ---------------------------------------------------------------------*/

    @Test
    public void testWriteJsonObjectObjectSkipsNullWhenOptionEnabled() throws IOException {
        // Build options that skip null fields
        WriteOptions defaultOpts = WriteOptionsBuilder.getDefaultWriteOptions();
        DelegatingWriteOptions opts = new DelegatingWriteOptions(defaultOpts) {
            @Override public boolean isSkipNullFields() { return true; }
        };

        JsonObject jObj = new JsonObject();
        jObj.put("present", "value");
        jObj.put("absent", null);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = newWriter(baos, opts);
        writer.write(jObj);
        writer.flush();

        String json = baos.toString("UTF-8");
        // Should contain only the non‑null entry
        assertTrue(json.contains("\"present\":\"value\""));
        assertFalse(json.contains("absent"));
    }
}
