package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Comprehensive unit tests for {@link JsonReader}.
 * The tests cover the public API and the most important internal
 * decision branches (primitive handling, array handling, object handling,
 * map‑returning mode, type conversion and error handling).
 *
 * NOTE: The library provides a default {@link ReadOptions} implementation
 * via {@code ReadOptionsBuilder.getDefaultReadOptions()}.  The tests use
 * the default options (i.e. {@code null} is passed to the constructor) and
 * therefore exercise the “return Java objects” mode.
 */
public class JsonReaderTest {

    /** Helper to create a JsonReader for a given JSON string using default options. */
    private JsonReader newReader(String json) {
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        return new JsonReader(in, null);
    }

    /** Simple POJO used for object deserialization tests. */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonReader
        public Person() {}
    }

    @Test
    public void testReadSimpleString() throws Exception {
        JsonReader reader = newReader("\"hello world\"");
        String result = reader.readObject(String.class);
        assertEquals("hello world", result);
        assertNotNull(reader.getResolver());
        reader.close();
    }

    @Test
    public void testReadLongPrimitive() throws Exception {
        JsonReader reader = newReader("12345");
        Long result = reader.readObject(Long.class);
        assertEquals(Long.valueOf(12345L), result);
        reader.close();
    }

    @Test
    public void testReadBooleanPrimitive() throws Exception {
        JsonReader reader = newReader("true");
        Boolean result = reader.readObject(Boolean.class);
        assertTrue(result);
        reader.close();
    }

    @Test
    public void testReadArrayOfNumbers() throws Exception {
        JsonReader reader = newReader("[1,2,3]");
        Object[] result = reader.readObject(Object[].class);
        assertNotNull(result);
        assertEquals(3, result.length);
        // JsonReader returns numbers as Long by default
        assertEquals(Long.valueOf(1L), result[0]);
        assertEquals(Long.valueOf(2L), result[1]);
        assertEquals(Long.valueOf(3L), result[2]);
        reader.close();
    }

    @Test
    public void testReadObjectIntoPojo() throws Exception {
        String json = "{\"name\":\"Bob\",\"age\":30}";
        JsonReader reader = newReader(json);
        Person p = reader.readObject(Person.class);
        assertNotNull(p);
        assertEquals("Bob", p.name);
        assertEquals(30, p.age);
        reader.close();
    }

    @Test
    public void testReadEmptyObjectAsMap() throws Exception {
        // When the requested root type is Map, JsonReader should return a Map implementation.
        // For an empty JSON object the implementation returned is the JsonObject itself
        // (which implements Map). This exercises the pickNotEmpty branch.
        JsonReader reader = newReader("{}");
        Map<?,?> map = reader.readObject(Map.class);
        assertNotNull(map);
        // The returned map should be empty
        assertTrue(map.isEmpty());
        // It must be an instance of JsonObject (the library’s map implementation)
        assertTrue(map instanceof JsonObject);
        reader.close();
    }

    @Test
    public void testTypeConversionWhenRootTypeIsString() throws Exception {
        // JSON number 42 read as Long, then converted to String via the internal Converter.
        JsonReader reader = newReader("42");
        String result = reader.readObject(String.class);
        assertEquals("42", result);
        reader.close();
    }

    @Test(expected = JsonIoException.class)
    public void testReturnTypeMismatchThrowsException() throws Exception {
        // JSON string cannot be converted to Integer – this should trigger the
        // “Return type mismatch” exception path inside attemptTypeConversion().
        JsonReader reader = newReader("\"not-a-number\"");
        // Expecting an exception because conversion from String to Integer is not supported.
        reader.readObject(Integer.class);
    }

    @Test
    public void testCloseHandlesUnderlyingFastReader() throws Exception {
        // The close() method should close the underlying FastReader without throwing.
        // We verify that calling close twice does not raise an exception.
        JsonReader reader = newReader("\"test\"");
        // First close – should succeed
        reader.close();
        // Second close – should be a no‑op and also succeed
        reader.close();
    }

    @Test
    public void testGetErrorMessageContainsSnippet() throws Exception {
        // Force a parsing error by providing malformed JSON.
        JsonReader reader = newReader("{\"incomplete\":");
        try {
            reader.readObject(Object.class);
            fail("Expected JsonIoException due to malformed JSON");
        } catch (JsonIoException e) {
            String msg = e.getMessage();
            // The error message should contain the last snippet read and line/col info.
            assertThat(msg, Matchers.containsString("Last read:"));
            assertThat(msg, Matchers.containsString("line:"));
            assertThat(msg, Matchers.containsString("col:"));
        } finally {
            reader.close();
        }
    }
}
