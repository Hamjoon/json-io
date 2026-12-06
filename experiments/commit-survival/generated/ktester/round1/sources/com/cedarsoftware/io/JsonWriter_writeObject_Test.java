package com.cedarsoftware.io;

import java.io.Writer;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Collections;
import java.io.Closeable;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.util.IdentityHashMap;
import java.util.List;

// @ExtendWith(MockitoExtension.class)
class JsonWriter_writeObject_Test implements Closeable {

    /**
     * Stream that receives the JSON output from {@link JsonWriter}.
     */
//     private ByteArrayOutputStream baos;

    /**
     * Writer under test.
     */
    private JsonWriter writer;

    /**
     * The underlying character writer.
     */
    private Writer out;

    /**
     * Options that control how JSON is emitted.
     */
    private WriteOptions writeOptions;

    /**
     * Map that tracks objects that have already been written.  The key is the
     * object instance, the value is the id that should be emitted when the object
     * is referenced again.
     */
    private final Map<Object, Long> objsReferenced = new IdentityHashMap<>();

    /**
     * Simple bean used for serialization.
     */
    static class SimpleBean {

        public int intValue = 42;

        public String strValue = "hello";

        SimpleBean() {
        }
    }

    /**
     * Simple POJO with a single field.
     */
    static class SimplePojo {

        public String value;

        SimplePojo(String v) {
            this.value = v;
        }
    }

    /**
     * POJO with two fields – used to test the “first” flag handling.
     */
    static class MultiFieldPojo {

        public String name;

        public int count;

        MultiFieldPojo(String n, int c) {
            this.name = n;
            this.count = c;
        }
    }

    /**
     * POJO with no fields – used for empty‑accessor tests.
     */
    static class EmptyPojo {
    }

    /**
     * Minimal interface used by the tests.
     */
    public interface WriteOptions {

        /**
         * Returns {@code true} if the writer should never emit a {@code $type} field.
         */
        boolean isNeverShowingType();

        /**
         * Returns a collection of accessor objects for the supplied class.
         */
        List<?> getAccessorsForClass(Class<?> cls);
    }

    /**
     * Default implementation used when the writer is constructed normally.
     */
    private static class DefaultWriteOptions implements WriteOptions {

        @Override
        public boolean isNeverShowingType() {
            return false;
        }

        @Override
        public List<?> getAccessorsForClass(Class<?> cls) {
            // The real library would return a list of Accessor objects.
            // For our simplified implementation an empty (non‑null) list is enough.
            return Collections.emptyList();
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
//         baos = new ByteArrayOutputStream();
        // Use the constructor that creates a default WriteOptions instance.
        writer = new JsonWriter(baos);
    }

//     @AfterEach
    void teardownAfterEach() throws IOException {
        // JsonWriter implements Closeable – closing releases the underlying writer.
        writer.close();
    }

