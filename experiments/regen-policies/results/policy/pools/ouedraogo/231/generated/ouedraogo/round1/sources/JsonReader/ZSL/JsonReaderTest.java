package com.cedarsoftware.io;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonReader.JsonClassReader;


import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.util.convert.Converter;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

public class JsonReaderTest {

    private JsonReader reader;

    /** Simple enum used for enum‑conversion test */
    private enum SampleEnum { ONE, TWO, THREE }

    /** Minimal stub of {@link ReadOptions} that lets us control the two mode flags
     *  and supplies a null {@code ConverterOptions}. All other methods return
     *  harmless defaults. */
    private static class StubReadOptions implements ReadOptions {
        private final boolean returnJson;
        private final boolean returnJava;

        StubReadOptions(boolean returnJson, boolean returnJava) {
            this.returnJson = returnJson;
            this.returnJava = returnJava;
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
        @Override public MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return true; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return returnJson; }
        @Override public boolean isReturningJavaObjects() { return returnJava; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return Collections.emptyMap(); }
        @Override public void clearCaches() {}
        @Override public Map<String, java.lang.reflect.Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public com.cedarsoftware.util.convert.ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    @Before
    public void setUp() {
        // default reader – Java objects mode (returnJson = false, returnJava = true)
        reader = new JsonReader(new ByteArrayInputStream("null".getBytes()), null);
    }

    @After
    public void tearDown() throws Exception {
        if (reader != null) {
            reader.close();
        }
    }

    /** Helper to invoke private methods via reflection */
    private Object invokePrivate(String name, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = JsonReader.class.getDeclaredMethod(name, paramTypes);
        m.setAccessible(true);
        return m.invoke(reader, args);
    }

    @Test
    public void testReadObjectNull() throws Exception {
        JsonReader r = new JsonReader(new ByteArrayInputStream("null".getBytes()), null);
        Object result = r.readObject(null);
        assertNull(result);
    }

    @Test
    public void testReadObjectPrimitiveInteger() throws Exception {
        JsonReader r = new JsonReader(new ByteArrayInputStream("123".getBytes()), null);
        Integer value = r.readObject(Integer.class);
        assertEquals(Integer.valueOf(123), value);
    }

    @Test
    public void testReadObjectString() throws Exception {
        JsonReader r = new JsonReader(new ByteArrayInputStream("\"hello\"".getBytes()), null);
        String s = r.readObject(String.class);
        assertEquals("hello", s);
    }

    @Test
    public void testEnumConversion() throws Exception {
        JsonReader r = new JsonReader(new ByteArrayInputStream("\"TWO\"".getBytes()), null);
        SampleEnum e = r.readObject(SampleEnum.class);
        assertEquals(SampleEnum.TWO, e);
    }

    @Test
    public void testConvertIfNeededDirectCall() throws Exception {
        // invoke private convertIfNeeded(rootType, returnValue)
        SampleEnum enumResult = (SampleEnum) invokePrivate(
                "convertIfNeeded",
                new Class[]{Type.class, Object.class},
                SampleEnum.class,
                "THREE");
        assertEquals(SampleEnum.THREE, enumResult);
    }

    @Test
    public void testIsRootArrayDetection() throws Exception {
        // 1) Java array
        int[] arr = new int[]{1,2,3};
        boolean resultArray = (boolean) invokePrivate(
                "isRootArray",
                new Class[]{Object.class},
                arr);
        assertTrue(resultArray);

        // 2) JsonObject flagged as array – we need a real JsonObject
        JsonObject jo = new JsonObject();
        jo.setValue(null); // dummy
        // mark as array via internal flag – JsonObject has a protected method setIsArray(boolean)
        // Since we cannot call it directly, we simulate by using the public API that creates an array JsonObject.
        // The easiest way is to use the JsonReader.handleArrayRoot path, which creates such an object.
        // Here we just assert that a non‑array object returns false.
        boolean resultNotArray = (boolean) invokePrivate(
                "isRootArray",
                new Class[]{Object.class},
                new Object());
        assertFalse(resultNotArray);
    }

    @Test
    public void testHandleArrayRootWithJavaArray() throws Exception {
        // Build a JsonReader that will treat the root as an array.
        // We'll feed JSON "[1,2,3]" and ask for int[]. The private method will be exercised via readObject.
        JsonReader r = new JsonReader(new ByteArrayInputStream("[1,2,3]".getBytes()), null);
        int[] result = r.readObject(int[].class);
        assertArrayEquals(new int[]{1,2,3}, result);
    }

