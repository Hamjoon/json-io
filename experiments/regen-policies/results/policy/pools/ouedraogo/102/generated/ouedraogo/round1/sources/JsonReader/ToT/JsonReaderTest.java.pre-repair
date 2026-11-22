package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.JsonReader.JsonClassReader;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

public class JsonReaderTest {

    /**
     * Minimal {@link ReadOptions} implementation used for tests that need a
     * non‑default configuration (e.g. JSON‑objects mode).  All methods return
     * safe default values unless otherwise noted.
     */
    private static class SimpleReadOptions implements ReadOptions {
        private final boolean returnJsonObjects;
        private final boolean returnJavaObjects;

        SimpleReadOptions(boolean returnJsonObjects, boolean returnJavaObjects) {
            this.returnJsonObjects = returnJsonObjects;
            this.returnJavaObjects = returnJavaObjects;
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
        @Override public boolean isReturningJsonObjects() { return returnJsonObjects; }
        @Override public boolean isReturningJavaObjects() { return returnJavaObjects; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return Collections.emptyMap(); }
        @Override public void clearCaches() {}
        @Override public Map<String, java.lang.reflect.Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /**
     * A thin subclass exposing the protected methods of {@link JsonReader}
     * that we want to test directly via reflection or public wrappers.
     */
    private static class TestableJsonReader extends JsonReader {
        TestableJsonReader(InputStream in, ReadOptions ro) {
            super(in, ro);
        }

        // expose protected resolveObjects for testing
        @Override
        public <T> T resolveObjects(JsonObject rootObj, Type rootType) {
            return super.resolveObjects(rootObj, rootType);
        }

        // expose private helper methods via public wrappers for the test suite
        public boolean callIsRootArray(Object value) throws Exception {
            java.lang.reflect.Method m = JsonReader.class.getDeclaredMethod("isRootArray", Object.class);
            m.setAccessible(true);
            return (boolean) m.invoke(this, value);
        }

        public Object callHandleArrayRoot(Type rootType, Object root) throws Exception {
            java.lang.reflect.Method m = JsonReader.class.getDeclaredMethod("handleArrayRoot", Type.class, Object.class);
            m.setAccessible(true);
            return m.invoke(this, rootType, root);
        }

        public Object callHandleObjectRoot(Type rootType, JsonObject jsonObj) throws Exception {
            java.lang.reflect.Method m = JsonReader.class.getDeclaredMethod("handleObjectRoot", Type.class, JsonObject.class);
            m.setAccessible(true);
            return m.invoke(this, rootType, jsonObj);
        }

        public boolean callIsSubstituteSortedCollectionNeeded(boolean returnJson, Class<?> rootType, Class<?> javaType) throws Exception {
            java.lang.reflect.Method m = JsonReader.class.getDeclaredMethod("isSubstituteSortedCollectionNeeded", boolean.class, Class.class, Class.class);
            m.setAccessible(true);
            return (boolean) m.invoke(this, returnJson, rootType, javaType);
        }

        public Class<?> callGetSubstituteCollection(Class<?> javaType) throws Exception {
            java.lang.reflect.Method m = JsonReader.class.getDeclaredMethod("getSubstituteCollection", Class.class);
            m.setAccessible(true);
            return (Class<?>) m.invoke(this, javaType);
        }

        public Class<?> callGetJsonSynonymType(Class<?> javaType) throws Exception {
            java.lang.reflect.Method m = JsonReader.class.getDeclaredMethod("getJsonSynonymType", Class.class);
            m.setAccessible(true);
            return (Class<?>) m.invoke(this, javaType);
        }

        public boolean callIsBuiltInPrimitive(Object obj) throws Exception {
            java.lang.reflect.Method m = JsonReader.class.getDeclaredMethod("isBuiltInPrimitive", Object.class);
            m.setAccessible(true);
            return (boolean) m.invoke(this, obj);
        }
    }

    /** Simple POJO used for object‑root deserialization tests. */
    public static class Person implements Serializable {
        public String name;
        public int age;

        // equals / hashCode for easy assertions
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age && Objects.equals(name, p.name);
        }
        @Override public int hashCode() { return Objects.hash(name, age); }
    }

    @Test
    public void testReadObjectArrayRoot() throws Exception {
        String json = "[1,2,3]";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        TestableJsonReader reader = new TestableJsonReader(in, null); // default options (java objects mode)

        int[] result = reader.readObject(int[].class);
        assertNotNull(result);
        assertArrayEquals(new int[]{1,2,3}, result);
    }

