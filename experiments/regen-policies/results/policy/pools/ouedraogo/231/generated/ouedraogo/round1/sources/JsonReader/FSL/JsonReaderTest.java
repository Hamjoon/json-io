package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ConverterOptions;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Type;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 tests for {@link JsonReader}.
 *
 * The tests exercise the public API of {@code JsonReader} as well as
 * selected internal behaviours that are reachable through the public methods.
 *
 * The test suite covers:
 *   • Construction with default and custom {@link ReadOptions}
 *   • {@code readObject(Type)} for primitive values, arrays and collections
 *   • Verification that {@code verifyRootType} throws the expected exception
 *     when an unsupported root type is supplied while “JSON‑Objects” mode is active
 *   • Proper closing of the underlying {@link FastReader}
 *   • The {@code getResolver()} accessor
 */
public class JsonReaderTest {

    /**
     * Minimal {@link ReadOptions} implementation that lets us
     * toggle the “return JSON objects” mode while providing
     * all other methods with harmless defaults.
     */
    private static class SimpleReadOptions implements ReadOptions {
        private final boolean returnJsonObjects;

        SimpleReadOptions(boolean returnJsonObjects) {
            this.returnJsonObjects = returnJsonObjects;
        }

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
        @Override public boolean isClassCoerced(Class<?> clazz) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return null; }
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return returnJsonObjects; }
        @Override public boolean isReturningJavaObjects() { return !returnJsonObjects; }
        @Override public java.util.Map<String, com.cedarsoftware.io.reflect.Injector> getDeepInjectorMap(Class<?> classToTraverse) { return null; }
        @Override public void clearCaches() {}
        @Override public java.util.Map<String, java.lang.reflect.Field> getDeepDeclaredFields(Class<?> c) { return null; }
        @Override public ConverterOptions getConverterOptions() { return new ConverterOptions(); }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** Simple POJO used for the “unsupported root type” test. */
    public static class Dummy { }

    /**
     * Verify that a plain JSON string is deserialized to a Java {@link String}
     * when the reader is operating in the default (Java‑objects) mode.
     */
    @Test
    public void testReadObject_PrimitiveString() throws Exception {
        String json = "\"hello world\"";
        JsonReader reader = new JsonReader(
                new ByteArrayInputStream(json.getBytes("UTF-8")),
                null);                         // null → defaults (Java objects)

        // The generic type parameter is inferred from the Class token we pass.
        String result = reader.readObject(String.class);
        assertEquals("hello world", result);
        assertTrue(reader.getResolver() != null);
        reader.close(); // ensure no exception on close
    }

    /**
     * Verify that an array JSON is correctly turned into a Java array when a
     * matching root type is supplied.
     */
    @Test
    public void testReadObject_ArrayRoot() throws Exception {
        String json = "[1,2,3]";
        JsonReader reader = new JsonReader(
                new ByteArrayInputStream(json.getBytes("UTF-8")),
                null);   // default read options (Java‑objects)

        // Request an int[] as the target type.
        int[] result = reader.readObject(int[].class);
        assertNotNull(result);
        assertArrayEquals(new int[]{1, 2, 3}, result);
        reader.close();
    }

    /**
     * Verify that a collection JSON is deserialized to a {@link List}
     * when no explicit root type is supplied (the library infers a List).
     */
    @Test
    public void testReadObject_CollectionRoot() throws Exception {
        String json = "[\"a\",\"b\",\"c\"]";
        JsonReader reader = new JsonReader(
                new ByteArrayInputStream(json.getBytes("UTF-8")),
                null);   // default – Java objects

        // Passing null as the root type lets the parser infer the most appropriate type.
        @SuppressWarnings("unchecked")
        List<String> result = (List<String>) reader.readObject((Type) null);
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("a", result.get(0));
        assertEquals("b", result.get(1));
        assertEquals("c", result.get(2));
        reader.close();
    }

    /**
     * When the reader is configured to return JSON objects (i.e. “JSON‑mode”),
     * {@code verifyRootType} must reject a root type that is not a supported
     * primitive, collection, map or array.  This test supplies a custom
     * {@link Dummy} class and expects a {@link JsonIoException}.
     */
    @Test(expected = JsonIoException.class)
    public void testVerifyRootType_UnsupportedRootTypeThrows() throws Exception {
        // JSON representing a simple string – the content itself is irrelevant;
        // the failure is triggered by the root type check before the JSON is even parsed.
        String json = "\"irrelevant\"";

        // Build a ReadOptions that enables “return JSON objects” mode.
        ReadOptions opts = new SimpleReadOptions(true);
        JsonReader reader = new JsonReader(
                new ByteArrayInputStream(json.getBytes("UTF-8")),
                opts);

        // Request a Dummy.class root type – not a supported type for JSON‑objects mode.
        // The call should throw JsonIoException from verifyRootType().
        reader.readObject(Dummy.class);
    }

    /**
     * Ensure that {@link JsonReader#close()} safely closes the underlying
     * {@link FastReader} without propagating an exception.
     */
    @Test
    public void testClose_Idempotent() throws Exception {
        String json = "null";
        JsonReader reader = new JsonReader(
                new ByteArrayInputStream(json.getBytes("UTF-8")),
                null);
        // First close – should succeed.
        reader.close();
        // Second close – should be a no‑op and also succeed.
        reader.close();
    }

    /**
     * The {@code getResolver()} accessor must return the resolver that was
     * created by the constructor.  This test simply checks that the instance
     * is non‑null and that multiple calls return the same object.
     */
    @Test
    public void testGetResolver_ReturnsSameInstance() throws Exception {
        String json = "null";
        JsonReader reader = new JsonReader(
                new ByteArrayInputStream(json.getBytes("UTF-8")),
                null);
        Resolver first = reader.getResolver();
        Resolver second = reader.getResolver();
        assertNotNull(first);
        assertSame(first, second);
        reader.close();
    }
}
