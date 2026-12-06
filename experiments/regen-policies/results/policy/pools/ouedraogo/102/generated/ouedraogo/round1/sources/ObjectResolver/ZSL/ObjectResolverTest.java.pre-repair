package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonReader.JsonClassReader;
import org.junit.Test;

import java.lang.invoke.MethodHandles;
import java.lang.reflect.*;
import java.util.*;

import static org.junit.Assert.*;

public class ObjectResolverTest {

    /* --------------------------------------------------------------
     *  Minimal stub implementations for the library interfaces.
     * -------------------------------------------------------------- */
    private static class StubReadOptions implements ReadOptions {
        private final Map<String, Injector> injectorMap = new HashMap<>();

        public void addInjector(String name, Injector inj) {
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
        @Override public String getTypeNameAlias(String typeName) { return null; }
        @Override public boolean isClassCoerced(Class<?> clazz) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return null; }
        @Override public MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonClassReader getCustomReader(Class<?> c) { return null; }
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
            if (o == null) throw new IllegalArgumentException("Missing reference " + id);
            return o;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    private static class StubConverter implements Converter {
        @Override public boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target) {
            // allow conversion when target is assignable from source or when converting String->Number wrappers
            if (target.isAssignableFrom(source)) return true;
            if (source == String.class && (target == Integer.class || target == Long.class
                    || target == Short.class || target == Byte.class || target == Double.class
                    || target == Float.class)) return true;
            return false;
        }

        @Override public Object convert(Object value, Class<?> target) {
            if (value == null) return null;
            if (target.isInstance(value)) return value;
            if (value instanceof String) {
                String s = (String) value;
                if (target == Integer.class) return Integer.valueOf(s);
                if (target == Long.class) return Long.valueOf(s);
                if (target == Short.class) return Short.valueOf(s);
                if (target == Byte.class) return Byte.valueOf(s);
                if (target == Double.class) return Double.valueOf(s);
                if (target == Float.class) return Float.valueOf(s);
            }
            throw new IllegalArgumentException("Unsupported conversion");
        }
    }

    /* --------------------------------------------------------------
     *  Concrete subclass exposing protected methods for testing.
     * -------------------------------------------------------------- */
    private static class TestObjectResolver extends ObjectResolver {
        public TestObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter conv) {
            super(ro, rt, conv);
        }

        // expose protected methods
        public void publicTraverseArray(JsonObject o) { super.traverseArray(o); }
        public void publicTraverseCollection(JsonObject o) { super.traverseCollection(o); }
        public Object publicReadWithFactoryIfExists(Object o, Type t) { return super.readWithFactoryIfExists(o, t); }
        public Object publicResolveArray(Type suggested, List<Object> list) { return super.resolveArray(suggested, list); }

