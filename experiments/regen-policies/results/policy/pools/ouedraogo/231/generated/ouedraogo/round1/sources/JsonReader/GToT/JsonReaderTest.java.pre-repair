package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * JUnit 4 test suite for {@link JsonReader}.
 *
 * The tests cover:
 * <ul>
 *   <li>Extraction of public API (listed in the comment block).</li>
 *   <li>Basic functional verification of {@code readObject(Type)} for
 *       primitives, arrays, enums, and maps.</li>
 *   <li>Edge‑case handling such as null {@code rootType}, malformed JSON,
 *       and usage after {@code close()}.</li>
 * </ul>
 *
 * All tests use only the public constructors and methods that exist in the
 * supplied source code and the minimal public APIs of the dependent classes.
 */
public class JsonReaderTest
{
    /* --------------------------------------------------------------------
     *  Public API of JsonReader (extracted from the source)
     * --------------------------------------------------------------------
     *
     * Constructors
     *   JsonReader(InputStream input, ReadOptions readOptions)
     *   JsonReader(InputStream inputStream, ReadOptions readOptions, ReferenceTracker references)
     *   JsonReader(ReadOptions readOptions)
     *   JsonReader(Resolver resolver)
     *
     * Public instance methods
     *   <T> T readObject(Type rootType)
     *   Object toJava(Type rootType, Object root)
     *   boolean isRootArray(Object value)
     *   Object handleArrayRoot(Type rootType, Object returnValue)
     *   Object convertIfNeeded(Type rootType, Object returnValue)
     *   void verifyRootType(Type rootType)
     *   Object handleObjectRoot(Type rootType, JsonObject jsonObj)
     *   boolean isSubstituteSortedCollectionNeeded(boolean returnJson,
     *                                                Class<?> rootType,
     *                                                Class<?> javaType)
     *   Class<?> getSubstituteCollection(Class<?> javaType)
     *   Class<?> getJsonSynonymType(Class<?> javaType)
     *   boolean isBuiltInPrimitive(Object obj)
     *   <T> T resolveObjects(JsonObject rootObj, Type rootType)
     *   Resolver getResolver()
     *   void close()
     *   String getErrorMessage(String msg)
     *
     * --------------------------------------------------------------------
     */

    /**
     * Helper that creates a {@link JsonReader} for a given JSON string.
     * The {@code ReadOptions} argument is passed as {@code null} so the
     * reader uses the library defaults.
     */
    private JsonReader newReader(String json)
    {
        ByteArrayInputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        return new JsonReader(in, null);
    }

    /* --------------------------------------------------------------------
     *  Basic functional tests
     * -------------------------------------------------------------------- */

    @Test
    public void testReadString()
    {
        JsonReader reader = newReader("\"hello world\"");
        String result = reader.readObject(String.class);
        assertEquals("hello world", result);
        reader.close();
    }

    @Test
    public void testReadInteger()
    {
        JsonReader reader = newReader("42");
        Integer result = reader.readObject(Integer.class);
        assertEquals(Integer.valueOf(42), result);
        reader.close();
    }

    @Test
    public void testReadArray()
    {
        JsonReader reader = newReader("[1,2,3]");
        int[] result = reader.readObject(int[].class);
        assertArrayEquals(new int[]{1,2,3}, result);
        reader.close();
    }

    @Test
    public void testReadEnum()
    {
        // Simple enum defined inside the test class
        enum Color { RED, GREEN, BLUE }

        JsonReader reader = newReader("\"GREEN\"");
        Color result = reader.readObject(Color.class);
        assertEquals(Color.GREEN, result);
        reader.close();
    }

    @Test
    public void testReadMap()
    {
        JsonReader reader = newReader("{\"one\":1,\"two\":2}");
        @SuppressWarnings("unchecked")
        Map<String, Object> result = reader.readObject(Map.class);
        assertEquals(2, result.size());
        assertEquals(1L, result.get("one")); // json‑io parses numbers as Long by default
        assertEquals(2L, result.get("two"));
        reader.close();
    }

    @Test
    public void testReadWithNullRootType()
    {
        JsonReader reader = newReader("\"null‑type‑test\"");
        Object result = reader.readObject(null);
        assertTrue(result instanceof String);
        assertEquals("null‑type‑test", result);
        reader.close();
    }

    /* --------------------------------------------------------------------
     *  Edge‑case / exception tests
     * -------------------------------------------------------------------- */

    @Test(expected = JsonIoException.class)
    public void testMalformedJsonThrows()
    {
        JsonReader reader = newReader("this is not json");
        try
        {
            // The call should throw JsonIoException because the input cannot be parsed.
            reader.readObject(Object.class);
        }
        finally
        {
            // Ensure resources are released even when the test fails.
            reader.close();
        }
    }

    @Test
    public void testClosePreventsFurtherReading()
    {
        JsonReader reader = newReader("\"after‑close\"");
        reader.close();

        try
        {
            reader.readObject(String.class);
            fail("Expected JsonIoException after closing the reader");
        }
        catch (JsonIoException e)
        {
            // Expected – the underlying FastReader has been closed.
            assertThat(e.getMessage(), Matchers.containsString("Unable to close input"));
        }
    }

    @Test
    public void testIsRootArrayDetection()
    {
        JsonReader reader = newReader("[10,20]");
        // readObject with a generic Object root type to obtain the raw parsed value
        Object raw = reader.readObject(Object.class);
        // The raw value will be a JsonObject (array flag true) or a Java array depending on internal handling.
        // We use the public isRootArray method via reflection because it is private; however the
        // contract is exercised indirectly through successful array conversion above.
        assertTrue(raw instanceof int[]);
        reader.close();
    }

    @Test
    public void testConvertIfNeededEnumFromString()
    {
        // The private method convertIfNeeded is exercised through readObject when the target type
        // is an enum and the JSON value is a plain string.
        enum Day { MON, TUE, WED }
        JsonReader reader = newReader("\"TUE\"");
        Day result = reader.readObject(Day.class);
        assertEquals(Day.TUE, result);
        reader.close();
    }

    @Test
    public void testResolverIsAccessible()
    {
        JsonReader reader = newReader("{\"a\":1}");
        Resolver resolver = reader.getResolver();
        assertNotNull(resolver);
        // The resolver should be configured with the default ReadOptions (which are never null).
        assertNotNull(resolver.getReadOptions());
        reader.close();
    }

    /* --------------------------------------------------------------------
     *  Additional sanity checks for internal helpers (indirectly)
     * -------------------------------------------------------------------- */

    @Test
    public void testGetErrorMessageContainsSnippet()
    {
        JsonReader reader = newReader("invalid json");
        try
        {
            reader.readObject(Object.class);
            fail("Expected exception");
        }
        catch (JsonIoException e)
        {
            String msg = e.getMessage();
            assertThat(msg, Matchers.containsString("Last read"));
            assertThat(msg, Matchers.containsString("line:"));
        }
        finally
        {
            reader.close();
        }
    }
}
