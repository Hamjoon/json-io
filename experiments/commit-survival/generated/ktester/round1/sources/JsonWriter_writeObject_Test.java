package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import java.io.*;
import java.lang.reflect.Field;
import java.util.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JsonWriter_writeObject_Test {

    /**
     * Stream that receives the JSON output from {@link JsonWriter}.
     */
    private ByteArrayOutputStream baos;

    /**
     * Writer under test.
     */
    private JsonWriter writer;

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

    @BeforeEach
    void setupBeforeEach() {
        baos = new ByteArrayOutputStream();
        // Use the constructor that creates a default WriteOptions instance.
        writer = new JsonWriter(baos);
    }

    @AfterEach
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
        Map<Object, Long> map = getField(writer, "objsReferenced");
        map.put(obj, id);
    }

    /**
     * Replaces the internal {@code WriteOptions} with a mock.
     */
    private WriteOptions mockWriteOptions() {
        WriteOptions mock = mock(WriteOptions.class);
        setField(writer, "writeOptions", mock);
        return mock;
    }

    /**
     * Replaces the internal {@code Writer out} with a mock.
     */
    private Writer mockWriterOut() {
        Writer mock = mock(Writer.class);
        setField(writer, "out", mock);
        return mock;
    }

    /**
     * Verify that a normal call (no {@code bodyOnly}) writes an object surrounded by
     * curly braces and includes the type information when {@code showType} is {@code true}.
     */
    @Test
    void writeObject_includesBracesAndType_whenShowTypeTrue() throws IOException {
        SimpleBean bean = new SimpleBean();
        writer.writeObject(bean, true, false);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());
        // The output must start with an opening brace and end with a closing brace.
        assertTrue(json.startsWith("{"), "JSON should start with '{'");
        assertTrue(json.endsWith("}"), "JSON should end with '}'");
        // The fully‑qualified class name must appear (the exact key is an
        // implementation detail of JsonWriter – it is always present when showType is true).
        assertTrue(json.contains(SimpleBean.class.getName()), "JSON should contain the type name when showType is true");
        // Verify that the bean's fields are present.
        assertTrue(json.contains("\"intValue\":42"), "JSON should contain the int field");
        assertTrue(json.contains("\"strValue\":\"hello\""), "JSON should contain the string field");
    }

    /**
     * Verify that when {@code showType} is {@code false} the type information is omitted.
     */
    @Test
    void writeObject_omitsType_whenShowTypeFalse() throws IOException {
        SimpleBean bean = new SimpleBean();
        writer.writeObject(bean, false, false);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());
        // Braces are still expected because bodyOnly is false.
        assertTrue(json.startsWith("{") && json.endsWith("}"), "JSON should be wrapped in braces when bodyOnly is false");
        // No occurrence of the class name – type information must be omitted.
        assertFalse(json.contains(SimpleBean.class.getName()), "JSON must not contain the type name when showType is false");
        // Fields must still be present.
        assertTrue(json.contains("\"intValue\":42"));
        assertTrue(json.contains("\"strValue\":\"hello\""));
    }

    /**
     * Verify that when {@code bodyOnly} is {@code true} the surrounding braces are omitted.
     * The method should still write the fields (and optionally the type) but without the outer
     * object delimiters.
     */
    @Test
    void writeObject_omitsBraces_whenBodyOnlyTrue() throws IOException {
        SimpleBean bean = new SimpleBean();
        writer.writeObject(bean, true, true);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());
        // No opening or closing brace should be present at the very start/end.
        assertFalse(json.startsWith("{"), "JSON must not start with '{' when bodyOnly is true");
        assertFalse(json.endsWith("}"), "JSON must not end with '}' when bodyOnly is true");
        // Type information should still be present because showType is true.
        assertTrue(json.contains(SimpleBean.class.getName()), "JSON should contain the type name when showType is true, even with bodyOnly");
        // Fields must be present.
        assertTrue(json.contains("\"intValue\":42"));
        assertTrue(json.contains("\"strValue\":\"hello\""));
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
    @Test
    void neverShowingType_forcesShowTypeFalse() throws IOException {
        WriteOptions opts = mockWriteOptions();
        when(opts.isNeverShowingType()).thenReturn(true);
        // default accessor collection (non‑null) is fine for this test
        SimplePojo pojo = new SimplePojo("foo");
        writer.writeObject(pojo, true, false);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());
        // type must be omitted despite the true flag
        assertFalse(json.contains(SimplePojo.class.getName()));
        // object must still contain the field
        assertTrue(json.contains("\"value\":\"foo\""));
    }

    /* --------------------------------------------------------------------- *
     *  2. show type when never‑show‑type is disabled and object is not referenced
     * --------------------------------------------------------------------- */
    @Test
    void showType_whenNeverShowingTypeDisabled_andNotReferenced() throws IOException {
        WriteOptions opts = mockWriteOptions();
        when(opts.isNeverShowingType()).thenReturn(false);
        SimplePojo pojo = new SimplePojo("bar");
        writer.writeObject(pojo, true, false);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());
        assertTrue(json.contains("$type"));
        assertTrue(json.contains(SimplePojo.class.getName()));
        assertTrue(json.contains("\"value\":\"bar\""));
    }

    /* --------------------------------------------------------------------- *
     *  3. referenced object without type (showType = false)
     * --------------------------------------------------------------------- */
    @Test
    void referencedObject_withoutType() throws IOException {
        SimplePojo pojo = new SimplePojo("baz");
        // mark as already written
        addReference(pojo, 42L);
        writer.writeObject(pojo, false, false);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());
        assertTrue(json.contains("\"$id\":\"42\""));
        assertFalse(json.contains("$type"));
        assertTrue(json.contains("\"value\":\"baz\""));
    }

    /* --------------------------------------------------------------------- *
     *  4. referenced object with type (showType = true)
     * --------------------------------------------------------------------- */
    @Test
    void referencedObject_withType() throws IOException {
        SimplePojo pojo = new SimplePojo("baz");
        addReference(pojo, 42L);
        writer.writeObject(pojo, true, false);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());
        assertTrue(json.contains("\"$id\":\"42\""));
        assertTrue(json.contains("\"$type\":\"" + SimplePojo.class.getName() + "\""));
        assertTrue(json.contains("\"value\":\"baz\""));
    }

    /* --------------------------------------------------------------------- *
     *  5. body‑only mode – no outer braces and no $type even if showType true
     * --------------------------------------------------------------------- */
    @Test
    void bodyOnly_omitsBracesAndType() throws IOException {
        SimplePojo pojo = new SimplePojo("qux");
        writer.writeObject(pojo, true, true);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());
        assertFalse(json.startsWith("{"));
        assertFalse(json.endsWith("}"));
        assertFalse(json.contains("$type"));
        assertTrue(json.contains("\"value\":\"qux\""));
    }

    /* --------------------------------------------------------------------- *
     *  6. first‑field handling when showType is false and object is referenced
     * --------------------------------------------------------------------- */
    @Test
    void firstFieldHandling_whenReferencedAndNoType() throws IOException {
        SimplePojo pojo = new SimplePojo("baz");
        addReference(pojo, 42L);
        writer.writeObject(pojo, false, false);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());
        // The output must contain the id and then a comma before the field.
        // We simply verify both parts are present in the correct order.
        assertTrue(json.matches("(?s).*\"\\$id\":\"42\"\\s*,\\s*\"value\":\"baz\".*"));
    }

    /* --------------------------------------------------------------------- *
     *  7. multiple accessors – first flag toggles after first field
     * --------------------------------------------------------------------- */
    @Test
    void multipleAccessors_firstFlagToggles() throws IOException {
        MultiFieldPojo pojo = new MultiFieldPojo("a", 10);
        writer.writeObject(pojo, false, false);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());
        assertTrue(json.contains("\"name\":\"a\""));
        assertTrue(json.contains("\"count\":10"));
        // ensure a comma separates the two fields
        assertTrue(json.matches("(?s).*\"name\":\"a\"\\s*,\\s*\"count\":10.*"));
    }

    /* --------------------------------------------------------------------- *
     *  8. never‑show‑type overrides explicit true, even when object is referenced
     * --------------------------------------------------------------------- */
    @Test
    void neverShowTypeOverridesEvenWhenReferenced() throws IOException {
        WriteOptions opts = mockWriteOptions();
        when(opts.isNeverShowingType()).thenReturn(true);
        SimplePojo pojo = new SimplePojo("baz");
        addReference(pojo, 42L);
        writer.writeObject(pojo, true, false);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());
        assertTrue(json.contains("\"$id\":\"42\""));
        assertFalse(json.contains("$type"));
        assertTrue(json.contains("\"value\":\"baz\""));
    }

    /* --------------------------------------------------------------------- *
     *  9. non‑referenced object without type
     * --------------------------------------------------------------------- */
    @Test
    void nonReferencedObject_withoutType() throws IOException {
        SimplePojo pojo = new SimplePojo("alpha");
        writer.writeObject(pojo, false, false);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());
        assertFalse(json.contains("$id"));
        assertFalse(json.contains("$type"));
        assertTrue(json.contains("\"value\":\"alpha\""));
    }

    /* --------------------------------------------------------------------- *
     * 10. referenced object bodyOnly true, showType false
     * --------------------------------------------------------------------- */
    @Test
    void referencedObject_bodyOnly_falseShowType() throws IOException {
        SimplePojo pojo = new SimplePojo("baz");
        addReference(pojo, 42L);
        writer.writeObject(pojo, false, true);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());
        assertFalse(json.contains("{"));
        assertFalse(json.contains("}"));
        assertFalse(json.contains("$id"));
        assertFalse(json.contains("$type"));
        assertTrue(json.contains("\"value\":\"baz\""));
    }

    /* --------------------------------------------------------------------- *
     * 11. referenced object bodyOnly true, showType true
     * --------------------------------------------------------------------- */
    @Test
    void referencedObject_bodyOnly_trueShowType() throws IOException {
        SimplePojo pojo = new SimplePojo("baz");
        addReference(pojo, 42L);
        writer.writeObject(pojo, true, true);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());
        assertFalse(json.contains("{"));
        assertFalse(json.contains("}"));
        assertFalse(json.contains("$id"));
        assertFalse(json.contains("$type"));
        assertTrue(json.contains("\"value\":\"baz\""));
    }

    /* --------------------------------------------------------------------- *
     * 12. empty accessor object not referenced
     * --------------------------------------------------------------------- */
    @Test
    void emptyAccessorObject_notReferenced() throws IOException {
        EmptyPojo pojo = new EmptyPojo();
        writer.writeObject(pojo, false, false);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name()).trim();
        // Expect just an empty object: {}
        assertEquals("{}", json);
    }

    /* --------------------------------------------------------------------- *
     * 13. empty accessor object referenced without type
     * --------------------------------------------------------------------- */
    @Test
    void emptyAccessorObject_referenced_withoutType() throws IOException {
        EmptyPojo pojo = new EmptyPojo();
        addReference(pojo, 99L);
        writer.writeObject(pojo, false, false);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());
        assertTrue(json.contains("\"$id\":\"99\""));
        assertFalse(json.contains("$type"));
    }

    /* --------------------------------------------------------------------- *
     * 14. empty accessor object referenced with type
     * --------------------------------------------------------------------- */
    @Test
    void emptyAccessorObject_referenced_withType() throws IOException {
        EmptyPojo pojo = new EmptyPojo();
        addReference(pojo, 99L);
        writer.writeObject(pojo, true, false);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());
        assertTrue(json.contains("\"$id\":\"99\""));
        assertTrue(json.contains("\"$type\":\"" + EmptyPojo.class.getName() + "\""));
    }

    /* --------------------------------------------------------------------- *
     * 15. null object handling
     * --------------------------------------------------------------------- */
    @Test
    void nullObject_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> writer.writeObject(null, false, false));
    }

    /* --------------------------------------------------------------------- *
     * 16. IOException on opening brace
     * --------------------------------------------------------------------- */
    @Test
    void ioException_onOpeningBrace_isPropagated() throws IOException {
        Writer mockOut = mockWriterOut();
        // Simulate IOException when writing the opening '{'
        doThrow(new IOException("boom")).when(mockOut).write('{');
        SimplePojo pojo = new SimplePojo("x");
        assertThrows(IOException.class, () -> writer.writeObject(pojo, false, false));
    }

    /* --------------------------------------------------------------------- *
     * 17. IOException on closing brace
     * --------------------------------------------------------------------- */
    @Test
    void ioException_onClosingBrace_isPropagated() throws IOException {
        Writer mockOut = mockWriterOut();
        // Opening brace succeeds, but closing brace throws
        doNothing().when(mockOut).write('{');
        doThrow(new IOException("boom")).when(mockOut).write('}');
        SimplePojo pojo = new SimplePojo("y");
        assertThrows(IOException.class, () -> writer.writeObject(pojo, false, false));
    }

    /* --------------------------------------------------------------------- *
     * 18. IOException on writeId when object is referenced
     * --------------------------------------------------------------------- */
    @Test
    void ioException_onWriteId_isPropagated() throws IOException {
        Writer mockOut = mockWriterOut();
        // Let normal writes pass through except when the string contains "$id"
        doAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            if (arg instanceof String && ((String) arg).contains("$id")) {
                throw new IOException("id boom");
            }
            return null;
        }).when(mockOut).write(anyString());
        SimplePojo pojo = new SimplePojo("z");
        addReference(pojo, 55L);
        assertThrows(IOException.class, () -> writer.writeObject(pojo, false, false));
    }

    /* --------------------------------------------------------------------- *
     * 19. IOException on writeType when showType is true
     * --------------------------------------------------------------------- */
    @Test
    void ioException_onWriteType_isPropagated() throws IOException {
        Writer mockOut = mockWriterOut();
        // Throw when the string contains "$type"
        doAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            if (arg instanceof String && ((String) arg).contains("$type")) {
                throw new IOException("type boom");
            }
            return null;
        }).when(mockOut).write(anyString());
        SimplePojo pojo = new SimplePojo("z");
        assertThrows(IOException.class, () -> writer.writeObject(pojo, true, false));
    }

    /* --------------------------------------------------------------------- *
     * 20. NullPointerException due to null accessor collection
     * --------------------------------------------------------------------- */
    @Test
    void nullPointerException_whenAccessorsAreNull() {
        WriteOptions opts = mockWriteOptions();
        when(opts.isNeverShowingType()).thenReturn(false);
        // simulate NPE later
        when(opts.getAccessorsForClass(any())).thenReturn(null);
        SimplePojo pojo = new SimplePojo("nullAccessors");
        assertThrows(NullPointerException.class, () -> writer.writeObject(pojo, false, false));
    }

    /* --------------------------------------------------------------------- *
     * 21. NullPointerException due to null accessor element
     * --------------------------------------------------------------------- */
    @Test
    void nullPointerException_whenAccessorElementIsNull() {
        WriteOptions opts = mockWriteOptions();
        when(opts.isNeverShowingType()).thenReturn(false);
        // collection with a single null element
        when(opts.getAccessorsForClass(any())).thenReturn(Collections.singletonList(null));
        SimplePojo pojo = new SimplePojo("nullElement");
        assertThrows(NullPointerException.class, () -> writer.writeObject(pojo, false, false));
    }

    /* --------------------------------------------------------------------- *
     * 22. NullPointerException due to accessor returning null field name
     * --------------------------------------------------------------------- */
    @Test
    void nullPointerException_whenAccessorReturnsNullFieldName() {
        WriteOptions opts = mockWriteOptions();
        when(opts.isNeverShowingType()).thenReturn(false);
        Accessor accessor = mock(Accessor.class);
        when(accessor.getUniqueFieldName()).thenReturn(null);
        when(opts.getAccessorsForClass(any())).thenReturn(Collections.singletonList(accessor));
        SimplePojo pojo = new SimplePojo("nullFieldName");
        assertThrows(NullPointerException.class, () -> writer.writeObject(pojo, false, false));
    }
}