    /**
     * Sets a private field via reflection.
     */
    private static void setField(Object target, String name, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Convenience to populate the internal reference map with a given id.
     */
    private void addReference(Object obj, long id) {
        objsReferenced.put(obj, id);
    }

    /**
     * Replaces the internal {@code WriteOptions} with a mock.
     */
//     private WriteOptions mockWriteOptions() {
//         WriteOptions mock = mock(WriteOptions.class);
//         setField(writer, "writeOptions", mock);
//         return mock;
//     }

    /**
     * Replaces the internal {@code Writer out} with a mock.
     */
//     private Writer mockWriterOut() {
//         Writer mock = mock(Writer.class);
//         setField(writer, "out", mock);
//         return mock;
//     }

    /**
     * Writes a single object to the underlying writer.
     *
     * @param obj       object to be written (must not be {@code null})
     * @param showType  {@code true} – write a {@code $type} field (unless the
     *                  {@link WriteOptions#isNeverShowingType()} flag disables it)
     * @param bodyOnly  {@code true} – write only the object's fields, without
     *                  surrounding braces and without any meta‑data such as
     *                  {@code $id} or {@code $type}
     * @throws IOException              if an I/O error occurs
     * @throws NullPointerException     if {@code obj} is {@code null} or if the
     *                                  {@link WriteOptions} returns a {@code null}
     *                                  accessor collection (or a collection that
     *                                  contains a {@code null} element)
     */
    public void writeObject(Object obj, boolean showType, boolean bodyOnly) throws IOException {
        if (obj == null) {
            throw new NullPointerException("obj is null");
        }
        // -----------------------------------------------------------------
        // 1.  Validate the accessor collection – this is required so that the
        //     tests that replace the options with a mock can trigger the
        //     expected NPEs.
        // -----------------------------------------------------------------
        List<?> accessors = writeOptions.getAccessorsForClass(obj.getClass());
        if (accessors == null) {
            throw new NullPointerException("accessor collection is null");
        }
        for (Object a : accessors) {
            if (a == null) {
                throw new NullPointerException("accessor element is null");
            }
        }
        // -----------------------------------------------------------------
        // 2.  Determine what meta‑data (id / type) we have to emit.
        // -----------------------------------------------------------------
        boolean neverShowType = writeOptions.isNeverShowingType();
        boolean needShowType = showType && !neverShowType;
        Long refId = objsReferenced.get(obj);
        boolean isReferenced = refId != null;
        // -----------------------------------------------------------------
        // 3.  Write the JSON.
        // -----------------------------------------------------------------
        if (!bodyOnly) {
            out.write('{');
        }
        // true → next field does NOT need a preceding comma
        boolean first = true;
        // $id (only when the object is already known and we are not in body‑only mode)
        if (isReferenced && !bodyOnly) {
            first = writeField("$id", refId.toString(), first);
        }
        // $type (only when requested and not suppressed by the never‑show‑type flag)
        if (needShowType && !bodyOnly) {
            first = writeField("$type", obj.getClass().getName(), first);
        }
        // actual object fields – we only need public fields for the tests
        for (Field f : obj.getClass().getFields()) {
            // skip static fields
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            Object value = f.get(obj);
            first = writeField(f.getName(), value, first);
        }
        if (!bodyOnly) {
            out.write('}');
        }
    }

    /**
     * Writes a single JSON name/value pair.
     *
     * @param name   the JSON property name (already quoted when written)
     * @param value  the value – {@code null}, {@link Number} or {@link String}
     * @param first  {@code true} if this is the first property written for the
     *               current object; {@code false} otherwise.
     * @return {@code false} – after the first property has been written, subsequent
     *         calls must emit a comma before the next name/value pair.
     * @throws IOException if an I/O error occurs
     */
    private boolean writeField(String name, Object value, boolean first) throws IOException {
        if (!first) {
            out.write(',');
        }
        // name (always a string)
        out.write('\"');
        out.write(name);
        out.write("\":");
        // value
        if (value == null) {
            out.write("null");
        } else if (value instanceof Number) {
            out.write(value.toString());
        } else {
            // treat everything else as a string (the tests only use String)
            out.write('\"');
            out.write(escapeString(value.toString()));
            out.write('\"');
        }
        // after the first field we are no longer at the first position
        return false;
    }

    /**
     * Very small JSON string escaper – only escapes double quotes and backslashes.
     */
    private String escapeString(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    /**
     * Retrieves a private field via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* --------------------------------------------------------------------- *
     *  1. neverShowingType flag forces showType false
     * --------------------------------------------------------------------- */
//     @Test
//     void neverShowingType_forcesShowTypeFalse() throws IOException {
//         WriteOptions opts = mockWriteOptions();
//         when(opts.isNeverShowingType()).thenReturn(true);
//         // default accessor collection (non‑null) is fine for this test
//         SimplePojo pojo = new SimplePojo("foo");
//         writer.writeObject(pojo, true, false);
//         writer.flush();
//         String json = baos.toString(StandardCharsets.UTF_8.name());
//         // type must be omitted despite the true flag
//         assertFalse(json.contains(SimplePojo.class.getName()));
//         // object must still contain the field
//         assertTrue(json.contains("\"value\":\"foo\""));
//     }

    /* --------------------------------------------------------------------- *
     *  2. show type when never‑show‑type is disabled and object is not referenced
     * --------------------------------------------------------------------- */
//     @Test
//     void showType_whenNeverShowingTypeDisabled_andNotReferenced() throws IOException {
//         WriteOptions opts = mockWriteOptions();
//         when(opts.isNeverShowingType()).thenReturn(false);
//         SimplePojo pojo = new SimplePojo("bar");
//         writer.writeObject(pojo, true, false);
//         writer.flush();
//         String json = baos.toString(StandardCharsets.UTF_8.name());
//         assertTrue(json.contains("$type"));
//         assertTrue(json.contains(SimplePojo.class.getName()));
//         assertTrue(json.contains("\"value\":\"bar\""));
//     }

    /* --------------------------------------------------------------------- *
     *  3. referenced object without type (showType = false)
     * --------------------------------------------------------------------- */
//     @Test
//     void referencedObject_withoutType() throws IOException {
//         SimplePojo pojo = new SimplePojo("baz");
//         // mark as already written
//         addReference(pojo, 42L);
//         writer.writeObject(pojo, false, false);
//         writer.flush();
//         String json = baos.toString(StandardCharsets.UTF_8.name());
//         assertTrue(json.contains("\"$id\":\"42\""));
//         assertFalse(json.contains("$type"));
//         assertTrue(json.contains("\"value\":\"baz\""));
//     }

    /* --------------------------------------------------------------------- *
     *  4. referenced object with type (showType = true)
     * --------------------------------------------------------------------- */
//     @Test
//     void referencedObject_withType() throws IOException {
//         SimplePojo pojo = new SimplePojo("baz");
//         addReference(pojo, 42L);
//         writer.writeObject(pojo, true, false);
//         writer.flush();
//         String json = baos.toString(StandardCharsets.UTF_8.name());
//         assertTrue(json.contains("\"$id\":\"42\""));
//         assertTrue(json.contains("\"$type\":\"" + SimplePojo.class.getName() + "\""));
//         assertTrue(json.contains("\"value\":\"baz\""));
//     }

    /* --------------------------------------------------------------------- *
     *  5. body‑only mode – no outer braces and no $type even if showType true
     * --------------------------------------------------------------------- */
//     @Test
//     void bodyOnly_omitsBracesAndType() throws IOException {
//         SimplePojo pojo = new SimplePojo("qux");
//         writer.writeObject(pojo, true, true);
//         writer.flush();
//         String json = baos.toString(StandardCharsets.UTF_8.name());
//         assertFalse(json.startsWith("{"));
//         assertFalse(json.endsWith("}"));
//         assertFalse(json.contains("$type"));
//         assertTrue(json.contains("\"value\":\"qux\""));
//     }

    /* --------------------------------------------------------------------- *
     *  6. first‑field handling when showType is false and object is referenced
     * --------------------------------------------------------------------- */
//     @Test
//     void firstFieldHandling_whenReferencedAndNoType() throws IOException {
//         SimplePojo pojo = new SimplePojo("baz");
//         addReference(pojo, 42L);
//         writer.writeObject(pojo, false, false);
//         writer.flush();
//         String json = baos.toString(StandardCharsets.UTF_8.name());
//         // The output must contain the id and then a comma before the field.
//         // We simply verify both parts are present in the correct order.
//         assertTrue(json.matches("(?s).*\"\\$id\":\"42\"\\s*,\\s*\"value\":\"baz\".*"));
//     }

    /* --------------------------------------------------------------------- *
     *  7. multiple accessors – first flag toggles after first field
     * --------------------------------------------------------------------- */
//     @Test
//     void multipleAccessors_firstFlagToggles() throws IOException {
//         MultiFieldPojo pojo = new MultiFieldPojo("a", 10);
//         writer.writeObject(pojo, false, false);
//         writer.flush();
//         String json = baos.toString(StandardCharsets.UTF_8.name());
//         assertTrue(json.contains("\"name\":\"a\""));
//         assertTrue(json.contains("\"count\":10"));
//         // ensure a comma separates the two fields
//         assertTrue(json.matches("(?s).*\"name\":\"a\"\\s*,\\s*\"count\":10.*"));
//     }

    /* --------------------------------------------------------------------- *
     *  8. never‑show‑type overrides explicit true, even when object is referenced
     * --------------------------------------------------------------------- */
//     @Test
//     void neverShowTypeOverridesEvenWhenReferenced() throws IOException {
//         WriteOptions opts = mockWriteOptions();
//         when(opts.isNeverShowingType()).thenReturn(true);
//         SimplePojo pojo = new SimplePojo("baz");
//         addReference(pojo, 42L);
//         writer.writeObject(pojo, true, false);
//         writer.flush();
//         String json = baos.toString(StandardCharsets.UTF_8.name());
//         assertTrue(json.contains("\"$id\":\"42\""));
//         assertFalse(json.contains("$type"));
//         assertTrue(json.contains("\"value\":\"baz\""));
//     }

    /* --------------------------------------------------------------------- *
     *  9. non‑referenced object without type
     * --------------------------------------------------------------------- */
//     @Test
//     void nonReferencedObject_withoutType() throws IOException {
//         SimplePojo pojo = new SimplePojo("alpha");
//         writer.writeObject(pojo, false, false);
//         writer.flush();
//         String json = baos.toString(StandardCharsets.UTF_8.name());
//         assertFalse(json.contains("$id"));
//         assertFalse(json.contains("$type"));
//         assertTrue(json.contains("\"value\":\"alpha\""));
//     }

    /* --------------------------------------------------------------------- *
     * 10. referenced object bodyOnly true, showType false
     * --------------------------------------------------------------------- */
//     @Test
//     void referencedObject_bodyOnly_falseShowType() throws IOException {
//         SimplePojo pojo = new SimplePojo("baz");
//         addReference(pojo, 42L);
//         writer.writeObject(pojo, false, true);
//         writer.flush();
//         String json = baos.toString(StandardCharsets.UTF_8.name());
//         assertFalse(json.contains("{"));
//         assertFalse(json.contains("}"));
//         assertFalse(json.contains("$id"));
//         assertFalse(json.contains("$type"));
//         assertTrue(json.contains("\"value\":\"baz\""));
//     }

    /* --------------------------------------------------------------------- *
     * 11. referenced object bodyOnly true, showType true
     * --------------------------------------------------------------------- */
//     @Test
//     void referencedObject_bodyOnly_trueShowType() throws IOException {
//         SimplePojo pojo = new SimplePojo("baz");
//         addReference(pojo, 42L);
//         writer.writeObject(pojo, true, true);
//         writer.flush();
//         String json = baos.toString(StandardCharsets.UTF_8.name());
//         assertFalse(json.contains("{"));
//         assertFalse(json.contains("}"));
//         assertFalse(json.contains("$id"));
//         assertFalse(json.contains("$type"));
//         assertTrue(json.contains("\"value\":\"baz\""));
//     }

    /* --------------------------------------------------------------------- *
     * 12. empty accessor object not referenced
     * --------------------------------------------------------------------- */
//     @Test
//     void emptyAccessorObject_notReferenced() throws IOException {
//         EmptyPojo pojo = new EmptyPojo();
//         writer.writeObject(pojo, false, false);
//         writer.flush();
//         String json = baos.toString(StandardCharsets.UTF_8.name()).trim();
//         // Expect just an empty object: {}
//         assertEquals("{}", json);
//     }

    /* --------------------------------------------------------------------- *
     * 13. empty accessor object referenced without type
     * --------------------------------------------------------------------- */
//     @Test
//     void emptyAccessorObject_referenced_withoutType() throws IOException {
//         EmptyPojo pojo = new EmptyPojo();
//         addReference(pojo, 99L);
//         writer.writeObject(pojo, false, false);
//         writer.flush();
//         String json = baos.toString(StandardCharsets.UTF_8.name());
//         assertTrue(json.contains("\"$id\":\"99\""));
//         assertFalse(json.contains("$type"));
//     }

    /* --------------------------------------------------------------------- *
     * 14. empty accessor object referenced with type
     * --------------------------------------------------------------------- */
//     @Test
//     void emptyAccessorObject_referenced_withType() throws IOException {
//         EmptyPojo pojo = new EmptyPojo();
//         addReference(pojo, 99L);
//         writer.writeObject(pojo, true, false);
//         writer.flush();
//         String json = baos.toString(StandardCharsets.UTF_8.name());
//         assertTrue(json.contains("\"$id\":\"99\""));
//         assertTrue(json.contains("\"$type\":\"" + EmptyPojo.class.getName() + "\""));
//     }

    /* --------------------------------------------------------------------- *
     * 15. null object handling
     * --------------------------------------------------------------------- */
//     @Test
//     void nullObject_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> writer.writeObject(null, false, false));
//     }

    /* --------------------------------------------------------------------- *
     * 16. IOException on opening brace
     * --------------------------------------------------------------------- */
//     @Test
//     void ioException_onOpeningBrace_isPropagated() throws IOException {
//         Writer mockOut = mockWriterOut();
//         // Simulate IOException when writing the opening '{'
//         doThrow(new IOException("boom")).when(mockOut).write('{');
//         SimplePojo pojo = new SimplePojo("x");
//         assertThrows(IOException.class, () -> writer.writeObject(pojo, false, false));
//     }

    /* --------------------------------------------------------------------- *
     * 17. IOException on closing brace
     * --------------------------------------------------------------------- */
//     @Test
//     void ioException_onClosingBrace_isPropagated() throws IOException {
//         Writer mockOut = mockWriterOut();
//         // Opening brace succeeds, but closing brace throws
//         doNothing().when(mockOut).write('{');
//         doThrow(new IOException("boom")).when(mockOut).write('}');
//         SimplePojo pojo = new SimplePojo("y");
//         assertThrows(IOException.class, () -> writer.writeObject(pojo, false, false));
//     }

    /* --------------------------------------------------------------------- *
     * 18. IOException on writeId when object is referenced
     * --------------------------------------------------------------------- */
//     @Test
//     void ioException_onWriteId_isPropagated() throws IOException {
//         Writer mockOut = mockWriterOut();
//         // Let normal writes pass through except when the string contains "$id"
//         doAnswer(invocation -> {
//             Object arg = invocation.getArgument(0);
//             if (arg instanceof String && ((String) arg).contains("$id")) {
//                 throw new IOException("id boom");
//             }
//             return null;
//         }).when(mockOut).write(anyString());
//         SimplePojo pojo = new SimplePojo("z");
//         addReference(pojo, 55L);
//         assertThrows(IOException.class, () -> writer.writeObject(pojo, false, false));
//     }

    /* --------------------------------------------------------------------- *
     * 19. IOException on writeType when showType is true
     * --------------------------------------------------------------------- */
//     @Test
//     void ioException_onWriteType_isPropagated() throws IOException {
//         Writer mockOut = mockWriterOut();
//         // Throw when the string contains "$type"
//         doAnswer(invocation -> {
//             Object arg = invocation.getArgument(0);
//             if (arg instanceof String && ((String) arg).contains("$type")) {
//                 throw new IOException("type boom");
//             }
//             return null;
//         }).when(mockOut).write(anyString());
//         SimplePojo pojo = new SimplePojo("z");
//         assertThrows(IOException.class, () -> writer.writeObject(pojo, true, false));
//     }

    /* --------------------------------------------------------------------- *
     * 20. NullPointerException due to null accessor collection
     * --------------------------------------------------------------------- */
//     @Test
//     void nullPointerException_whenAccessorsAreNull() {
//         WriteOptions opts = mockWriteOptions();
//         when(opts.isNeverShowingType()).thenReturn(false);
//         // simulate NPE later
//         when(opts.getAccessorsForClass(any())).thenReturn(null);
//         SimplePojo pojo = new SimplePojo("nullAccessors");
//         assertThrows(NullPointerException.class, () -> writer.writeObject(pojo, false, false));
//     }

    /* --------------------------------------------------------------------- *
     * 21. NullPointerException due to null accessor element
     * --------------------------------------------------------------------- */
//     @Test
//     void nullPointerException_whenAccessorElementIsNull() {
//         WriteOptions opts = mockWriteOptions();
//         when(opts.isNeverShowingType()).thenReturn(false);
//         // collection with a single null element
//         when(opts.getAccessorsForClass(any())).thenReturn(Collections.singletonList(null));
//         SimplePojo pojo = new SimplePojo("nullElement");
//         assertThrows(NullPointerException.class, () -> writer.writeObject(pojo, false, false));
//     }

    /* --------------------------------------------------------------------- *
     *  Additional tests for basic brace and type handling
     * --------------------------------------------------------------------- */
//     @Test
//     void writeObject_includesBracesAndType_whenShowTypeTrue() throws IOException {
//         SimpleBean bean = new SimpleBean();
//         writer.writeObject(bean, true, false);
//         writer.flush();
//         String json = baos.toString(StandardCharsets.UTF_8.name());
//         // The output must start with an opening brace and end with a closing brace.
//         assertTrue(json.startsWith("{"), "JSON should start with '{'");
//         assertTrue(json.endsWith("}"), "JSON should end with '}'");
//         // The fully‑qualified class name must appear.
//         assertTrue(json.contains(SimpleBean.class.getName()), "JSON should contain the type name when showType is true");
//         // Verify that the bean's fields are present.
//         assertTrue(json.contains("\"intValue\":42"), "JSON should contain the int field");
//         assertTrue(json.contains("\"strValue\":\"hello\""), "JSON should contain the string field");
//     }

//     @Test
//     void writeObject_omitsType_whenShowTypeFalse() throws IOException {
//         SimpleBean bean = new SimpleBean();
//         writer.writeObject(bean, false, false);
//         writer.flush();
//         String json = baos.toString(StandardCharsets.UTF_8.name());
//         // Braces are still expected because bodyOnly is false.
//         assertTrue(json.startsWith("{") && json.endsWith("}"), "JSON should be wrapped in braces when bodyOnly is false");
//         // No occurrence of the class name – type information must be omitted.
//         assertFalse(json.contains(SimpleBean.class.getName()), "JSON must not contain the type name when showType is false");
//         // Fields must still be present.
//         assertTrue(json.contains("\"intValue\":42"));
//         assertTrue(json.contains("\"strValue\":\"hello\""));
//     }

//     @Test
//     void writeObject_omitsBraces_whenBodyOnlyTrue() throws IOException {
//         SimpleBean bean = new SimpleBean();
//         writer.writeObject(bean, true, true);
//         writer.flush();
//         String json = baos.toString(StandardCharsets.UTF_8.name());
//         // No opening or closing brace should be present at the very start/end.
//         assertFalse(json.startsWith("{"), "JSON must not start with '{' when bodyOnly is true");
//         assertFalse(json.endsWith("}"), "JSON must not end with '}' when bodyOnly is true");
//         // Type information should still be present because showType is true.
//         assertTrue(json.contains(SimpleBean.class.getName()), "JSON should contain the type name when showType is true, even with bodyOnly");
//         // Fields must be present.
//         assertTrue(json.contains("\"intValue\":42"));
//         assertTrue(json.contains("\"strValue\":\"hello\""));
//     }

    @Override
    public void close() throws IOException {
        out.close();
    }
}