package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class ObjectResolverTest {

    /* ----------------------------------------------------------------------
     * Helper stub implementations for the various interfaces used by
     * ObjectResolver.  They provide the minimal behaviour required for the
     * tests and avoid any need for external libraries or mocking frameworks.
     * ---------------------------------------------------------------------- */

    /** Simple ReadOptions stub – most methods return harmless defaults. */
    private static class StubReadOptions implements ReadOptions {
        private final Map<String, Injector> injectorMap = new HashMap<>();

        void addInjector(String name, Injector inj) {
            injectorMap.put(name, inj);
        }

        @Override public boolean isFloatingPointDouble() { return false; }
        @Override public boolean isFloatingPointBigDecimal() { return false; }
        @Override public boolean isFloatingPointBoth() { return false; }
        @Override public boolean isIntegerTypeLong() { return false; }
        @Override public boolean isIntegerTypeBigInteger() { return false; }
        @Override public boolean isIntegerTypeBoth() { return false; }
        @Override public boolean isAllowNanAndInfinity() { return false; }
        @Override public ClassLoader getClassLoader() { return getClass().getClassLoader(); }
        @Override public boolean isFailOnUnknownType() { return false; }
        @Override public Class<?> getUnknownTypeClass() { return null; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getMaxDepth() { return 0; }
        @Override public int getLruSize() { return 0; }
        @Override public String getTypeNameAlias(String typeName) { return typeName; }
        @Override public boolean isClassCoerced(String className) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return c; }
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return false; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return injectorMap; }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** Very small ReferenceTracker implementation based on a HashMap. */
    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(JsonObject jObj) { return null; }
        @Override public JsonObject get(Long l) { return map.get(l); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Converter stub that knows how to convert null to primitive defaults. */
    private static class StubConverter implements Converter {
        @Override public boolean isConversionSupportedFor(Class<?> src, Class<?> dst) { return true; }
        @Override public <T> T convert(Object src, Class<T> dst) {
            if (src == null) {
                if (dst.isPrimitive()) {
                    if (dst == int.class) return (T) Integer.valueOf(0);
                    if (dst == long.class) return (T) Long.valueOf(0L);
                    if (dst == boolean.class) return (T) Boolean.FALSE;
                    if (dst == double.class) return (T) Double.valueOf(0.0);
                    if (dst == float.class) return (T) Float.valueOf(0f);
                    if (dst == short.class) return (T) Short.valueOf((short)0);
                    if (dst == byte.class) return (T) Byte.valueOf((byte)0);
                    if (dst == char.class) return (T) Character.valueOf('\0');
                }
                return null;
            }
            // simple pass‑through for the tests
            return (T) src;
        }
    }

    /** Simple POJO used throughout the tests. */
    public static class Sample {
        public int intField;
        public String strField;
        public Sample ref;
        public List<String> listField;
    }

    /** Extends ObjectResolver exposing the protected helpers and overriding
     *  abstract members that rely on the parent Resolver implementation. */
    private static class TestableObjectResolver extends ObjectResolver {
        private final StubReadOptions readOptions;
        private final StubReferenceTracker referenceTracker;
        private final StubConverter converter;
        private final Deque<JsonObject> pushStack = new ArrayDeque<>();

        protected TestableObjectResolver(StubReadOptions ro, StubReferenceTracker rt, StubConverter cv) {
            super(ro, rt, cv);
            this.readOptions = ro;
            this.referenceTracker = rt;
            this.converter = cv;
        }

        @Override public ReadOptions getReadOptions() { return readOptions; }
        @Override public ReferenceTracker getReferences() { return referenceTracker; }
        @Override public Converter getConverter() { return converter; }

        @Override public void push(JsonObject jsonObject) {
            // For the purpose of the unit tests we only need to record that push was called.
            pushStack.push(jsonObject);
        }

        /** expose protected handleMissingField for testing */
        void callHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            handleMissingField(jsonObj, rhs, missingField);
        }

        /** expose protected readWithFactoryIfExists for testing */
        Object callReadWithFactoryIfExists(Object o, Class<?> inferred) {
            return readWithFactoryIfExists(o, inferred);
        }

        /** expose protected traverseCollection for testing */
        void callTraverseCollection(JsonObject jsonObj) {
            traverseCollection(jsonObj);
        }

        /** expose protected traverseArray for testing */
        void callTraverseArray(JsonObject jsonObj) {
            traverseArray(jsonObj);
        }

        /** expose protected markUntypedObjects via reflection in the test where needed */
    }

    /* ----------------------------------------------------------------------
     * 1. Public method signatures of ObjectResolver
     * ---------------------------------------------------------------------- */
    // public void traverseFields(final JsonObject jsonObj)
    // public void assignField(final JsonObject jsonObj, final Injector injector, final Object rhs)
    // protected void handleMissingField(final JsonObject jsonObj, final Object rhs, final String missingField)
    // protected void traverseCollection(final JsonObject jsonObj)
    // protected void traverseArray(final JsonObject jsonObj)
    // protected Object readWithFactoryIfExists(final Object o, final Class<?> inferredType)

    /* ----------------------------------------------------------------------
     * 2. Basic test cases for each public method
     * ---------------------------------------------------------------------- */

    @Test
    public void testTraverseFieldsInvokesAssignForKnownInjectors() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        Sample target = new Sample();
        JsonObject json = new JsonObject();
        json.setTarget(target);
        json.put("intField", 42);
        json.put("strField", "hello");

        // create injectors for the two fields
        Field intF = Sample.class.getField("intField");
        Field strF = Sample.class.getField("strField");
        Injector intInj = Injector.create(intF, "intField");
        Injector strInj = Injector.create(strF, "strField");
        ro.addInjector("intField", intInj);
        ro.addInjector("strField", strInj);

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, cv);
        resolver.traverseFields(json);

        assertEquals(42, target.intField);
        assertEquals("hello", target.strField);
    }

    @Test
    public void testAssignField_PrimitiveNullSetsDefault() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        Sample target = new Sample();
        JsonObject json = new JsonObject();
        json.setTarget(target);

        Field intF = Sample.class.getField("intField");
        Injector intInj = Injector.create(intF, "intField");
        ro.addInjector("intField", intInj);

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, cv);
        // rhs is null – primitive field should become 0
        resolver.assignField(json, intInj, null);

        assertEquals(0, target.intField);
    }

    @Test
    public void testAssignField_NonPrimitiveNullSetsNull() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        Sample target = new Sample();
        JsonObject json = new JsonObject();
        json.setTarget(target);

        Field strF = Sample.class.getField("strField");
        Injector strInj = Injector.create(strF, "strField");
        ro.addInjector("strField", strInj);

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, cv);
        resolver.assignField(json, strInj, null);

        assertNull(target.strField);
    }

    @Test
    public void testAssignField_JsonObjectReferenceSetsTarget() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        Sample target = new Sample();
        Sample other = new Sample();
        other.intField = 7;

        JsonObject json = new JsonObject();
        json.setTarget(target);

        // RHS JsonObject wrapping 'other'
        JsonObject rhs = new JsonObject();
        rhs.setTarget(other);
        rhs.setJavaType(Sample.class);

        Field refF = Sample.class.getField("ref");
        Injector refInj = Injector.create(refF, "ref");
        ro.addInjector("ref", refInj);

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, cv);
        resolver.assignField(json, refInj, rhs);

        assertSame(other, target.ref);
    }

    @Test
    public void testAssignField_EmptyStringForNonStringFieldBecomesNull() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        Sample target = new Sample();
        JsonObject json = new JsonObject();
        json.setTarget(target);

        Field intF = Sample.class.getField("intField");
        Injector intInj = Injector.create(intF, "intField");
        ro.addInjector("intField", intInj);

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, cv);
        resolver.assignField(json, intInj, "   ");

        // Empty/blank string for a primitive field should be treated as null → default 0
        assertEquals(0, target.intField);
    }

    /* ----------------------------------------------------------------------
     * 3. Edge‑case / exception handling tests
     * ---------------------------------------------------------------------- */

    @Test(expected = JsonIoException.class)
    public void testHandleMissingField_ThrowsWhenConverterFails() throws Exception {
        // Build a ReadOptions that returns a custom reader which throws.
        StubReadOptions ro = new StubReadOptions() {
            @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) {
                return (o, resolver) -> { throw new RuntimeException("boom"); };
            }
        };
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        Sample target = new Sample();
        JsonObject json = new JsonObject();
        json.setTarget(target);

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, cv);
        // invoke protected method via the public wrapper
        resolver.callHandleMissingField(json, "value", "missingField");
    }

    @Test
    public void testReadWithFactoryIfExists_UsesClassFactory() {
        // custom class
        class Custom { public String data; }

        // custom factory that creates a pre‑populated instance
        JsonReader.ClassFactory factory = (jsonObj, resolver) -> {
            Custom c = new Custom();
            c.data = "fromFactory";
            return c;
        };

        StubReadOptions ro = new StubReadOptions() {
            @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) {
                return c == Custom.class ? factory : null;
            }
        };
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, cv);

        JsonObject json = new JsonObject();
        json.setJavaType(Custom.class); // no target yet

        Object result = resolver.callReadWithFactoryIfExists(json, Custom.class);
        assertNotNull(result);
        assertTrue(result instanceof Custom);
        assertEquals("fromFactory", ((Custom) result).data);
    }

    @Test
    public void testTraverseCollection_WithEnumValues() {
        enum Color { RED, GREEN, BLUE }

        // Build a JsonObject representing a collection of enum values stored as Strings
        JsonObject collectionObj = new JsonObject();
        collectionObj.setTarget(new ArrayList<>());
        collectionObj.put("@enum", Color.class.getName());
        collectionObj.setJsonArray(new Object[] { "RED", "GREEN", null });

        StubReadOptions ro = new StubReadOptions() {
            @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        };
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, cv);
        resolver.callTraverseCollection(collectionObj);

        @SuppressWarnings("unchecked")
        List<Color> result = (List<Color>) collectionObj.getTarget();
        assertEquals(3, result.size());
        assertEquals(Color.RED, result.get(0));
        assertEquals(Color.GREEN, result.get(1));
        assertNull(result.get(2));
    }

    @Test
    public void testTraverseArray_CharArrayFromStringRepresentation() {
        // Simulate a JsonObject that holds a char[] represented as a single‑element array with a String
        JsonObject arrayObj = new JsonObject();
        char[] target = new char[0];
        arrayObj.setTarget(target);
        arrayObj.setJsonArray(new Object[] { new Object[] { "abc" } }); // outer array = one element, inner = String array

        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, cv);
        resolver.callTraverseArray(arrayObj);

        assertArrayEquals(new char[] { 'a', 'b', 'c' }, (char[]) arrayObj.getTarget());
    }

    @Test
    public void testMarkUntypedObjects_LeavesAlreadyTypedJsonObjectAlone() throws Exception {
        // This test reaches into the private method via reflection to ensure that
        // a JsonObject that already has a javaType set is not overwritten.
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter cv = new StubConverter();

        TestableObjectResolver resolver = new TestableObjectResolver(ro, rt, cv);

        JsonObject alreadyTyped = new JsonObject();
        alreadyTyped.setJavaType(String.class);
        alreadyTyped.put("value", "test");

        // invoke private markUntypedObjects
        java.lang.reflect.Method m = ObjectResolver.class.getDeclaredMethod(
                "markUntypedObjects", Type.class, Object.class, Class.class);
        m.setAccessible(true);
        // use a ParameterizedType – we can use java.util.List<String> via reflection
        java.lang.reflect.Type paramType = new java.lang.reflect.ParameterizedType() {
            @Override public Type[] getActualTypeArguments() { return new Type[] { String.class }; }
            @Override public Type getRawType() { return List.class; }
            @Override public Type getOwnerType() { return null; }
        };
        // call the method – it should not change the existing javaType
        m.invoke(resolver, paramType, alreadyTyped, List.class);
        assertEquals(String.class, alreadyTyped.getJavaType());
    }

    /* ----------------------------------------------------------------------
     * 4. Merge all tests into a single JUnit 4 test class – already done.
     * ---------------------------------------------------------------------- */
}
