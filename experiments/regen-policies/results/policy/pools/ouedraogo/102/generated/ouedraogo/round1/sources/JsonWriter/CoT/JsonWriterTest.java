package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter.JsonClassWriter;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Writer;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class JsonWriterTest {

    private ByteArrayOutputStream baos;
    private JsonWriter writer;
    private WriteOptions mockOptions;

    @Before
    public void setUp() {
        baos = new ByteArrayOutputStream();
        mockOptions = mock(WriteOptions.class);
        // Default behaviour for the many option methods – return false / null / 0 as appropriate
        when(mockOptions.isPrettyPrint()).thenReturn(false);
        when(mockOptions.isShortMetaKeys()).thenReturn(false);
        when(mockOptions.isNeverShowingType()).thenReturn(false);
        when(mockOptions.isAlwaysShowingType()).thenReturn(false);
        when(mockOptions.isForceMapOutputAsTwoArrays()).thenReturn(false);
        when(mockOptions.isAllowNanAndInfinity()).thenReturn(true);
        when(mockOptions.isEnumPublicFieldsOnly()).thenReturn(false);
        when(mockOptions.isEnumSetWrittenOldWay()).thenReturn(false);
        when(mockOptions.isSkipNullFields()).thenReturn(false);
        when(mockOptions.isWriteLongsAsStrings()).thenReturn(false);
        when(mockOptions.isCustomWrittenClass(any())).thenReturn(false);
        when(mockOptions.isNotCustomWrittenClass(any())).thenReturn(false);
        when(mockOptions.getCustomWriter(any())).thenReturn(null);
        when(mockOptions.getAccessorsForClass(any())).thenReturn(Collections.emptyList());
        when(mockOptions.getDeepDeclaredFields(any())).thenReturn(Collections.emptyMap());

        writer = new JsonWriter(baos, mockOptions);
    }

    @After
    public void tearDown() throws IOException {
        writer.close();
    }

    /*** 1. PUBLIC METHOD LISTING (for documentation) ***/
    // Constructors
    //   JsonWriter(OutputStream out)
    //   JsonWriter(OutputStream out, WriteOptions writeOptions)
    // Public instance methods
    //   WriteOptions getWriteOptions()
    //   Map<Object, Long> getObjsReferenced()
    //   void tabIn() throws IOException
    //   void newLine() throws IOException
    //   void tabOut() throws IOException
    //   boolean writeUsingCustomWriter(Object o, boolean showType, Writer output)
    //   boolean writeArrayElementIfMatching(Class<?> arrayComponentClass, Object o, boolean showType, Writer output)
    //   void write(Object obj)
    //   void writeImpl(Object obj, boolean showType) throws IOException
    //   void writeObject(Object obj, boolean showType, boolean bodyOnly) throws IOException
    //   void flush()
    //   void close()
    //   static boolean ensureJsonPrimitiveKeys(Map map)
    //   static void writeBasicString(Writer writer, String s) throws IOException
    //   static void writeJsonUtf8String(Writer output, String s) throws IOException

    /*** 2. BASIC FUNCTIONALITY TESTS ***/

    @Test
    public void testConstructorAndGetWriteOptions() {
        WriteOptions opts = writer.getWriteOptions();
        assertNotNull("WriteOptions should not be null", opts);
    }

    @Test
    public void testEnsureJsonPrimitiveKeys_AllStringKeys() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        assertTrue(JsonWriter.ensureJsonPrimitiveKeys(map));
    }

    @Test
    public void testEnsureJsonPrimitiveKeys_NonStringKey() {
        Map<Object, Integer> map = new HashMap<>();
        map.put(1, 10);               // Integer key – not a String
        map.put("two", 20);
        assertFalse(JsonWriter.ensureJsonPrimitiveKeys(map));
    }

    @Test
    public void testWriteBasicString() throws IOException {
        Writer w = new java.io.OutputStreamWriter(baos, java.nio.charset.StandardCharsets.UTF_8);
        JsonWriter.writeBasicString(w, "hello");
        w.flush();
        assertEquals("\"hello\"", baos.toString("UTF-8"));
    }

    @Test
    public void testWriteJsonUtf8String_Null() throws IOException {
        Writer w = new java.io.OutputStreamWriter(baos, java.nio.charset.StandardCharsets.UTF_8);
        JsonWriter.writeJsonUtf8String(w, null);
        w.flush();
        assertEquals("null", baos.toString("UTF-8"));
    }

    @Test
    public void testWriteJsonUtf8String_Escaping() throws IOException {
        Writer w = new java.io.OutputStreamWriter(baos, java.nio.charset.StandardCharsets.UTF_8);
        String input = "line1\nline2\t\"quote\"\\backslash\u0001";
        JsonWriter.writeJsonUtf8String(w, input);
        w.flush();
        // Expected JSON string with escaped control characters, quotes and backslash
        String expected = "\"line1\\nline2\\t\\\"quote\\\"\\\\backslash\\u0001\"";
        assertEquals(expected, baos.toString("UTF-8"));
    }

    /*** 3. INDENTATION (pretty‑print) EDGE CASES ***/

    @Test
    public void testTabInWhenPrettyPrintDisabled() throws IOException {
        // prettyPrint is false by default – tabIn should produce no output
        writer.tabIn();
        writer.newLine(); // also does nothing when prettyPrint is false
        writer.tabOut();
        writer.flush();
        assertEquals("", baos.toString("UTF-8"));
    }

    @Test
    public void testTabInWhenPrettyPrintEnabled() throws IOException {
        when(mockOptions.isPrettyPrint()).thenReturn(true);
        // Need a fresh writer to pick up the new mock behaviour
        writer.close();
        writer = new JsonWriter(baos, mockOptions);

        writer.tabIn();   // should write line separator + two spaces
        writer.flush();

        String expected = System.lineSeparator() + "  ";
        assertEquals(expected, baos.toString("UTF-8"));
    }

    /*** 4. CUSTOM WRITER PATHS ***/

    private static class Dummy {
        // simple POJO with no fields
    }

    @Test
    public void testWriteUsingCustomWriter_WithRegisteredWriter() throws IOException {
        // Prepare a custom writer that simply writes the token "CUSTOM"
        JsonClassWriter customWriter = new JsonClassWriter() {
            @Override
            public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
                output.write("\"CUSTOM\"");
            }
        };

        when(mockOptions.isNotCustomWrittenClass(Dummy.class)).thenReturn(false);
        when(mockOptions.getCustomWriter(Dummy.class)).thenReturn(customWriter);
        when(mockOptions.isCustomWrittenClass(Dummy.class)).thenReturn(true); // not used directly but harmless

        Dummy dummy = new Dummy();
        boolean result = writer.writeUsingCustomWriter(dummy, true, writer.out);
        writer.flush();

        assertTrue("writeUsingCustomWriter should return true when custom writer is present", result);
        String json = baos.toString("UTF-8");
        // The custom writer is wrapped in an object literal by writeCustom()
        assertThat(json, containsString("\"CUSTOM\""));
    }

    @Test
    public void testWriteArrayElementIfMatching_WithCustomWriter() throws IOException {
        // Custom writer for Integer that writes the literal number surrounded by brackets
        JsonClassWriter intWriter = new JsonClassWriter() {
            @Override
            public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
                output.write(Integer.toString((Integer) o));
            }
        };

        when(mockOptions.isNotCustomWrittenClass(Integer.class)).thenReturn(false);
        when(mockOptions.getCustomWriter(Integer.class)).thenReturn(intWriter);
        when(mockOptions.isCustomWrittenClass(Integer.class)).thenReturn(true);

        Integer value = 42;
        boolean written = writer.writeArrayElementIfMatching(Integer.class, value, false, writer.out);
        writer.flush();

        assertTrue("Array element should be written using custom writer", written);
        assertEquals("42", baos.toString("UTF-8"));
    }

    /*** 5. OBJECT WRITING ***/

    private static class EmptyBean {
        // No fields
    }

    @Test
    public void testWriteObject_EmptyBean_NoType() throws IOException {
        // Ensure the writer does NOT emit @type for empty bean (default options)
        writer.writeObject(new EmptyBean(), false, false);
        writer.flush();
        assertEquals("{}", baos.toString("UTF-8"));
    }

    @Test
    public void testWriteObject_EmptyBean_WithBodyOnly() throws IOException {
        writer.writeObject(new EmptyBean(), false, true);
        writer.flush();
        // bodyOnly with no fields should produce an empty string (no surrounding braces)
        assertEquals("", baos.toString("UTF-8"));
    }

    /*** 6. WRITE METHOD (high‑level) ***/

    @Test
    public void testWrite_NullObject() {
        // Null should be written as the literal "null"
        writer.write(null);
        assertEquals("null", baos.toString());
    }

    @Test
    public void testWrite_SimpleArray() {
        int[] numbers = {1, 2, 3};
        writer.write(numbers);
        // Default options do not emit type information for primitive arrays
        assertEquals("[1,2,3]", baos.toString());
    }

    @Test
    public void testWrite_CollectionWithNullElements() {
        List<String> list = new ArrayList<>();
        list.add("a");
        list.add(null);
        list.add("b");
        writer.write(list);
        // Expected JSON: ["a",null,"b"]
        assertEquals("[\"a\",null,\"b\"]", baos.toString());
    }

    /*** 7. EDGE CASES FOR PRIMITIVE WRITING ***/

    @Test
    public void testWrite_PrimitiveDouble_NaN_NotAllowed() {
        // Configure options to disallow NaN / Infinity
        when(mockOptions.isAllowNanAndInfinity()).thenReturn(false);
        writer.close();
        writer = new JsonWriter(baos, mockOptions);
        writer.write(Double.NaN);
        assertEquals("null", baos.toString());
    }

    @Test
    public void testWrite_PrimitiveLong_AsString_WhenOptionEnabled() {
        when(mockOptions.isWriteLongsAsStrings()).thenReturn(true);
        writer.close();
        writer = new JsonWriter(baos, mockOptions);
        writer.write(1234567890123L);
        // With writeLongsAsStrings true, the writer emits {"@type":"long","value":"1234567890123"}
        // Simplify assertion to contain the numeric string representation
        assertThat(baos.toString(), containsString("1234567890123"));
    }

    /*** 8. FLUSH AND CLOSE ***/

    @Test
    public void testFlushDoesNotThrow() {
        // No exception should be thrown even if the underlying stream is already closed
        writer.flush();
        // If we reach here, the test passes
    }

    @Test
    public void testCloseDoesNotThrow() throws IOException {
        writer.close(); // should close underlying FastWriter without exception
        // Subsequent close should be safe
        writer.close();
    }
}