    @Test
    public void testReadObjectNullRoot() throws Exception {
        String json = "null";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        TestableJsonReader reader = new TestableJsonReader(in, null);
        Object result = reader.readObject(Object.class);
        assertNull(result);
    }

    @Test
    public void testVerifyRootTypeInvalidInJsonMode() {
        // JSON‑objects mode – returnJsonObjects = true, returnJavaObjects = false
        ReadOptions ro = new SimpleReadOptions(true, false);
        String json = "{}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        TestableJsonReader reader = new TestableJsonReader(in, ro);

        // Using a custom class (Person) as root type should trigger JsonIoException
        try {
            reader.readObject(Person.class);
            fail("Expected JsonIoException due to unsupported root type in JSON‑objects mode");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("rootType"));
        }
    }

    @Test
    public void testGetJsonSynonymTypeMapping() throws Exception {
        TestableJsonReader reader = new TestableJsonReader(new ByteArrayInputStream(new byte[0]), null);

        assertEquals(String.class, reader.callGetJsonSynonymType(StringBuilder.class));
        assertEquals(String.class, reader.callGetJsonSynonymType(StringBuffer.class));
        assertEquals(Integer.class, reader.callGetJsonSynonymType(AtomicInteger.class));
        assertEquals(Long.class, reader.callGetJsonSynonymType(AtomicLong.class));
        assertEquals(Boolean.class, reader.callGetJsonSynonymType(AtomicBoolean.class));
        // unknown type should be returned unchanged
        assertEquals(Date.class, reader.callGetJsonSynonymType(Date.class));
    }

    @Test
    public void testIsBuiltInPrimitiveDetection() throws Exception {
        TestableJsonReader reader = new TestableJsonReader(new ByteArrayInputStream(new byte[0]), null);

        assertTrue(reader.callIsBuiltInPrimitive(123));                 // Integer (wrapper)
        assertTrue(reader.callIsBuiltInPrimitive("hello"));            // String
        assertTrue(reader.callIsBuiltInPrimitive(true));              // Boolean
        assertFalse(reader.callIsBuiltInPrimitive(new StringBuilder())); // Not a built‑in primitive
        assertFalse(reader.callIsBuiltInPrimitive(new Person()));      // Custom POJO
    }

    @Test
    public void testSubstituteSortedCollectionNeededLogic() throws Exception {
        TestableJsonReader reader = new TestableJsonReader(new ByteArrayInputStream(new byte[0]), null);
        // Simulate JSON‑objects mode, no explicit root type, and a SortedSet implementation
        boolean needed = reader.callIsSubstituteSortedCollectionNeeded(true, null, java.util.TreeSet.class);
        assertTrue("SortedSet should trigger substitution in JSON‑objects mode", needed);

        // If returning Java objects, substitution is not required
        needed = reader.callIsSubstituteSortedCollectionNeeded(false, null, java.util.TreeSet.class);
        assertFalse(needed);
    }

    @Test
    public void testGetSubstituteCollection() throws Exception {
        TestableJsonReader reader = new TestableJsonReader(new ByteArrayInputStream(new byte[0]), null);
        assertEquals(Set.class, reader.callGetSubstituteCollection(java.util.TreeSet.class));
        assertEquals(Map.class, reader.callGetSubstituteCollection(java.util.TreeMap.class));
        assertNull(reader.callGetSubstituteCollection(ArrayList.class));
    }

    @Test
    public void testResolveObjectsFromJsonObject() throws Exception {
        // Build a JsonObject that represents a Person: {"name":"Bob","age":30}
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("name", "Bob");
        jsonObj.put("age", 30);
        jsonObj.setType(Person.class); // indicate target type

        TestableJsonReader reader = new TestableJsonReader(new ByteArrayInputStream(new byte[0]), null);
        Person result = reader.resolveObjects(jsonObj, Person.class);
        assertNotNull(result);
        assertEquals("Bob", result.name);
        assertEquals(30, result.age);
    }

    @Test
    public void testGetResolverAndClose() throws Exception {
        String json = "{\"name\":\"Alice\",\"age\":25}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        TestableJsonReader reader = new TestableJsonReader(in, null);
        assertNotNull(reader.getResolver());

        // Ensure close() does not throw and clears the underlying FastReader
        reader.close();
        // After close, attempting to read should result in an exception (stream closed)
        try {
            reader.readObject(Object.class);
            fail("Expected JsonIoException after reading from a closed JsonReader");
        } catch (JsonIoException ignored) {
            // Expected – the internal FastReader will report an error
        }
    }
}