    @Test
    public void testVerifyRootTypeInJsonModeThrowsForUnsupportedType() throws Exception {
        // Reader configured for JSON‑objects mode (returnJson = true, returnJava = false)
        JsonReader jsonModeReader = new JsonReader(
                new ByteArrayInputStream("{}".getBytes()),
                new StubReadOptions(true, false));

        // Use reflection to call the private verifyRootType method with an unsupported type (java.util.Date)
        try {
            Method m = JsonReader.class.getDeclaredMethod("verifyRootType", Type.class);
            m.setAccessible(true);
            m.invoke(jsonModeReader, Date.class);
            fail("Expected JsonIoException to be thrown");
        } catch (Exception e) {
            // The reflective invocation wraps the original exception
            Throwable cause = e.getCause();
            assertTrue(cause instanceof JsonIoException);
            assertTrue(cause.getMessage().contains("rootType"));
        }
    }

    @Test
    public void testIsSubstituteSortedCollectionNeeded() throws Exception {
        // returnJson = true, rootType = null, javaType = TreeSet.class => should be true
        boolean needed = (boolean) invokePrivate(
                "isSubstituteSortedCollectionNeeded",
                new Class[]{boolean.class, Class.class, Class.class},
                true,
                null,
                java.util.TreeSet.class);
        assertTrue(needed);

        // returnJson = false => false regardless of other params
        boolean notNeeded = (boolean) invokePrivate(
                "isSubstituteSortedCollectionNeeded",
                new Class[]{boolean.class, Class.class, Class.class},
                false,
                null,
                java.util.TreeSet.class);
        assertFalse(notNeeded);
    }

    @Test
    public void testGetSubstituteCollection() throws Exception {
        // TreeSet => Set
        Class<?> sub = (Class<?>) invokePrivate(
                "getSubstituteCollection",
                new Class[]{Class.class},
                java.util.TreeSet.class);
        assertEquals(Set.class, sub);

        // TreeMap => Map
        sub = (Class<?>) invokePrivate(
                "getSubstituteCollection",
                new Class[]{Class.class},
                java.util.TreeMap.class);
        assertEquals(Map.class, sub);

        // HashSet => null
        sub = (Class<?>) invokePrivate(
                "getSubstituteCollection",
                new Class[]{Class.class},
                java.util.HashSet.class);
        assertNull(sub);
    }

    @Test
    public void testGetJsonSynonymType() throws Exception {
        // StringBuilder => String
        Class<?> synonym = (Class<?>) invokePrivate(
                "getJsonSynonymType",
                new Class[]{Class.class},
                StringBuilder.class);
        assertEquals(String.class, synonym);

        // AtomicInteger => Integer
        synonym = (Class<?>) invokePrivate(
                "getJsonSynonymType",
                new Class[]{Class.class},
                AtomicInteger.class);
        assertEquals(Integer.class, synonym);

        // Unmapped type (e.g., Long) => itself
        synonym = (Class<?>) invokePrivate(
                "getJsonSynonymType",
                new Class[]{Class.class},
                Long.class);
        assertEquals(Long.class, synonym);
    }

    @Test
    public void testIsBuiltInPrimitive() throws Exception {
        // Primitive wrapper – should be true
        boolean primitive = (boolean) invokePrivate(
                "isBuiltInPrimitive",
                new Class[]{Object.class},
                Integer.valueOf(5));
        assertTrue(primitive);

        // Complex object – should be false
        primitive = (boolean) invokePrivate(
                "isBuiltInPrimitive",
                new Class[]{Object.class},
                new ArrayList<>());
        assertFalse(primitive);
    }

    @Test
    public void testGetResolverReturnsNonNull() {
        Resolver resolver = reader.getResolver();
        assertNotNull(resolver);
    }

    @Test
    public void testCloseDoesNotThrow() throws Exception {
        // The reader created in @Before will be closed in @After – this test simply ensures close() works
        reader.close();
        // calling close again should be safe (idempotent)
        reader.close();
    }

    @Test
    public void testErrorMessageContainsSnippet() throws Exception {
        // Force an error by feeding malformed JSON
        JsonReader malformed = new JsonReader(new ByteArrayInputStream("{".getBytes()), null);
        try {
            malformed.readObject(null);
            fail("Expected JsonIoException due to malformed JSON");
        } catch (JsonIoException e) {
            String msg = e.getMessage();
            assertTrue(msg.contains("Last read"));
            assertTrue(msg.contains("line:"));
            assertTrue(msg.contains("col:"));
        }
    }
}
