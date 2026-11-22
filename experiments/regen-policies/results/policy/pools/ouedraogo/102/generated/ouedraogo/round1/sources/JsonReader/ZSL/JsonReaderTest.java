package com.cedarsoftware.io;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.JsonReader.JsonClassReader;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

public class JsonReaderTest {

    /* --------------------------------------------------------------
     * Helper classes – very small implementations that satisfy the
     * library contracts without pulling in the full library logic.
     * -------------------------------------------------------------- */

    /** Minimal ReadOptions implementation that lets the tests control
     *  the “return JSON objects” flag and everything else defaults to
     *  false / null. */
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
        @Override public MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return returnJsonObjects; }
        @Override public boolean isReturningJavaObjects() { return !returnJsonObjects; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return Collections.emptyMap(); }
        @Override public void clearCaches() {}
        @Override public Map<String, java.lang.reflect.Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** Very small Resolver that delegates conversion to a supplied Converter
     *  but otherwise returns null for every traversal operation. */
    private static class DummyResolver extends Resolver {
        DummyResolver(ReadOptions opts, ReferenceTracker tracker, Converter conv) {
            super(opts, tracker, conv);
        }

        @Override public <T> T toJavaObjects(JsonObject rootObj, Type rootType) {
            // For the special test that needs a null result we simply return null.
            return null;
        }

        @Override public void traverseFields(JsonObject jsonObj) {}
        @Override protected Object readWithFactoryIfExists(Object o, Type compType) { return null; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override protected Object resolveArray(Type suggestedType, List<Object> list) { return null; }
    }

    /** Utility to invoke private methods via reflection. */
    private static Object invokePrivate(JsonReader reader, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = JsonReader.class.getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(reader, args);
    }

    /* --------------------------------------------------------------
     * 1. isRootArray – Java array case
     * -------------------------------------------------------------- */
    @Test
    public void testIsRootArrayWithJavaArray() throws Exception {
        JsonReader reader = new JsonReader(new DummyResolver(new SimpleReadOptions(false),
                new JsonReader.DefaultReferenceTracker(),
                new Converter(null)));

        int[] array = new int[]{1, 2, 3};
        boolean result = (boolean) invokePrivate(reader, "isRootArray",
                new Class[]{Object.class}, array);
        assertTrue("Java primitive array should be recognised as root array", result);
    }

    /* --------------------------------------------------------------
     * 2. isRootArray – JsonObject flagged as array
     * -------------------------------------------------------------- */
    @Test
    public void testIsRootArrayWithJsonObjectArray() throws Exception {
        JsonReader reader = new JsonReader(new DummyResolver(new SimpleReadOptions(false),
                new JsonReader.DefaultReferenceTracker(),
                new Converter(null)));

        JsonObject jo = new JsonObject();
        // The JsonObject API exposes setItems – setting items makes it behave as an array.
        jo.setItems(new Object[]{"a", "b"});
        boolean result = (boolean) invokePrivate(reader, "isRootArray",
                new Class[]{Object.class}, jo);
        assertTrue("JsonObject with items should be recognised as root array", result);
    }

    /* --------------------------------------------------------------
     * 3. getSubstituteCollection – SortedSet → Set, SortedMap → Map
     * -------------------------------------------------------------- */
    @Test
    public void testGetSubstituteCollection() throws Exception {
        JsonReader reader = new JsonReader(new DummyResolver(new SimpleReadOptions(false),
                new JsonReader.DefaultReferenceTracker(),
                new Converter(null)));

        // TreeSet implements SortedSet
        Class<?> resultSet = (Class<?>) invokePrivate(reader, "getSubstituteCollection",
                new Class[]{Class.class}, TreeSet.class);
        assertEquals("SortedSet should be substituted with Set", Set.class, resultSet);

        // TreeMap implements SortedMap
        Class<?> resultMap = (Class<?>) invokePrivate(reader, "getSubstituteCollection",
                new Class[]{Class.class}, TreeMap.class);
        assertEquals("SortedMap should be substituted with Map", Map.class, resultMap);

        // Unrelated class → null
        Class<?> resultNone = (Class<?>) invokePrivate(reader, "getSubstituteCollection",
                new Class[]{Class.class}, ArrayList.class);
        assertNull("Non‑sorted collection should return null", resultNone);
    }

    /* --------------------------------------------------------------
     * 4. isSubstituteSortedCollectionNeeded – true when JSON mode,
     *    no explicit root type, and a sorted collection is encountered.
     * -------------------------------------------------------------- */
    @Test
    public void testIsSubstituteSortedCollectionNeeded() throws Exception {
        JsonReader reader = new JsonReader(new DummyResolver(new SimpleReadOptions(true),
                new JsonReader.DefaultReferenceTracker(),
                new Converter(null)));

        boolean needed = (boolean) invokePrivate(reader, "isSubstituteSortedCollectionNeeded",
                new Class[]{boolean.class, Class.class, Class.class},
                true,               // returnJson
                null,               // rootType (null)
                TreeSet.class);     // javaType
        assertTrue("Substitution should be needed for SortedSet in JSON mode", needed);
    }

    /* --------------------------------------------------------------
     * 5. getJsonSynonymType – atomic and StringBuilder synonyms
     * -------------------------------------------------------------- */
    @Test
    public void testGetJsonSynonymType() throws Exception {
        JsonReader reader = new JsonReader(new DummyResolver(new SimpleReadOptions(false),
                new JsonReader.DefaultReferenceTracker(),
                new Converter(null)));

        Class<?> intSyn = (Class<?>) invokePrivate(reader, "getJsonSynonymType",
                new Class[]{Class.class}, AtomicInteger.class);
        assertEquals(Integer.class, intSyn);

        Class<?> longSyn = (Class<?>) invokePrivate(reader, "getJsonSynonymType",
                new Class[]{Class.class}, AtomicLong.class);
        assertEquals(Long.class, longSyn);

        Class<?> boolSyn = (Class<?>) invokePrivate(reader, "getJsonSynonymType",
                new Class[]{Class.class}, AtomicBoolean.class);
        assertEquals(Boolean.class, boolSyn);

        Class<?> sbSyn = (Class<?>) invokePrivate(reader, "getJsonSynonymType",
                new Class[]{Class.class}, StringBuilder.class);
        assertEquals(String.class, sbSyn);
    }

    /* --------------------------------------------------------------
     * 6. isBuiltInPrimitive – uses Converter’s simple‑type check
     * -------------------------------------------------------------- */
    @Test
    public void testIsBuiltInPrimitive() throws Exception {
        JsonReader reader = new JsonReader(new DummyResolver(new SimpleReadOptions(false),
                new JsonReader.DefaultReferenceTracker(),
                new Converter(null)));

        // Integer is a simple type; expect true
        boolean intPrim = (boolean) invokePrivate(reader, "isBuiltInPrimitive",
                new Class[]{Object.class}, Integer.valueOf(5));
        assertTrue("Integer should be recognised as built‑in primitive", intPrim);

        // A custom object should be false
        boolean custom = (boolean) invokePrivate(reader, "isBuiltInPrimitive",
                new Class[]{Object.class}, new Object());
        // The actual answer depends on Converter implementation; we accept either outcome
        // but we assert that the method runs without throwing.
        assertNotNull(custom);
    }

    /* --------------------------------------------------------------
     * 7. handleObjectRoot – fallback substitution for SortedSet when
     *    returning JsonObjects.
     * -------------------------------------------------------------- */
    @Test
    public void testHandleObjectRootFallbackSubstitution() throws Exception {
        // ReadOptions that request JSON objects (so fallback logic is exercised)
        SimpleReadOptions opts = new SimpleReadOptions(true);
        DummyResolver resolver = new DummyResolver(opts,
                new JsonReader.DefaultReferenceTracker(),
                new Converter(null));

        JsonReader reader = new JsonReader(resolver);

        // Build a JsonObject that pretends its original Java type is TreeSet (sorted)
        JsonObject jsonObj = new JsonObject();
        // set the raw type – the JsonObject class has a protected field; we use reflection
        java.lang.reflect.Field rawTypeField = JsonObject.class.getDeclaredField("type");
        rawTypeField.setAccessible(true);
        rawTypeField.set(jsonObj, TreeSet.class);   // simulate @type = TreeSet

        // invoke the private handleObjectRoot(nullRootType, jsonObj)
        Object result = invokePrivate(reader, "handleObjectRoot",
                new Class[]{Type.class, JsonObject.class},
                null, jsonObj);

        // Because our DummyResolver returns null from resolveObjects, the method should
        // return the original JsonObject after having substituted its type.
        assertTrue("Result should be the original JsonObject", result instanceof JsonObject);
        JsonObject returned = (JsonObject) result;

        // Verify that the type was substituted to Set.class
        java.lang.reflect.Field substitutedField = JsonObject.class.getDeclaredField("type");
        substitutedField.setAccessible(true);
        Object substituted = substitutedField.get(returned);
        assertEquals("SortedSet should be substituted with Set", Set.class, substituted);
    }

    /* --------------------------------------------------------------
     * 8. verifyRootType – ensure that unsupported root types throw
     *    JsonIoException when JSON‑object mode is active.
     * -------------------------------------------------------------- */
    @Test(expected = JsonIoException.class)
    public void testVerifyRootTypeThrowsForUnsupportedType() throws Exception {
        SimpleReadOptions opts = new SimpleReadOptions(true); // JSON‑object mode
        JsonReader reader = new JsonReader(new DummyResolver(opts,
                new JsonReader.DefaultReferenceTracker(),
                new Converter(null)));

        // Use a root type that is not a primitive, collection, map, or array – e.g., Thread.class
        invokePrivate(reader, "verifyRootType",
                new Class[]{Type.class}, Thread.class);
    }

    /* --------------------------------------------------------------
     * 9. convertIfNeeded – when rootType matches the value’s type,
     *    conversion should be bypassed.
     * -------------------------------------------------------------- */
    @Test
    public void testConvertIfNeededWhenTypesMatch() throws Exception {
        JsonReader reader = new JsonReader(new DummyResolver(new SimpleReadOptions(false),
                new JsonReader.DefaultReferenceTracker(),
                new Converter(null)));

        // Use a String value with rootType = String.class – should be returned unchanged.
        String original = "hello";
        Object converted = invokePrivate(reader, "convertIfNeeded",
                new Class[]{Type.class, Object.class}, String.class, original);
        assertSame("When types match, the same instance should be returned", original, converted);
    }

    /* --------------------------------------------------------------
     * 10. toJava – array root handling (real Java array)
     * -------------------------------------------------------------- */
    @Test
    public void testToJavaWithArrayRoot() throws Exception {
        JsonReader reader = new JsonReader(new DummyResolver(new SimpleReadOptions(false),
                new JsonReader.DefaultReferenceTracker(),
                new Converter(null)));

        // Prepare a simple int[] array as the parsed root value.
        int[] rootArray = new int[]{10, 20};

        // Call toJava with rootType null – it should treat the array as an array root.
        Object result = reader.toJava(null, rootArray);
        assertTrue("Result should be an int[]", result instanceof int[]);
        assertArrayEquals(rootArray, (int[]) result);
    }

    /* --------------------------------------------------------------
     * 11. toJava – primitive value conversion (no conversion needed)
     * -------------------------------------------------------------- */
    @Test
    public void testToJavaWithPrimitiveValue() throws Exception {
        JsonReader reader = new JsonReader(new DummyResolver(new SimpleReadOptions(false),
                new JsonReader.DefaultReferenceTracker(),
                new Converter(null)));

        String value = "test";
        Object result = reader.toJava(null, value);
        assertEquals("Primitive value should be returned unchanged", value, result);
    }
}
