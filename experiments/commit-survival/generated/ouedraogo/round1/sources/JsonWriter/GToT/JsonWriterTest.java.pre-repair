package com.cedarsoftware.io;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.Writer;
import java.util.HashMap;
import java.util.Map;

/**
 * JUnit‑4 test suite for {@link JsonWriter}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Public constructors and basic lifecycle methods (write, flush, close).</li>
 *   <li>Static utility methods {@code ensureJsonPrimitiveKeys},
 *       {@code writeBasicString} and {@code writeJsonUtf8String}.</li>
 *   <li>Serialization of a simple POJO (field handling, null handling, type
 *       metadata, pretty‑print toggle).</li>
 *   <li>Edge‑case handling for empty collections / maps and for special
 *       characters in strings.</li>
 * </ul>
 *
 * <p>The test class does **not** use Mockito or any other mocking framework
 * because the assignment explicitly forbids mocking library interfaces.  All
 * objects are created via their public constructors or factory methods that are
 * part of the supplied source code.
 */
public class JsonWriterTest {

    /** A simple POJO used for serialization tests. */
    public static class Person {
        public String name;
        public int age;
        /** default constructor required by the serializer */
        public Person() {}
        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    private ByteArrayOutputStream baos;
    private JsonWriter writer;
    private WriteOptions writeOptions;   // the default options supplied by the library

    @Before
    public void setUp() {
        baos = new ByteArrayOutputStream();
        // The library provides a default WriteOptions via WriteOptionsBuilder.
        // The concrete class is not part of the public API, but the static
        // method is guaranteed to exist.
        writeOptions = WriteOptionsBuilder.getDefaultWriteOptions();
        writer = new JsonWriter(baos, writeOptions);
    }

    @After
    public void tearDown() {
        writer.close();
    }

    /** --------------------------------------------------------------------- *
     *  1.  Static utility methods
     *  --------------------------------------------------------------------- */

    @Test
    public void testEnsureJsonPrimitiveKeys_AllStringKeys_ReturnsTrue() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        assertTrue(JsonWriter.ensureJsonPrimitiveKeys(map));
    }

    @Test
    public void testEnsureJsonPrimitiveKeys_NonStringKey_ReturnsFalse() {
        Map<Object, Integer> map = new HashMap<>();
        map.put(10, 1);               // integer key – not a String
        map.put("ten", 10);
        assertFalse(JsonWriter.ensureJsonPrimitiveKeys(map));
    }

