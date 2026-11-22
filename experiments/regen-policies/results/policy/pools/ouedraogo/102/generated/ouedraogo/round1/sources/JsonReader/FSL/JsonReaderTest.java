package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.JsonReader.JsonClassReader;
import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

public class JsonReaderTest {

    /**
     * Helper to invoke private methods via reflection.
     */
    private static Object invokePrivate(JsonReader reader, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = JsonReader.class.getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(reader, args);
    }

    /**
     * Creates a JsonReader that reads from the supplied JSON string.
     * Uses the library's default {@link ReadOptions} (by passing {@code null}).
     */
    private JsonReader newReader(String json) {
        return new JsonReader(new ByteArrayInputStream(json.getBytes()), null);
    }

    @Test
    public void testIsRootArray_withJavaArray() throws Exception {
        JsonReader reader = newReader("[]"); // empty JSON array
        // Create a real Java array instance
        String[] array = new String[]{"a", "b"};
        boolean result = (boolean) invokePrivate(reader, "isRootArray",
                new Class[]{Object.class}, array);
        assertTrue("Java array should be recognised as root array", result);
    }

    @Test
    public void testIsRootArray_withJsonObjectArrayFlag() throws Exception {
        JsonReader reader = newReader("[]");
        JsonObject jsonArray = new JsonObject();
        jsonArray.setItems(new Object[]{"x", "y"});
        // Mark the JsonObject as an array (the flag is internal – we simulate by setting items)
        boolean result = (boolean) invokePrivate(reader, "isRootArray",
                new Class[]{Object.class}, jsonArray);
        assertTrue("JsonObject with items should be recognised as root array", result);
    }

    @Test
    public void testGetSubstituteCollection() throws Exception {
        JsonReader reader = newReader("{}");
        // SortedSet should map to Set.class
        Class<?> resultSet = (Class<?>) invokePrivate(reader, "getSubstituteCollection",
                new Class[]{Class.class}, TreeSet.class);
        assertEquals(Set.class, resultSet);

        // SortedMap should map to Map.class
        Class<?> resultMap = (Class<?>) invokePrivate(reader, "getSubstituteCollection",
                new Class[]{Class.class}, TreeMap.class);
        assertEquals(Map.class, resultMap);

        // Unsorted collection should return null
        Class<?> resultNone = (Class<?>) invokePrivate(reader, "getSubstituteCollection",
                new Class[]{Class.class}, HashSet.class);
        assertNull(resultNone);
    }

    @Test
    public void testIsSubstituteSortedCollectionNeeded() throws Exception {
        JsonReader reader = newReader("{}");
        // Scenario where substitution is required
        boolean needed = (boolean) invokePrivate(reader, "isSubstituteSortedCollectionNeeded",
                new Class[]{boolean.class, Class.class, Class.class},
                true, null, TreeSet.class);
        assertTrue(needed);

        // No substitution when not in JSON mode
        boolean notNeeded1 = (boolean) invokePrivate(reader, "isSubstituteSortedCollectionNeeded",
                new Class[]{boolean.class, Class.class, Class.class},
                false, null, TreeSet.class);
        assertFalse(notNeeded1);

        // No substitution when root type is supplied
        boolean notNeeded2 = (boolean) invokePrivate(reader, "isSubstituteSortedCollectionNeeded",
                new Class[]{boolean.class, Class.class, Class.class},
                true, String.class, TreeSet.class);
        assertFalse(notNeeded2);
    }

    @Test
    public void testGetJsonSynonymType() throws Exception {
        JsonReader reader = newReader("{}");
        // StringBuilder -> String
        Class<?> synonym1 = (Class<?>) invokePrivate(reader, "getJsonSynonymType",
                new Class[]{Class.class}, StringBuilder.class);
        assertEquals(String.class, synonym1);

        // AtomicInteger -> Integer
        Class<?> synonym2 = (Class<?>) invokePrivate(reader, "getJsonSynonymType",
                new Class[]{Class.class}, AtomicInteger.class);
        assertEquals(Integer.class, synonym2);

        // A type with no mapping stays unchanged
        Class<?> synonym3 = (Class<?>) invokePrivate(reader, "getJsonSynonymType",
                new Class[]{Class.class}, UUID.class);
        assertEquals(UUID.class, synonym3);
    }

    @Test
    public void testIsBuiltInPrimitive() throws Exception {
        JsonReader reader = newReader("{}");
        // Wrapper type should be recognised as built‑in primitive
        boolean primitive = (boolean) invokePrivate(reader, "isBuiltInPrimitive",
                new Class[]{Object.class}, Integer.valueOf(5));
        assertTrue(primitive);

        // Non‑primitive should return false
        boolean notPrimitive = (boolean) invokePrivate(reader, "isBuiltInPrimitive",
                new Class[]{Object.class}, new Object());
        assertFalse(notPrimitive);
    }

    @Test
    public void testConvertIfNeeded_noConversionNeeded() throws Exception {
        JsonReader reader = newReader("{}");
        // When rootType is null the value is returned unchanged
        Object result = invokePrivate(reader, "convertIfNeeded",
                new Class[]{Type.class, Object.class}, null, "hello");
        assertEquals("hello", result);
    }

