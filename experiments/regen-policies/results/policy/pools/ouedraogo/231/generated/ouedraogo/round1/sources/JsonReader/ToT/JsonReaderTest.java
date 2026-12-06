package com.cedarsoftware.io;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.JsonReader.JsonClassReader;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

public class JsonReaderTest {

    /**
     * Minimal {@link ReadOptions} implementation used for testing.
     * All methods return safe default values unless explicitly overridden.
     */
    private static class SimpleReadOptions implements ReadOptions {
        private final boolean returningJsonObjects;
        private final boolean returningJavaObjects;
        private final boolean closeStream;

        SimpleReadOptions(boolean returningJsonObjects, boolean returningJavaObjects, boolean closeStream) {
            this.returningJsonObjects = returningJsonObjects;
            this.returningJavaObjects = returningJavaObjects;
            this.closeStream = closeStream;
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
        @Override public boolean isCloseStream() { return closeStream; }
        @Override public int getMaxDepth() { return 0; }
        @Override public int getLruSize() { return 0; }
        @Override public String getTypeNameAlias(String typeName) { return null; }
        @Override public boolean isClassCoerced(Class<?> clazz) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return null; }
        @Override public MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return true; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return returningJsonObjects; }
        @Override public boolean isReturningJavaObjects() { return returningJavaObjects; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return Collections.emptyMap(); }
        @Override public void clearCaches() {}
        @Override public Map<String, java.lang.reflect.Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return new ConverterOptions(); }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /**
     * Subclass of {@link JsonReader} exposing protected and private members for testing.
     */
    private static class TestableJsonReader extends JsonReader {
        TestableJsonReader(InputStream in, ReadOptions opts) {
            super(in, opts);
        }

        // expose protected getReader
        FastReader exposeGetReader(InputStream in) {
            return super.getReader(in);
        }

        // Helper to invoke private methods via reflection
        Object invokePrivate(String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
            java.lang.reflect.Method m = JsonReader.class.getDeclaredMethod(methodName, paramTypes);
            m.setAccessible(true);
            return m.invoke(this, args);
        }
    }

    /*** 1. Test protected getReader creates a FastReader that reads UTF‑8 correctly ***/
    @Test
    public void testGetReaderReadsUtf8() throws Exception {
        String text = "café"; // contains a non‑ASCII character
        InputStream in = new ByteArrayInputStream(text.getBytes("UTF-8"));
        TestableJsonReader reader = new TestableJsonReader(in, new SimpleReadOptions(false, true, false));
        FastReader fr = reader.exposeGetReader(in);
        char[] buf = new char[10];
        int read = fr.read(buf, 0, buf.length);
        assertEquals(text.length(), read);
        assertEquals(text, new String(buf, 0, read));
        fr.close();
    }

    /*** 2. Verify isRootArray correctly identifies Java arrays and JsonObject arrays ***/
    @Test
    public void testIsRootArray() throws Exception {
        TestableJsonReader reader = new TestableJsonReader(new ByteArrayInputStream(new byte[0]),
                new SimpleReadOptions(false, true, false));

        // Java array case
        Integer[] intArray = new Integer[]{1, 2, 3};
        Boolean result = (Boolean) reader.invokePrivate("isRootArray",
                new Class[]{Object.class}, intArray);
        assertTrue(result);

        // JsonObject flagged as array (setItems makes it an array)
        JsonObject jsonObj = new JsonObject();
        jsonObj.setItems(new Object[]{"a", "b"});
        result = (Boolean) reader.invokePrivate("isRootArray",
                new Class[]{Object.class}, jsonObj);
        assertTrue(result);

        // Non‑array object
        result = (Boolean) reader.invokePrivate("isRootArray",
                new Class[]{Object.class}, "plain string");
        assertFalse(result);
    }

    /*** 3. handleArrayRoot should return the original array when no rootType is supplied ***/
    @Test
    public void testHandleArrayRootReturnsSameArrayWhenRootTypeNull() throws Exception {
        TestableJsonReader reader = new TestableJsonReader(new ByteArrayInputStream(new byte[0]),
                new SimpleReadOptions(false, true, false));

        String[] src = new String[]{"x", "y"};
        Object result = reader.invokePrivate("handleArrayRoot",
                new Class[]{Type.class, Object.class}, null, src);
        assertTrue(result instanceof String[]);
        assertArrayEquals(src, (String[]) result);
    }

    /*** 4. convertIfNeeded should perform enum conversion from String ***/
    @Test
    public void testConvertIfNeededEnumConversion() throws Exception {
        TestableJsonReader reader = new TestableJsonReader(new ByteArrayInputStream(new byte[0]),
                new SimpleReadOptions(false, true, false));

        // Use a simple enum for the test
        enum Color { RED, GREEN, BLUE }

        Object result = reader.invokePrivate("convertIfNeeded",
                new Class[]{Type.class, Object.class}, Color.class, "GREEN");
        assertTrue(result instanceof Color);
        assertEquals(Color.GREEN, result);
    }

    /*** 5. verifyRootType accepts simple supported types and rejects unsupported ones ***/
    @Test
    public void testVerifyRootTypeAcceptsSupportedAndRejectsUnsupported() throws Exception {
        // Reader that returns Java objects (no verification needed)
        TestableJsonReader readerJava = new TestableJsonReader(new ByteArrayInputStream(new byte[0]),
                new SimpleReadOptions(false, true, false));

        // Should pass for primitive wrapper
        readerJava.invokePrivate("verifyRootType", new Class[]{Type.class}, Integer.class);

        // Reader that returns JsonObjects – supported collection type
        TestableJsonReader readerJson = new TestableJsonReader(new ByteArrayInputStream(new byte[0]),
                new SimpleReadOptions(true, false, false));

        // Should pass for List (a Collection)
        readerJson.invokePrivate("verifyRootType", new Class[]{Type.class}, List.class);

        // Should fail for an unrelated class (e.g., Thread)
        try {
            readerJson.invokePrivate("verifyRootType", new Class[]{Type.class}, Thread.class);
            fail("Expected JsonIoException for unsupported root type");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            assertTrue(ite.getCause() instanceof JsonIoException);
        }
    }

    /*** 6. isSubstituteSortedCollectionNeeded logic ***/
    @Test
    public void testIsSubstituteSortedCollectionNeeded() throws Exception {
        TestableJsonReader reader = new TestableJsonReader(new ByteArrayInputStream(new byte[0]),
                new SimpleReadOptions(true, false, false));

        // No root type, sorted set -> should be true
        boolean result = (Boolean) reader.invokePrivate("isSubstituteSortedCollectionNeeded",
                new Class[]{boolean.class, Class.class, Class.class},
                true, null, TreeSet.class);
        assertTrue(result);

        // Root type supplied -> false
        result = (Boolean) reader.invokePrivate("isSubstituteSortedCollectionNeeded",
                new Class[]{boolean.class, Class.class, Class.class},
                true, String.class, TreeSet.class);
        assertFalse(result);

        // Not returning JsonObjects -> false
        TestableJsonReader readerJava = new TestableJsonReader(new ByteArrayInputStream(new byte[0]),
                new SimpleReadOptions(false, true, false));
        result = (Boolean) readerJava.invokePrivate("isSubstituteSortedCollectionNeeded",
                new Class[]{boolean.class, Class.class, Class.class},
                false, null, TreeSet.class);
        assertFalse(result);
    }

    /*** 7. getSubstituteCollection returns proper markers ***/
    @Test
    public void testGetSubstituteCollection() throws Exception {
        TestableJsonReader reader = new TestableJsonReader(new ByteArrayInputStream(new byte[0]),
                new SimpleReadOptions(true, false, false));

        Class<?> result = (Class<?>) reader.invokePrivate("getSubstituteCollection",
                new Class[]{Class.class}, TreeSet.class);
        assertEquals(Set.class, result);

        result = (Class<?>) reader.invokePrivate("getSubstituteCollection",
                new Class[]{Class.class}, TreeMap.class);
        assertEquals(Map.class, result);

        result = (Class<?>) reader.invokePrivate("getSubstituteCollection",
                new Class[]{Class.class}, HashSet.class);
        assertNull(result);
    }

    /*** 8. getJsonSynonymType mapping for atomic and StringBuilder types ***/
    @Test
    public void testGetJsonSynonymTypeMappings() throws Exception {
        TestableJsonReader reader = new TestableJsonReader(new ByteArrayInputStream(new byte[0]),
                new SimpleReadOptions(false, true, false));

        Class<?> result = (Class<?>) reader.invokePrivate("getJsonSynonymType",
                new Class[]{Class.class}, StringBuilder.class);
        assertEquals(String.class, result);

        result = (Class<?>) reader.invokePrivate("getJsonSynonymType",
                new Class[]{Class.class}, AtomicInteger.class);
        assertEquals(Integer.class, result);

        result = (Class<?>) reader.invokePrivate("getJsonSynonymType",
                new Class[]{Class.class}, AtomicBoolean.class);
        assertEquals(Boolean.class, result);

        // Unmapped type should return itself
        result = (Class<?>) reader.invokePrivate("getJsonSynonymType",
                new Class[]{Class.class}, Date.class);
        assertEquals(Date.class, result);
    }

    /*** 9. isBuiltInPrimitive uses the underlying Converter's simple‑type check ***/
    @Test
    public void testIsBuiltInPrimitive() throws Exception {
        TestableJsonReader reader = new TestableJsonReader(new ByteArrayInputStream(new byte[0]),
                new SimpleReadOptions(false, true, false));

        // Primitive wrapper – should be true
        Boolean result = (Boolean) reader.invokePrivate("isBuiltInPrimitive",
                new Class[]{Object.class}, Integer.valueOf(5));
        assertTrue(result);

        // String – also simple
        result = (Boolean) reader.invokePrivate("isBuiltInPrimitive",
                new Class[]{Object.class}, "hello");
        assertTrue(result);

        // Complex object – false
        result = (Boolean) reader.invokePrivate("isBuiltInPrimitive",
                new Class[]{Object.class}, new ArrayList<>());
        assertFalse(result);
    }

    /*** 10. close() should close the underlying FastReader without throwing ***/
    @Test
    public void testCloseClosesFastReader() throws Exception {
        // FastReader wraps an InputStreamReader; we can verify that after close,
        // further reads throw an IOException.
        InputStream in = new ByteArrayInputStream("{}".getBytes("UTF-8"));
        TestableJsonReader reader = new TestableJsonReader(in,
                new SimpleReadOptions(false, true, false));
        reader.close();

        // Attempt to read again – expect an exception because the stream is closed.
        try {
            reader.exposeGetReader(new ByteArrayInputStream("{}".getBytes("UTF-8"))).read();
            fail("Expected IOException after close");
        } catch (Exception ignored) {
            // Expected path – FastReader throws when underlying stream is closed.
        }
    }

    /*** 11. getResolver returns the resolver used by the reader ***/
    @Test
    public void testGetResolver() {
        TestableJsonReader reader = new TestableJsonReader(new ByteArrayInputStream(new byte[0]),
                new SimpleReadOptions(false, true, false));
        Resolver resolver = reader.getResolver();
        assertNotNull(resolver);
        // The resolver should expose the same ReadOptions we passed in
        assertSame(reader.readOptions, resolver.getReadOptions());
    }

    /*** 12. getErrorMessage includes snippet, line and column when input is present ***/
    @Test
    public void testGetErrorMessageIncludesSnippet() throws Exception {
        // Create a reader with a non‑empty input so that getLastSnippet() is meaningful.
        String malformed = "{\"bad\": [1, 2,}";
        InputStream in = new ByteArrayInputStream(malformed.getBytes("UTF-8"));
        TestableJsonReader reader = new TestableJsonReader(in,
                new SimpleReadOptions(false, true, false));

        // Force a parsing error by invoking readObject with a type that will cause the parser to read.
        // Since JsonParser is a stub, we trigger the error path via reflection on the private method.
        try {
            reader.invokePrivate("readObject", new Class[]{Type.class}, null);
            fail("Expected JsonIoException due to parsing error");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            assertTrue(cause instanceof JsonIoException);
            String msg = cause.getMessage();
            assertTrue(msg.contains("Last read:"));
            assertTrue(msg.contains("line:"));
            assertTrue(msg.contains("col:"));
        }
    }
}
