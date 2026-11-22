package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ObjectResolver}.
 *
 * The suite builds lightweight stub implementations of the library interfaces
 * (ReadOptions, ReferenceTracker, Converter) so that the real {@code ObjectResolver}
 * logic can be exercised without any external dependencies or mocking frameworks.
 *
 * All public methods of {@code ObjectResolver} are covered, and each protected
 * method that contains non‑trivial logic is exposed through a test‑only subclass
 * to allow direct verification of edge‑cases and exception handling.
 */
public class ObjectResolverTest {

    /* --------------------------------------------------------------------- *
     *  Simple POJOs used in the tests
     * --------------------------------------------------------------------- */
    public static class SimpleBean {
        public int intValue;               // primitive
        public String stringValue;         // reference type
        public List<String> list;          // collection
        public int[] intArray;             // array
    }

    /* --------------------------------------------------------------------- *
     *  Stub implementations of library interfaces
     * --------------------------------------------------------------------- */
    /** Minimal {@link ReadOptions} implementation required for the tests. */
    private static class StubReadOptions implements ReadOptions {
        private final Map<Class<?>, Map<String, Injector>> injectorCache = new HashMap<>();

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
        @Override public boolean isClassCoerced(Class<?> clazz) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return c; }
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return true; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) {
            // Cache the map per class for performance (not required for the test but convenient)
            return injectorCache.computeIfAbsent(classToTraverse, cls -> {
                Map<String, Injector> map = new HashMap<>();
                for (Field f : cls.getDeclaredFields()) {
                    f.setAccessible(true);
                    // uniqueFieldName is not used by the test – we simply reuse the field name.
                    map.put(f.getName(), Injector.create(f, f.getName()));
                }
                return map;
            });
        }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** Minimal {@link ReferenceTracker} implementation – a simple map. */
    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) {
            JsonObject o = map.get(id);
            if (o == null) throw new JsonIoException("Reference " + id + " not found");
            return o;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Very small {@link Converter} that only knows how to convert null → primitive defaults. */
    private static class StubConverter implements Converter {
        @Override public <T> T convert(Object source, Class<T> target) {
            if (source == null) {
                // Primitive defaults – only int is used in the tests.
                if (target == int.class) return target.cast(0);
                if (target == long.class) return target.cast(0L);
                if (target == boolean.class) return target.cast(Boolean.FALSE);
                if (target == double.class) return target.cast(0.0d);
            }
            return target.cast(source);
        }

        @Override public boolean isSimpleTypeConversionSupported(Class<?> clazz) {
            // Primitive wrappers and String are considered simple for the test.
            return clazz.isPrimitive() || clazz == String.class || Number.class.isAssignableFrom(clazz);
        }

        @Override public boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target) {
            return isSimpleTypeConversionSupported(source) && isSimpleTypeConversionSupported(target);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Test‑only subclass exposing protected members
     * --------------------------------------------------------------------- */
    private static class TestObjectResolver extends ObjectResolver {
        TestObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        // expose protected methods for direct testing
        @Override public Object readWithFactoryIfExists(Object o, Type inferredType) {
            return super.readWithFactoryIfExists(o, inferredType);
        }

        @Override protected void traverseCollection(JsonObject jsonObj) {
            super.traverseCollection(jsonObj);
        }

        @Override protected void traverseArray(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }

        @Override protected Object resolveArray(Type suggestedType, List<Object> list) {
            return super.resolveArray(suggestedType, list);
        }
    }

    private StubReadOptions readOptions;
    private StubReferenceTracker references;
    private StubConverter converter;
    private TestObjectResolver resolver;

    @Before
    public void setUp() {
        readOptions = new StubReadOptions();
        references = new StubReferenceTracker();
        converter = new StubConverter();
        resolver = new TestObjectResolver(readOptions, references, converter);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for the public method {@link ObjectResolver#traverseFields(JsonObject)}
     * --------------------------------------------------------------------- */
    @Test
    public void testTraverseFields_ignoresAlreadyFinishedObject() {
        JsonObject json = new JsonObject();
        SimpleBean bean = new SimpleBean();
        json.setTarget(bean);
        json.setFinished();                     // mark as finished

        // No exception – method should simply return
        resolver.traverseFields(json);

        // Bean must stay untouched
        assertEquals(0, bean.intValue);
        assertNull(bean.stringValue);
    }

    @Test
    public void testTraverseFields_assignsSimpleFields() {
        // Prepare a JsonObject that contains two entries: intValue and stringValue
        JsonObject json = new JsonObject();
        SimpleBean bean = new SimpleBean();
        json.setTarget(bean);
        json.put("intValue", 42);
        json.put("stringValue", "hello");

        resolver.traverseFields(json);

        assertEquals(42, bean.intValue);
        assertEquals("hello", bean.stringValue);
    }

    @Test
    public void testTraverseFields_usesMissingFieldHandlerWhenNoInjector() {
        // Create a ReadOptions that supplies a MissingFieldHandler
        ReadOptions roWithHandler = new StubReadOptions() {
            @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() {
                return (target, fieldName, value) -> {
                    // store the value in a map for verification
                    ((Map<String, Object>) target).put(fieldName, value);
                };
            }
        };
        resolver = new TestObjectResolver(roWithHandler, references, converter);

        JsonObject json = new JsonObject();
        Map<String, Object> targetMap = new HashMap<>();
        json.setTarget(targetMap);
        json.put("unknownField", "someValue");

        resolver.traverseFields(json);

        assertTrue(targetMap.containsKey("unknownField"));
        assertEquals("someValue", targetMap.get("unknownField"));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for the public method {@link ObjectResolver#assignField(JsonObject,Injector,Object)}
     * --------------------------------------------------------------------- */
    @Test
    public void testAssignField_nullToPrimitiveUsesConverter() throws Exception {
        SimpleBean bean = new SimpleBean();
        JsonObject json = new JsonObject();
        json.setTarget(bean);

        Field f = SimpleBean.class.getField("intValue");
        Injector inj = Injector.create(f, "intValue");

        resolver.assignField(json, inj, null);

        // int primitive defaults to 0 via our StubConverter
        assertEquals(0, bean.intValue);
    }

    @Test
    public void testAssignField_nullToReferenceSetsNull() throws Exception {
        SimpleBean bean = new SimpleBean();
        bean.stringValue = "initial";
        JsonObject json = new JsonObject();
        json.setTarget(bean);

        Field f = SimpleBean.class.getField("stringValue");
        Injector inj = Injector.create(f, "stringValue");

        resolver.assignField(json, inj, null);

        assertNull(bean.stringValue);
    }

    @Test
    public void testAssignField_emptyStringForNonStringBecomesNull() throws Exception {
        SimpleBean bean = new SimpleBean();
        bean.stringValue = "keep";
        JsonObject json = new JsonObject();
        json.setTarget(bean);

        Field f = SimpleBean.class.getField("stringValue");
        Injector inj = Injector.create(f, "stringValue");

        resolver.assignField(json, inj, "   "); // whitespace only

        assertNull(bean.stringValue);
    }

    @Test
    public void testAssignField_directPrimitiveAssignment() throws Exception {
        SimpleBean bean = new SimpleBean();
        JsonObject json = new JsonObject();
        json.setTarget(bean);

        Field f = SimpleBean.class.getField("intValue");
        Injector inj = Injector.create(f, "intValue");

        resolver.assignField(json, inj, 123);

        assertEquals(123, bean.intValue);
    }

    @Test
    public void testAssignField_jsonObjectReferenceResolution() throws Exception {
        // Prepare two JsonObjects: one will be the referenced object.
        SimpleBean target = new SimpleBean();
        JsonObject refObj = new JsonObject();
        refObj.setTarget(target);
        refObj.setReferenceId(1L); // simulate an @ref field

        // Put the reference into the tracker.
        references.put(1L, refObj);

        // The field we are assigning is a SimpleBean reference.
        SimpleBean holder = new SimpleBean();
        JsonObject holderJson = new JsonObject();
        holderJson.setTarget(holder);

        Field f = SimpleBean.class.getField("list"); // use a reference‑type field (List)
        Injector inj = Injector.create(f, "list");

        // RHS is a JsonObject that points to the reference id.
        JsonObject rhs = new JsonObject();
        rhs.setReferenceId(1L);
        rhs.setRawType(SimpleBean.class); // raw type needed by resolver

        resolver.assignField(holderJson, inj, rhs);

        // The field should now hold the target instance.
        assertSame(target, holder.list);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for protected method {@link ObjectResolver#traverseCollection(JsonObject)}
     * --------------------------------------------------------------------- */
    @Test
    public void testTraverseCollection_populatesList() {
        // Build a JsonObject representing a List<String>
        JsonObject json = new JsonObject();
        List<String> target = new ArrayList<>();
        json.setTarget(target);
        json.setType(new ParameterizedType() {
            @Override public Type[] getActualTypeArguments() { return new Type[]{String.class}; }
            @Override public Type getRawType() { return List.class; }
            @Override public Type getOwnerType() { return null; }
        });
        json.setItems(new Object[]{"a", "b", "c"});

        resolver.traverseCollection(json);

        assertEquals(Arrays.asList("a", "b", "c"), target);
    }

    @Test
    public void testTraverseCollection_handlesNullElements() {
        JsonObject json = new JsonObject();
        List<String> target = new ArrayList<>();
        json.setTarget(target);
        json.setType(new ParameterizedType() {
            @Override public Type[] getActualTypeArguments() { return new Type[]{String.class}; }
            @Override public Type getRawType() { return List.class; }
            @Override public Type getOwnerType() { return null; }
        });
        json.setItems(new Object[]{null, "x", null});

        resolver.traverseCollection(json);

        assertEquals(3, target.size());
        assertNull(target.get(0));
        assertEquals("x", target.get(1));
        assertNull(target.get(2));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for protected method {@link ObjectResolver#traverseArray(JsonObject)}
     * --------------------------------------------------------------------- */
    @Test
    public void testTraverseArray_fillsPrimitiveArray() {
        JsonObject json = new JsonObject();
        Integer[] target = new Integer[3];
        json.setTarget(target);
        json.setType(Integer[].class);
        json.setItems(new Object[]{1, 2, 3});

        resolver.traverseArray(json);

        assertArrayEquals(new Integer[]{1, 2, 3}, target);
    }

    @Test
    public void testTraverseArray_emptyStringBecomesNullForNonStringComponent() {
        JsonObject json = new JsonObject();
        Integer[] target = new Integer[2];
        json.setTarget(target);
        json.setType(Integer[].class);
        json.setItems(new Object[]{"   ", 5});

        resolver.traverseArray(json);

        assertNull(target[0]);          // empty string turned into null
        assertEquals(Integer.valueOf(5), target[1]);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for protected method {@link ObjectResolver#readWithFactoryIfExists(Object,Type)}
     * --------------------------------------------------------------------- */
    @Test
    public void testReadWithFactoryIfExists_primitiveConversionViaConverter() {
        // Pass a raw value (String) with an inferred type of Integer.
        Object result = resolver.readWithFactoryIfExists("123", Integer.class);
        // Our StubConverter does not perform string→int conversion, so result should be null.
        assertNull(result);
    }

    @Test
    public void testReadWithFactoryIfExists_nullWithoutJsonObjectReturnsNull() {
        Object result = resolver.readWithFactoryIfExists(null, String.class);
        assertNull(result);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for protected method {@link ObjectResolver#resolveArray(Type,List)}
     * --------------------------------------------------------------------- */
    @Test
    public void testResolveArray_createsObjectArrayWhenNoSuggestedType() {
        List<Object> src = Arrays.asList("x", "y", "z");
        Object result = resolver.resolveArray(null, src);
        assertTrue(result instanceof Object[]);
        assertArrayEquals(new Object[]{"x", "y", "z"}, (Object[]) result);
    }

    @Test
    public void testResolveArray_createsTypedArrayWhenSuggestedTypeIsArray() {
        List<Object> src = Arrays.asList(1, 2, 3);
        Type suggested = Integer[].class;
        Object result = resolver.resolveArray(suggested, src);
        assertTrue(result instanceof Integer[]);
        assertArrayEquals(new Integer[]{1, 2, 3}, (Integer[]) result);
    }

    @Test
    public void testResolveArray_createsCollectionWhenSuggestedTypeIsCollection() {
        List<Object> src = Arrays.asList("a", "b");
        Type suggested = new ParameterizedType() {
            @Override public Type[] getActualTypeArguments() { return new Type[]{String.class}; }
            @Override public Type getRawType() { return ArrayList.class; }
            @Override public Type getOwnerType() { return null; }
        };
        Object result = resolver.resolveArray(suggested, src);
        assertTrue(result instanceof JsonObject);
        JsonObject json = (JsonObject) result;
        assertTrue(json.getTarget() instanceof ArrayList);
        @SuppressWarnings("unchecked")
        List<String> list = (List<String>) json.getTarget();
        assertEquals(Arrays.asList("a", "b"), list);
    }
}