    @Test
    public void testConvertIfNeeded_withConversion() throws Exception {
        JsonReader reader = newReader("{}");
        // Convert a Number to Integer using the internal Converter
        Object result = invokePrivate(reader, "convertIfNeeded",
                new Class[]{Type.class, Object.class}, Integer.class, Long.valueOf(42L));
        assertTrue(result instanceof Integer);
        assertEquals(42, ((Integer) result).intValue());
    }

    @Test
    public void testHandleArrayRoot_withJavaArray() throws Exception {
        JsonReader reader = newReader("{}");
        String[] src = new String[]{"one", "two"};
        // Simulate handling a Java array as root
        Object result = invokePrivate(reader, "handleArrayRoot",
                new Class[]{Type.class, Object.class}, String[].class, src);
        // The result should be a String[] (converted back to same type)
        assertTrue(result.getClass().isArray());
        assertArrayEquals(src, (Object[]) result);
    }

    @Test
    public void testGetResolver_returnsSameInstance() throws Exception {
        JsonReader reader = newReader("{}");
        Resolver resolver = reader.getResolver();
        assertNotNull(resolver);
        assertSame(resolver, reader.getResolver());
    }

    @Test
    public void testCloseClosesInputWithoutException() {
        JsonReader reader = newReader("{\"a\":1}");
        // The close method should not throw
        reader.close();
        // No further assertions – if an exception is thrown the test will fail
    }

    @Test
    public void testGetErrorMessageIncludesSnippet() throws Exception {
        // Use a malformed JSON to force an error message later
        JsonReader reader = newReader("{\"unclosed\": [1,2,3");
        // Force an internal error by calling a private method that uses input.getLastSnippet()
        // We'll invoke getErrorMessage directly
        String msg = (String) invokePrivate(reader, "getErrorMessage",
                new Class[]{String.class}, "Test error");
        assertTrue(msg.contains("Test error"));
        // The message should contain line/col info from the FastReader
        assertTrue(msg.matches("(?s).*line: \\d+, col: \\d+.*"));
    }

    /**
     * Verify that {@code readObject} correctly parses a simple JSON primitive and returns the expected Java type.
     */
    @Test
    public void testReadObjectSimplePrimitive() {
        // JSON representing an integer
        JsonReader reader = new JsonReader(new ByteArrayInputStream("123".getBytes()), null);
        Integer value = reader.readObject(Integer.class);
        assertEquals(Integer.valueOf(123), value);
    }

    /**
     * Verify that {@code readObject} can return a Map when the reader is configured for JSON‑objects mode.
     * This uses the default {@link ReadOptions} which returns {@code false} for {@code isReturningJavaObjects()},
     * so the root type must be {@code null} to get a Map result.
     */
    @Test
    public void testReadObjectReturnsMapWhenJsonObjectsMode() {
        // Simple JSON object
        JsonReader reader = new JsonReader(new ByteArrayInputStream("{\"x\":10,\"y\":20}".getBytes()), null);
        // Ask for a raw Map (no root type)
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) reader.readObject(null);
        assertNotNull(map);
        assertEquals(2, map.size());
        assertEquals(10L, map.get("x")); // numbers are parsed as Long by default
        assertEquals(20L, map.get("y"));
    }

    /**
     * Verify that {@code toJava} correctly hands off array handling.
     */
    @Test
    public void testToJavaHandlesArrayRoot() throws Exception {
        JsonReader reader = newReader("{}");
        // Build a JsonObject that represents an array
        JsonObject jsonArray = new JsonObject();
        jsonArray.setItems(new Object[]{"a", "b"});
        // Mark it as an array (the isArray flag is derived from items)
        // Directly call toJava with a root type of Object[].class
        Object result = invokePrivate(reader, "toJava",
                new Class[]{Type.class, Object.class}, Object[].class, jsonArray);
        assertTrue(result instanceof Object[]);
        assertArrayEquals(new Object[]{"a", "b"}, (Object[]) result);
    }

    /**
     * Verify that {@code handleObjectRoot} returns the original JsonObject when resolution yields {@code null}.
     */
    @Test
    public void testHandleObjectRootReturnsJsonObjectOnNullGraph() throws Exception {
        // Create a JsonReader with a custom Resolver that returns null from toJavaObjects
        Resolver nullResolver = new Resolver(null, new JsonReader.DefaultReferenceTracker(), new Converter(null)) {
            @Override
            public ReadOptions getReadOptions() { return null; }
            @Override
            public Converter getConverter() { return null; }
            @Override
            public <T> T toJavaObjects(JsonObject rootObj, Type rootType) { return null; }
            @Override
            public void traverseFields(JsonObject jsonObj) {}
            @Override
            protected Object readWithFactoryIfExists(Object o, Type compType) { return null; }
            @Override
            protected void traverseCollection(JsonObject jsonObj) {}
            @Override
            protected void traverseArray(JsonObject jsonObj) {}
            @Override
            protected Object resolveArray(Type suggestedType, List<Object> list) { return null; }
        };
        JsonReader reader = new JsonReader(nullResolver);
        JsonObject jsonObj = new JsonObject();
        jsonObj.setType(String.class);
        Object result = invokePrivate(reader, "handleObjectRoot",
                new Class[]{Type.class, JsonObject.class}, null, jsonObj);
        assertSame(jsonObj, result);
    }
}