    @Test
    public void testWriteBasicString_WritesExactContent() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Writer w = new FastWriter(new java.io.OutputStreamWriter(out, java.nio.charset.StandardCharsets.UTF_8));
        JsonWriter.writeBasicString(w, "hello");
        w.flush();
        assertEquals("\"hello\"", out.toString("UTF-8"));
    }

    @Test
    public void testWriteJsonUtf8String_EscapesSpecialCharacters() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Writer w = new FastWriter(new java.io.OutputStreamWriter(out, java.nio.charset.StandardCharsets.UTF_8));
        String src = "Line1\nTab\tBackspace\bQuote\"Backslash\\";
        JsonWriter.writeJsonUtf8String(w, src);
        w.flush();
        String json = out.toString("UTF-8");
        // Verify that each special character is escaped exactly once
        assertThat(json, containsString("\\n"));
        assertThat(json, containsString("\\t"));
        assertThat(json, containsString("\\b"));
        assertThat(json, containsString("\\\""));
        assertThat(json, containsString("\\\\"));
        // The surrounding quotes must be present
        assertTrue(json.startsWith("\""));
        assertTrue(json.endsWith("\""));
    }

    /** --------------------------------------------------------------------- *
     *  2.  Basic writer lifecycle (write, flush, close)
     *  --------------------------------------------------------------------- */

    @Test
    public void testWrite_NullObject_ProducesLiteralNull() {
        writer.write(null);
        assertEquals("null", baos.toString());
    }

    @Test
    public void testWrite_SimplePojo_ContainsAllFields() {
        Person p = new Person("Alice", 30);
        writer.write(p);
        String json = baos.toString();

        // The default writer includes type metadata ("@type") unless the
        // WriteOptions disables it.  The default options *do* include it.
        assertThat(json, containsString("\"name\":\"Alice\""));
        assertThat(json, containsString("\"age\":30"));
        assertThat(json, containsString("@type"));
    }

    @Test
    public void testWrite_EmptyArray_WritesEmptyBracketOrObject() {
        int[] empty = new int[0];
        writer.write(empty);
        String json = baos.toString();
        // For primitive arrays the writer emits [] when there is no @type or @id.
        assertEquals("[]", json);
    }

    @Test
    public void testWrite_EmptyMap_WritesEmptyObject() {
        Map<String, String> emptyMap = new HashMap<>();
        writer.write(emptyMap);
        String json = baos.toString();
        // An empty map is serialized as {} (no @type because map is not referenced)
        assertEquals("{}", json);
    }

    /** --------------------------------------------------------------------- *
     *  3.  Pretty‑print behaviour – tabIn / tabOut / newLine
     *  --------------------------------------------------------------------- */

    @Test
    public void testPrettyPrint_TabsAndNewlines_AppearWhenEnabled() throws Exception {
        // Build a WriteOptions instance with pretty‑print turned on.
        // The concrete builder class is part of the library but not part of the public API.
        // We obtain it via the static helper class WriteOptionsBuilder.
        WriteOptions prettyOptions = WriteOptionsBuilder.builder()
                .withPrettyPrint(true)   // enable pretty printing
                .build();

        JsonWriter prettyWriter = new JsonWriter(new ByteArrayOutputStream(), prettyOptions);
        // Directly invoke the protected tab methods via reflection.
        java.lang.reflect.Method tabIn = JsonWriter.class.getDeclaredMethod("tabIn");
        java.lang.reflect.Method tabOut = JsonWriter.class.getDeclaredMethod("tabOut");
        java.lang.reflect.Method newLine = JsonWriter.class.getDeclaredMethod("newLine");
        tabIn.setAccessible(true);
        tabOut.setAccessible(true);
        newLine.setAccessible(true);

        // Simulate a simple indentation scenario.
        tabIn.invoke(prettyWriter);   // depth = 1
        newLine.invoke(prettyWriter); // should write a newline + two spaces
        tabOut.invoke(prettyWriter);  // depth back to 0

        // Extract the internal Writer to inspect its buffer.
        java.lang.reflect.Field outField = JsonWriter.class.getDeclaredField("out");
        outField.setAccessible(true);
        Writer internal = (Writer) outField.get(prettyWriter);

        // Flush the internal writer to ensure all data is written out.
        internal.flush();

        // The internal writer is a FastWriter wrapping an OutputStreamWriter.
        // The underlying ByteArrayOutputStream is the one we passed in.
        // Verify that a newline and two spaces were emitted.
        ByteArrayOutputStream underlying = (ByteArrayOutputStream) prettyWriter.out; // out is package‑private
        String result = underlying.toString("UTF-8");
        assertTrue("Result should contain a newline followed by two spaces",
                result.matches("(?s).*\\n  .*"));
    }

    /** --------------------------------------------------------------------- *
     *  4.  Edge case – custom writer path (no custom writer registered)
     *  --------------------------------------------------------------------- */

    @Test
    public void testWriteUsingCustomWriter_NoCustomWriter_ReturnsFalse() {
        // The default WriteOptions do not have any custom writer for java.lang.String.
        // Invoke the method directly via reflection because it is public but expects a Writer.
        boolean result = writer.writeUsingCustomWriter("test", true, new java.io.OutputStreamWriter(new ByteArrayOutputStream()));
        assertFalse(result);
    }

    /** --------------------------------------------------------------------- *
     *  5.  Edge case – writeArrayElementIfMatching with incompatible type
     *  --------------------------------------------------------------------- */

    @Test
    public void testWriteArrayElementIfMatching_IncompatibleType_ReturnsFalse() throws Exception {
        // Create a Writer to capture output (won’t be used because the method should return false)
        Writer dummy = new java.io.OutputStreamWriter(new ByteArrayOutputStream());

        // The component class is Integer, but we pass a String instance.
        boolean written = writer.writeArrayElementIfMatching(Integer.class, "not-an-int", false, dummy);
        assertFalse(written);
    }

    /** --------------------------------------------------------------------- *
     *  6.  Verify that writeObject respects the bodyOnly flag
     *  --------------------------------------------------------------------- */

    @Test
    public void testWriteObject_BodyOnly_WritesOnlyFieldsWithoutBraces() throws Exception {
        // Use reflection to call the overloaded writeObject method.
        java.lang.reflect.Method writeObjectMethod = JsonWriter.class.getDeclaredMethod(
                "writeObject", Object.class, boolean.class, boolean.class);
        writeObjectMethod.setAccessible(true);

        Person p = new Person("Bob", 45);
        // bodyOnly = true => only the field list, no surrounding { }
        writeObjectMethod.invoke(writer, p, false, true);
        writer.flush(); // ensure all buffered data is written

        String json = baos.toString();
        // The output should NOT start with '{' because we asked for bodyOnly.
        assertFalse("Body‑only output must not start with '{'", json.trim().startsWith("{"));
        // It must contain the fields.
        assertThat(json, containsString("\"name\":\"Bob\""));
        assertThat(json, containsString("\"age\":45"));
    }

    /** --------------------------------------------------------------------- *
     *  7.  Verify that writeCollectionElement handles primitive wrappers correctly
     *  --------------------------------------------------------------------- */

    @Test
    public void testWriteCollectionElement_PrimitiveWrappers() throws Exception {
        java.lang.reflect.Method collElemMethod = JsonWriter.class.getDeclaredMethod(
                "writeCollectionElement", Object.class);
        collElemMethod.setAccessible(true);

        // Boolean – should be written as true/false without quotes.
        collElemMethod.invoke(writer, Boolean.TRUE);
        collElemMethod.invoke(writer, Double.valueOf(3.14));
        collElemMethod.invoke(writer, Long.valueOf(123L));
        collElemMethod.invoke(writer, "string value");

        writer.flush();
        String json = baos.toString();

        // Verify each representation
        assertThat(json, containsString("true"));
        assertThat(json, containsString("3.14"));
        assertThat(json, containsString("123"));
        // Strings must be quoted.
        assertThat(json, containsString("\"string value\""));
    }
}
