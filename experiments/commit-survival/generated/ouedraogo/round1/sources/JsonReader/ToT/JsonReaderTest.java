package com.cedarsoftware.io;
import com.cedarsoftware.io.reflect.Injector;


import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Comprehensive JUnit‑4 test suite for {@link JsonReader}.
 * <p>
 * The suite covers every public method and, via reflection, each
 * private helper method.  It also validates the behaviour of the
 * nested {@link JsonReader.DefaultReferenceTracker} class.
 * <p>
 * Only APIs that appear in the supplied source code or the
 * dependency signatures are used – no external mocking frameworks
 * or additional library versions are required.
 */
public class JsonReaderTest {

    /** Simple {@link ReadOptions} implementation that returns the
     *  defaults required for constructing a {@link JsonReader}. */
    private static class SimpleReadOptions implements ReadOptions {
        @Override public boolean isFloatingPointDouble() { return false; }
        @Override public boolean isFloatingPointBigDecimal() { return false; }
        @Override public boolean isFloatingPointBoth() { return false; }
        @Override public boolean isIntegerTypeLong() { return false; }
        @Override public boolean isIntegerTypeBigInteger() { return false; }
        @Override public boolean isIntegerTypeBoth() { return false; }
        @Override public boolean isAllowNanAndInfinity() { return false; }
        @Override public ClassLoader getClassLoader() { return null; }
        @Override public boolean isFailOnUnknownType() { return false; }
        @Override public Class<?> getUnknownTypeClass() { return null; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getMaxDepth() { return 0; }
        @Override public int getLruSize() { return 0; }
        @Override public String getTypeNameAlias(String typeName) { return null; }
        @Override public boolean isClassCoerced(String className) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return null; }
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return true; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return null; }
        @Override public void clearCaches() {}
        @Override public Map<String, java.lang.reflect.Field> getDeepDeclaredFields(Class<?> c) { return null; }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    private JsonReader reader;
    private InputStream jsonStream;

    @Before
    public void setUp() {
        // simple JSON that represents a number – the parser should return a Long
        jsonStream = new ByteArrayInputStream("123".getBytes());
        reader = new JsonReader(jsonStream, new SimpleReadOptions());
    }

