package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

public class ObjectResolverTest {

    /* --------------------------------------------------------------
     *  Helper POJOs used in the tests
     * -------------------------------------------------------------- */
    public static class SimpleBean {
        public String name;
        public int count;
        public Integer wrapper;
        public NestedBean nested;
        public List<String> list;
    }

    public static class NestedBean {
        public String data;
    }

    public static class GenericHolder {
        public List<String> strings;
    }

    /* --------------------------------------------------------------
     *  Stub implementations of the library interfaces required by
     *  ObjectResolver.  They provide the minimal behaviour needed for
     *  the unit‑tests – no external libraries or reflection tricks.
     * -------------------------------------------------------------- */
    private static class StubReadOptions implements ReadOptions {
        private final Map<String, Injector> injectorMap;

        StubReadOptions(Class<?> targetClass) {
            this.injectorMap = buildInjectorMap(targetClass);
        }

        private Map<String, Injector> buildInjectorMap(Class<?> targetClass) {
            Map<String, Injector> map = new HashMap<>();
            for (Field f : targetClass.getDeclaredFields()) {
                map.put(f.getName(), Injector.create(f, f.getName()));
            }
            return map;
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
        @Override public String getTypeNameAlias(String typeName) { return null; }
        @Override public boolean isClassCoerced(Class<?> clazz) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return null; }
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return true; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return injectorMap; }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    private static class StubReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) {
            JsonObject o = map.get(id);
            if (o == null) throw new RuntimeException("Missing reference " + id);
            return o;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    private static class StubConverter implements Converter {
        @Override public Object convert(Object src, Class<?> target) {
            if (src == null) {
                // Primitive defaults – enough for the tests.
                if (target.isPrimitive()) {
                    if (target == boolean.class) return false;
                    if (target == byte.class)    return (byte)0;
                    if (target == short.class)   return (short)0;
                    if (target == int.class)    return 0;
                    if (target == long.class)   return 0L;
                    if (target == float.class)  return 0f;
                    if (target == double.class) return 0d;
                    if (target == char.class)   return '\0';
                }
                return null;
            }
            return src;
        }

        @Override public boolean isSimpleTypeConversionSupported(Class<?> clazz) { return true; }
        @Override public boolean isSimpleTypeConversionSupported(Class<?> src, Class<?> tgt) { return true; }
    }

    /* --------------------------------------------------------------
     *  Concrete subclass exposing protected members for testing.
     * -------------------------------------------------------------- */
    private static class TestResolver extends ObjectResolver {
        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        // expose protected methods as public for the test suite
        @Override public void traverseFields(JsonObject jsonObj) { super.traverseFields(jsonObj); }
        @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            super.assignField(jsonObj, injector, rhs);
        }
        @Override protected void handleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            super.handleMissingField(jsonObj, rhs, missingField);
        }
        @Override protected void traverseCollection(JsonObject jsonObj) { super.traverseCollection(jsonObj); }
        @Override protected void traverseArray(JsonObject jsonObj) { super.traverseArray(jsonObj); }
        @Override protected Object readWithFactoryIfExists(Object o, Type inferredType) {
            return super.readWithFactoryIfExists(o, inferredType);
        }
    }

    /* --------------------------------------------------------------
     *  Test Cases
     * -------------------------------------------------------------- */

    @Test
    public void testAssignField_PrimitiveAndWrapper() {
        SimpleBean bean = new SimpleBean();
        JsonObject root = new JsonObject();
        root.setTarget(bean);

        StubReadOptions ro = new StubReadOptions(SimpleBean.class);
        TestResolver resolver = new TestResolver(ro, new StubReferenceTracker(), new StubConverter());

        // int primitive field – assign null should become 0 (default)
        Injector countInjector = ro.getDeepInjectorMap(SimpleBean.class).get("count");
        resolver.assignField(root, countInjector, null);
        assertEquals(0, bean.count);

        // Integer wrapper – assign null should stay null
        Injector wrapperInjector = ro.getDeepInjectorMap(SimpleBean.class).get("wrapper");
        resolver.assignField(root, wrapperInjector, null);
        assertNull(bean.wrapper);
    }

    @Test
    public void testAssignField_StringAndEmptyStringHandling() {
        SimpleBean bean = new SimpleBean();
        JsonObject root = new JsonObject();
        root.setTarget(bean);

        StubReadOptions ro = new StubReadOptions(SimpleBean.class);
        TestResolver resolver = new TestResolver(ro, new StubReferenceTracker(), new StubConverter());

        // normal string
        Injector nameInjector = ro.getDeepInjectorMap(SimpleBean.class).get("name");
        resolver.assignField(root, nameInjector, "John");
        assertEquals("John", bean.name);

        // empty string should become null (non‑String target)
        Injector wrapperInjector = ro.getDeepInjectorMap(SimpleBean.class).get("wrapper");
        resolver.assignField(root, wrapperInjector, "   ");
        assertNull(bean.wrapper);
    }

    @Test
    public void testAssignField_NestedJsonObject() {
        SimpleBean bean = new SimpleBean();
        JsonObject root = new JsonObject();
        root.setTarget(bean);

        // Build a nested JsonObject representing NestedBean
        NestedBean nested = new NestedBean();
        JsonObject nestedObj = new JsonObject();
        nestedObj.setTarget(nested);
        nestedObj.put("data", "inner");

        StubReadOptions ro = new StubReadOptions(SimpleBean.class);
        TestResolver resolver = new TestResolver(ro, new StubReferenceTracker(), new StubConverter());

        Injector nestedInjector = ro.getDeepInjectorMap(SimpleBean.class).get("nested");
        resolver.assignField(root, nestedInjector, nestedObj);

        assertNotNull(bean.nested);
        assertEquals("inner", bean.nested.data);
    }

    @Test
    public void testTraverseFields_PopulatesAllFields() {
        SimpleBean bean = new SimpleBean();
        JsonObject root = new JsonObject();
        root.setTarget(bean);
        root.put("name", "Alice");
        root.put("count", 7);
        root.put("wrapper", 42);
        root.put("list", new ArrayList<>(Arrays.asList("x", "y")));

        StubReadOptions ro = new StubReadOptions(SimpleBean.class);
        TestResolver resolver = new TestResolver(ro, new StubReferenceTracker(), new StubConverter());

        resolver.traverseFields(root);

        assertEquals("Alice", bean.name);
        assertEquals(7, bean.count);
        assertEquals(Integer.valueOf(42), bean.wrapper);
        assertEquals(Arrays.asList("x", "y"), bean.list);
    }

    @Test
    public void testTraverseCollection_WithParameterizedType() {
        // Prepare a JsonObject that represents a List<String>
        GenericHolder holder = new GenericHolder();
        JsonObject collectionObj = new JsonObject();
        collectionObj.setTarget(new ArrayList<>());
        collectionObj.setItems(new Object[]{"one", "two", "three"});

        // Obtain the ParameterizedType List<String> from the field declaration
        try {
            Field f = GenericHolder.class.getDeclaredField("strings");
            Type genericType = f.getGenericType(); // should be ParameterizedType
            collectionObj.setType(genericType);
        } catch (NoSuchFieldException e) {
            fail("Failed to reflect ParameterizedType");
        }

        StubReadOptions ro = new StubReadOptions(GenericHolder.class);
        TestResolver resolver = new TestResolver(ro, new StubReferenceTracker(), new StubConverter());

        resolver.traverseCollection(collectionObj);

        @SuppressWarnings("unchecked")
        List<String> result = (List<String>) collectionObj.getTarget();
        assertEquals(3, result.size());
        assertEquals("one", result.get(0));
        assertEquals("two", result.get(1));
        assertEquals("three", result.get(2));
    }

    @Test
    public void testTraverseArray_PrimitiveAndObjectElements() {
        // Create a simple Integer[] array and wrap it in a JsonObject
        Integer[] intArray = new Integer[3];
        JsonObject arrayObj = new JsonObject();
        arrayObj.setTarget(intArray);
        arrayObj.setItems(new Object[]{10, null, 30});
        arrayObj.setType(intArray.getClass()); // type = Integer[]

        StubReadOptions ro = new StubReadOptions(Object.class); // no special injector needed
        TestResolver resolver = new TestResolver(ro, new StubReferenceTracker(), new StubConverter());

        resolver.traverseArray(arrayObj);

        assertEquals(Integer.valueOf(10), intArray[0]);
        assertNull(intArray[1]);
        assertEquals(Integer.valueOf(30), intArray[2]);
    }

    @Test
    public void testReadWithFactoryIfExists_NoFactoryReturnsNull() {
        StubReadOptions ro = new StubReadOptions(Object.class);
        TestResolver resolver = new TestResolver(ro, new StubReferenceTracker(), new StubConverter());

        // Simple value – no factory, should return null
        Object result = resolver.readWithFactoryIfExists("plain", String.class);
        assertNull(result);
    }

    @Test
    public void testHandleMissingField_StoresNullWhenUnsupported() {
        SimpleBean bean = new SimpleBean();
        JsonObject root = new JsonObject();
        root.setTarget(bean);

        // No missing field handler – the method should simply store the field without throwing.
        StubReadOptions ro = new StubReadOptions(SimpleBean.class);
        TestResolver resolver = new TestResolver(ro, new StubReferenceTracker(), new StubConverter());

        // Invoke the protected method via the subclass exposure
        resolver.handleMissingField(root, "unmappable", "unknownField");

        // The missing field list is private – we verify that the normal bean state is unchanged.
        assertNull(bean.name);
        assertEquals(0, bean.count);
    }
}
