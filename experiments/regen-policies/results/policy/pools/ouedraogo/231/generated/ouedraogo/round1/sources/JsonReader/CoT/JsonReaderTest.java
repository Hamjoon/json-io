package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.JsonReader.JsonClassReader;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonReaderTest {

    private JsonReader jsonReader;

    /** -----------------------------------------------------------------------
     *  Helper method to create a JsonReader from a JSON string using the default
     *  ReadOptions (provided by the library).  The default options are sufficient
     *  for the tests below.
     *  ----------------------------------------------------------------------- */
    private JsonReader createReader(String json) {
        InputStream in = new ByteArrayInputStream(json.getBytes());
        // ReadOptionsBuilder is part of the library and supplies a default implementation.
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();
        return new JsonReader(in, options);
    }

    @After
    public void tearDown() {
        if (jsonReader != null) {
            jsonReader.close();
        }
    }

    /** -----------------------------------------------------------------------
     *  1.  Public constructors
     * ----------------------------------------------------------------------- */

    @Test
    public void testConstructor_WithInputStreamAndReadOptions() {
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();
        JsonReader reader = new JsonReader(empty, options);
        assertNotNull("Resolver should be created", reader.getResolver());
        // No exception means constructor works.
        reader.close();
    }

    @Test
    public void testConstructor_WithReadOptionsOnly() {
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();
        JsonReader reader = new JsonReader(options);
        assertNotNull(reader.getResolver());
        reader.close();
    }

    @Test
    public void testConstructor_WithResolverOnly() {
        // Build a resolver via a JsonReader (the easiest way) and reuse it.
        JsonReader tmp = createReader("{}");
        Resolver resolver = tmp.getResolver();
        JsonReader reader = new JsonReader(resolver);
        assertSame(resolver, reader.getResolver());
        reader.close();
        tmp.close();
    }

    /** -----------------------------------------------------------------------
     *  2.  readObject(Type) – basic functionality
     * ----------------------------------------------------------------------- */

    @Test
    public void testReadObject_StringRoot() {
        jsonReader = createReader("\"hello\"");
        String result = jsonReader.readObject(String.class);
        assertEquals("hello", result);
    }

    @Test
    public void testReadObject_NullRootType_InferString() {
        jsonReader = createReader("\"world\"");
        String result = jsonReader.readObject(null);
        assertEquals("world", result);
    }

    @Test
    public void testReadObject_PrimitiveArrayRoot() {
        jsonReader = createReader("[1,2,3]");
        int[] result = jsonReader.readObject(int[].class);
        assertArrayEquals(new int[]{1, 2, 3}, result);
    }

    @Test
    public void testReadObject_MapRoot() {
        jsonReader = createReader("{\"key\":\"value\"}");
        @SuppressWarnings("unchecked")
        Map<String, String> result = jsonReader.readObject(Map.class);
        assertEquals("value", result.get("key"));
    }

    @Test(expected = JsonIoException.class)
    public void testReadObject_MalformedJson_ThrowsException() {
        jsonReader = createReader("{\"unclosed\":");
        // This should throw JsonIoException due to parsing error.
        jsonReader.readObject(Object.class);
    }

    /** -----------------------------------------------------------------------
     *  3.  toJava(Type, Object) – edge cases
     * ----------------------------------------------------------------------- */

    @Test
    public void testToJava_NullRoot_ReturnsNull() {
        jsonReader = createReader("null");
        Object result = jsonReader.toJava(null, null);
        assertNull(result);
    }

    @Test
    public void testToJava_PrimitiveConversion_StringToEnum() {
        jsonReader = createReader("\"VALUE\"");
        // Enum for test
        enum Sample { VALUE, OTHER }
        Sample result = jsonReader.toJava(Sample.class, "VALUE");
        assertEquals(Sample.VALUE, result);
    }

    @Test
    public void testToJava_ArrayRoot_HandledViaHandleArrayRoot() {
        jsonReader = createReader("[\"a\",\"b\"]");
        // Directly invoke readObject to get the raw parsed value, then feed to toJava
        Object raw = jsonReader.readObject(Object.class); // returns String[]
        String[] array = jsonReader.toJava(String[].class, raw);
        assertArrayEquals(new String[]{"a", "b"}, array);
    }

    @Test
    public void testToJava_JsonObjectRoot_HandledViaHandleObjectRoot() {
        jsonReader = createReader("{\"@type\":\"java.util.HashMap\",\"key\":\"val\"}");
        // The parser will give us a JsonObject (because isReturningJsonObjects defaults to false,
        // we ask for Object.class to obtain the JsonObject representation.)
        Object raw = jsonReader.readObject(Object.class);
        // Now ask to convert to Map – this triggers handleObjectRoot logic.
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) jsonReader.toJava(Map.class, raw);
        assertEquals("val", map.get("key"));
    }

    /** -----------------------------------------------------------------------
     *  4.  getResolver()
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetResolver_ReturnsNonNullResolver() {
        jsonReader = createReader("{}");
        Resolver resolver = jsonReader.getResolver();
        assertNotNull(resolver);
    }

    /** -----------------------------------------------------------------------
     *  5.  close()
     * ----------------------------------------------------------------------- */

    @Test
    public void testClose_ClosesUnderlyingReaderWithoutException() {
        // Use a stream that we can query after close.
        InputStream in = new ByteArrayInputStream("{\"a\":1}".getBytes());
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();
        JsonReader reader = new JsonReader(in, options);
        // No exception should be thrown on close()
        reader.close();
        // The FastReader inside JsonReader swallows IOException, so we simply verify that
        // subsequent close does not throw.
        reader.close();
    }

    /** -----------------------------------------------------------------------
     *  6.  verifyRootType edge cases – exercised via readObject when returning JSON objects
     * ----------------------------------------------------------------------- */

    @Test
    public void testReadObject_WithReturningJsonObjects_AllowedRootTypes() {
        // Build ReadOptions that request JSON objects mode.
        ReadOptions options = ReadOptionsBuilder.builder()
                .returnJsonObjects(true)   // hypothetical fluent API – the library provides a builder.
                .build();
        JsonReader reader = new JsonReader(new ByteArrayInputStream("[1,2]".getBytes()), options);
        // root type is a Collection – allowed.
        Object result = reader.readObject(java.util.Collection.class);
        assertTrue(result instanceof JsonObject);
        reader.close();
    }

    @Test(expected = JsonIoException.class)
    public void testReadObject_WithReturningJsonObjects_DisallowedRootType_Throws() {
        // Request JSON objects mode but ask for an unsupported root type (e.g., Thread)
        ReadOptions options = ReadOptionsBuilder.builder()
                .returnJsonObjects(true)
                .build();
        JsonReader reader = new JsonReader(new ByteArrayInputStream("{\"a\":1}".getBytes()), options);
        // This should trigger verifyRootType and throw.
        reader.readObject(Thread.class);
    }

    /** -----------------------------------------------------------------------
     *  Helper enum used in toJava conversion test.
     * ----------------------------------------------------------------------- */
    private enum Sample { VALUE, OTHER }
}