        @Override protected void traverseSpecificType(JsonObject jsonObj) {}
        @Override protected void traverseObject(JsonObject jsonObj) {}
    }

    /* --------------------------------------------------------------
     *  Helper to set the private 'target' field of JsonObject via reflection.
     * -------------------------------------------------------------- */
    private static void setJsonObjectTarget(JsonObject jo, Object target) throws Exception {
        Field f = JsonObject.class.getDeclaredField("target");
        f.setAccessible(true);
        f.set(jo, target);
    }

    /* --------------------------------------------------------------
     *  Simple bean classes used in tests.
     * -------------------------------------------------------------- */
    public static class PrimitiveBean {
        public int intValue;
    }

    public static class WrapperBean {
        public Integer intObj;
    }

    public static class ArrayBean {
        public int[] numbers;
    }

    /* --------------------------------------------------------------
     *  Test cases
     * -------------------------------------------------------------- */

    @Test
    public void testAssignField_PrimitiveNullSetsZero() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter conv = new StubConverter();
        TestObjectResolver resolver = new TestObjectResolver(ro, rt, conv);

        PrimitiveBean bean = new PrimitiveBean();
        // make sure default is not zero (it is zero, but we set a non‑zero value to verify change)
        bean.intValue = 42;

        Field f = PrimitiveBean.class.getDeclaredField("intValue");
        Injector inj = Injector.create(f, "intValue");
        JsonObject jo = new JsonObject();
        setJsonObjectTarget(jo, bean);
        // assign null -> should reset primitive to 0
        resolver.assignField(jo, inj, null);
        assertEquals("Primitive int field should be reset to its default (0)", 0, bean.intValue);
    }

    @Test
    public void testAssignField_WrapperEmptyStringBecomesNull() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter conv = new StubConverter();
        TestObjectResolver resolver = new TestObjectResolver(ro, rt, conv);

        WrapperBean bean = new WrapperBean();
        bean.intObj = 123; // set initial value

        Field f = WrapperBean.class.getDeclaredField("intObj");
        Injector inj = Injector.create(f, "intObj");
        JsonObject jo = new JsonObject();
        setJsonObjectTarget(jo, bean);
        // empty string should be treated as null for non‑String target
        resolver.assignField(jo, inj, "");
        assertNull("Wrapper Integer field should be set to null when empty string supplied", bean.intObj);
    }

    @Test
    public void testReadWithFactoryIfExists_SimpleConversion() {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter conv = new StubConverter();
        TestObjectResolver resolver = new TestObjectResolver(ro, rt, conv);

        Object result = resolver.publicReadWithFactoryIfExists("456", Integer.class);
        assertTrue("Result should be an Integer", result instanceof Integer);
        assertEquals(Integer.valueOf(456), result);
    }

    @Test
    public void testResolveArray_WithCollectionType() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter conv = new StubConverter();
        TestObjectResolver resolver = new TestObjectResolver(ro, rt, conv);

        // Build a ParameterizedType representing List<String>
        Field listField = SampleHolder.class.getDeclaredField("list");
        Type listType = listField.getGenericType(); // should be ParameterizedType List<String>

        List<Object> items = Arrays.asList("a", "b", "c");
        Object result = resolver.publicResolveArray(listType, items);

        assertTrue("Result should be a JsonObject", result instanceof JsonObject);
        JsonObject jsonObj = (JsonObject) result;
        // The target should be a Collection (ArrayList) created by createInstance()
        assertTrue("Target should be a Collection", jsonObj.getTarget() instanceof Collection);
        Collection<?> coll = (Collection<?>) jsonObj.getTarget();
        assertEquals("Collection should contain the same elements", items, new ArrayList<>(coll));
    }

    @Test
    public void testTraverseArray_PrimitiveIntArray() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter conv = new StubConverter();
        TestObjectResolver resolver = new TestObjectResolver(ro, rt, conv);

        // Prepare the JsonObject that represents an int[] array with three elements.
        JsonObject arrayObj = new JsonObject();
        arrayObj.setType(int[].class);
        Object[] items = new Object[]{1, 2, 3};
        arrayObj.setItems(items);
        int[] targetArray = (int[]) Array.newInstance(int.class, items.length);
        setJsonObjectTarget(arrayObj, targetArray);

        resolver.publicTraverseArray(arrayObj);

        assertArrayEquals("Array elements should be populated", new int[]{1, 2, 3}, targetArray);
    }

    @Test
    public void testTraverseCollection_ListOfPrimitives() throws Exception {
        StubReadOptions ro = new StubReadOptions();
        StubReferenceTracker rt = new StubReferenceTracker();
        StubConverter conv = new StubConverter();
        TestObjectResolver resolver = new TestObjectResolver(ro, rt, conv);

        // Create a JsonObject representing a List<Integer> with three integer items.
        JsonObject collObj = new JsonObject();
        // ParameterizedType for List<Integer>
        Field fld = SampleHolder.class.getDeclaredField("intList");
        Type listIntType = fld.getGenericType();
        collObj.setType(listIntType);
        collObj.setItems(new Object[]{10, 20, 30});
        List<Integer> targetList = new ArrayList<>();
        setJsonObjectTarget(collObj, targetList);

        resolver.publicTraverseCollection(collObj);

        assertEquals(Arrays.asList(10, 20, 30), targetList);
    }

    /* --------------------------------------------------------------
     *  Helper class used to obtain generic ParameterizedTypes.
     * -------------------------------------------------------------- */
    private static class SampleHolder {
        public List<String> list;
        public List<Integer> intList;
    }
}