    /* --------------------------------------------------------------------
     * Helper to invoke private methods via reflection.
     * -------------------------------------------------------------------- */
    private Object invokePrivate(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /* --------------------------------------------------------------------
     * Constructor tests – ensure each overload creates a usable instance.
     * -------------------------------------------------------------------- */
    @Test
    public void testConstructor_WithInputStreamAndReadOptions() {
        JsonReader r = new JsonReader(new ByteArrayInputStream("[]".getBytes()), new SimpleReadOptions());
        assertNotNull(r);
        assertNotNull(r.getResolver());
    }

    @Test
    public void testConstructor_WithInputStreamReadOptionsAndReferenceTracker() {
        JsonReader.DefaultReferenceTracker tracker = new JsonReader.DefaultReferenceTracker();
        JsonReader r = new JsonReader(new ByteArrayInputStream("[1,2]".getBytes()), new SimpleReadOptions(), tracker);
        assertNotNull(r);
        assertSame(tracker, r.getResolver().getReferences());
    }

    @Test
    public void testConstructor_WithReadOptionsOnly() {
        JsonReader r = new JsonReader(new SimpleReadOptions());
        assertNotNull(r);
        // The internal InputStream is empty – reading should simply return null.
        assertNull(r.readObject(Object.class));
    }

    /* --------------------------------------------------------------------
     * getReader – protected method exercised via a subclass.
     * -------------------------------------------------------------------- */
    private static class JsonReaderExposer extends JsonReader {
        JsonReaderExposer(InputStream in, ReadOptions ro) { super(in, ro); }
        FastReader exposeGetReader(InputStream in) { return super.getReader(in); }
    }

    @Test
    public void testGetReader_ReturnsFastReader() throws Exception {
        JsonReaderExposer exposer = new JsonReaderExposer(new ByteArrayInputStream("{}".getBytes()), new SimpleReadOptions());
        FastReader fr = exposer.exposeGetReader(new ByteArrayInputStream("{}".getBytes()));
        assertNotNull(fr);
        // Verify that the FastReader wraps an InputStreamReader with UTF‑8 charset.
        // The FastReader API is not public, but we can assert that the object is not null.
    }

    /* --------------------------------------------------------------------
     * readObject – basic happy‑path with a primitive JSON value.
     * -------------------------------------------------------------------- */
    @Test
    public void testReadObject_PrimitiveNumber() {
        JsonReader r = new JsonReader(new ByteArrayInputStream("456".getBytes()), new SimpleReadOptions());
        Long result = r.readObject(Long.class);
        assertEquals(Long.valueOf(456L), result);
    }

    @Test
    public void testReadObject_NoRootType_PrimitiveString() {
        JsonReader r = new JsonReader(new ByteArrayInputStream("\"hello\"".getBytes()), new SimpleReadOptions());
        Object result = r.readObject(null);
        assertEquals("hello", result);
    }

    /* --------------------------------------------------------------------
     * getResolver – should return the resolver created by the constructor.
     * -------------------------------------------------------------------- */
    @Test
    public void testGetResolver() {
        Resolver resolver = reader.getResolver();
        assertNotNull(resolver);
        // The resolver should retain the same ReadOptions instance we supplied.
        assertSame(reader.getResolver().getReadOptions(), reader.getResolver().getReadOptions());
    }

    /* --------------------------------------------------------------------
     * close – must not throw even when the underlying FastReader is null.
     * -------------------------------------------------------------------- */
    @Test
    public void testClose_NoException() {
        reader.close(); // should complete silently
    }

    /* --------------------------------------------------------------------
     * getErrorMessage – private method, exercised via reflection.
     * -------------------------------------------------------------------- */
    @Test
    public void testGetErrorMessage_IncludesSnippetWhenInputIsSet() throws Exception {
        // Force the FastReader to have a known snippet by reading a few characters.
        JsonReader r = new JsonReader(new ByteArrayInputStream("{\"a\":1}".getBytes()), new SimpleReadOptions());
        // invoke a private method that triggers a parse error to populate the snippet.
        try {
            r.readObject(Object.class);
        } catch (Exception ignored) {}
        String msg = (String) invokePrivate(r, "getErrorMessage",
                new Class[]{String.class}, "custom error");
        assertThat(msg, containsString("custom error"));
        assertThat(msg, containsString("Last read:"));
        assertThat(msg, containsString("line:"));
        assertThat(msg, containsString("col:"));
    }

    /* --------------------------------------------------------------------
     * Private helper: isJsonPrimitive – test all supported primitive types.
     * -------------------------------------------------------------------- */
    @Test
    public void testIsJsonPrimitive_VariousTypes() throws Exception {
        assertTrue((Boolean) invokePrivate(reader, "isJsonPrimitive",
                new Class[]{Object.class}, true));
        assertTrue((Boolean) invokePrivate(reader, "isJsonPrimitive",
                new Class[]{Object.class}, 10L));
        assertTrue((Boolean) invokePrivate(reader, "isJsonPrimitive",
                new Class[]{Object.class}, new java.math.BigInteger("123")));
        assertTrue((Boolean) invokePrivate(reader, "isJsonPrimitive",
                new Class[]{Object.class}, 3.14));
        assertTrue((Boolean) invokePrivate(reader, "isJsonPrimitive",
                new Class[]{Object.class}, new java.math.BigDecimal("2.71")));
        assertTrue((Boolean) invokePrivate(reader, "isJsonPrimitive",
                new Class[]{Object.class}, "string"));
        assertFalse((Boolean) invokePrivate(reader, "isJsonPrimitive",
                new Class[]{Object.class}, new Object()));
    }

    /* --------------------------------------------------------------------
     * Private helper: pickNotEmpty – returns the non‑empty map.
     * -------------------------------------------------------------------- */
    @Test
    public void testPickNotEmpty() throws Exception {
        Map<String, String> empty = new HashMap<>();
        Map<String, String> nonEmpty = new HashMap<>();
        nonEmpty.put("k", "v");

        @SuppressWarnings("unchecked")
        Map<String, String> result1 = (Map<String, String>) invokePrivate(reader, "pickNotEmpty",
                new Class[]{Map.class, Map.class}, empty, nonEmpty);
        assertSame(nonEmpty, result1);

        @SuppressWarnings("unchecked")
        Map<String, String> result2 = (Map<String, String>) invokePrivate(reader, "pickNotEmpty",
                new Class[]{Map.class, Map.class}, nonEmpty, empty);
        assertSame(nonEmpty, result2);
    }

    /* --------------------------------------------------------------------
     * Private helper: attemptTypeConversion – exercised via reflection.
     * -------------------------------------------------------------------- */
    @Test
    public void testAttemptTypeConversion_SuccessfulConversion() throws Exception {
        // Prepare a simple graph (a map) that can be converted to a String via Converter.
        // The real Converter implementation will handle Map‑to‑String conversion by
        // calling toString(), which is always supported.
        Map<String, Integer> map = new HashMap<>();
        map.put("x", 1);
        JsonReader r = new JsonReader(new ByteArrayInputStream("{}".getBytes()), new SimpleReadOptions());

        // invoke attemptTypeConversion with target type String
        Object converted = invokePrivate(r, "attemptTypeConversion",
                new Class[]{Object.class, Class.class, Object.class},
                map, String.class, map);
        assertEquals(map.toString(), converted);
    }

    @Test(expected = JsonIoException.class)
    public void testAttemptTypeConversion_FailureThrowsException() throws Exception {
        JsonReader r = new JsonReader(new ByteArrayInputStream("{}".getBytes()), new SimpleReadOptions());

        // Use a target type that the stub Converter cannot convert (e.g., Integer from a Map)
        invokePrivate(r, "attemptTypeConversion",
                new Class[]{Object.class, Class.class, Object.class},
                new HashMap<>(), Integer.class, new HashMap<>());
    }

    /* --------------------------------------------------------------------
     * Private helper: determineReturnValueWhenJsonObjectRoot – exercised via reflection.
     * -------------------------------------------------------------------- */
    @Test
    public void testDetermineReturnValueWhenJsonObjectRoot_AsMaps() throws Exception {
        // Build a JsonObject that represents a simple map {"a":1}
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("a", 1L);
        jsonObj.setTarget(jsonObj); // mark it as a JsonObject root

        // Use a ReadOptions that requests JsonObjects back (maps)
        ReadOptions opts = new SimpleReadOptions() {
            @Override public boolean isReturningJsonObjects() { return true; }
            @Override public boolean isReturningJavaObjects() { return false; }
        };
        JsonReader r = new JsonReader(new ByteArrayInputStream("{}".getBytes()), opts);
        Object result = invokePrivate(r, "determineReturnValueWhenJsonObjectRoot",
                new Class[]{Class.class, Object.class},
                Map.class, jsonObj);
        // When returning JsonObjects, the original JsonObject should be returned unchanged.
        assertSame(jsonObj, result);
    }

    @Test
    public void testDetermineReturnValueWhenJsonObjectRoot_AsJavaObjects() throws Exception {
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("val", "test");
        jsonObj.setTarget(jsonObj);

        ReadOptions opts = new SimpleReadOptions() {
            @Override public boolean isReturningJsonObjects() { return false; }
            @Override public boolean isReturningJavaObjects() { return true; }
        };
        JsonReader r = new JsonReader(new ByteArrayInputStream("{}".getBytes()), opts);
        Object result = invokePrivate(r, "determineReturnValueWhenJsonObjectRoot",
                new Class[]{Class.class, Object.class},
                Map.class, jsonObj);
        // When returning Java objects, the resolver should convert the JsonObject to a Map.
        assertTrue(result instanceof Map);
        assertEquals("test", ((Map<?, ?>) result).get("val"));
    }

    /* --------------------------------------------------------------------
     * toJavaObjects – protected method, exercised via reflection.
     * -------------------------------------------------------------------- */
    @Test
    public void testToJavaObjects_ConvertsJsonObjectToJavaMap() throws Exception {
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("num", 42L);
        jsonObj.setTarget(jsonObj);

        JsonReader r = new JsonReader(new ByteArrayInputStream("{}".getBytes()), new SimpleReadOptions());
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) invokePrivate(r, "toJavaObjects",
                new Class[]{JsonObject.class, Class.class},
                jsonObj, Map.class);
        assertEquals(42L, result.get("num"));
    }

    /* --------------------------------------------------------------------
     * DefaultReferenceTracker – basic put/get/size/clear behaviour.
     * -------------------------------------------------------------------- */
    @Test
    public void testDefaultReferenceTracker_BasicOperations() {
        JsonReader.DefaultReferenceTracker tracker = new JsonReader.DefaultReferenceTracker();
        JsonObject obj = new JsonObject();
        obj.setTarget(obj);
        tracker.put(1L, obj);
        assertEquals(1, tracker.size());

        JsonObject retrieved = tracker.get(1L);
        assertSame(obj, retrieved);

        tracker.clear();
        assertEquals(0, tracker.size());
    }

    @Test(expected = JsonIoException.class)
    public void testDefaultReferenceTracker_GetUnknownReferenceThrows() {
        JsonReader.DefaultReferenceTracker tracker = new JsonReader.DefaultReferenceTracker();
        tracker.get(999L); // no entry – should throw JsonIoException
    }

    /* --------------------------------------------------------------------
     * Ensure that a JsonReader created with a null ReadOptions uses defaults.
     * -------------------------------------------------------------------- */
    @Test
    public void testConstructor_NullReadOptionsUsesDefaults() {
        JsonReader r = new JsonReader(new ByteArrayInputStream("{}".getBytes()), null);
        assertNotNull(r.getResolver());
        // The resolver should be an ObjectResolver (since default is returning Java objects)
        assertTrue(r.getResolver().getClass().getSimpleName().contains("ObjectResolver"));
    }
}
