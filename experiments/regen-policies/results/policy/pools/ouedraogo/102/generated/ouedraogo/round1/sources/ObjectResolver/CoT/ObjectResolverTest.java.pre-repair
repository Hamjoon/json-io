package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

public class ObjectResolverTest {

    /* -------------------------------------------------------------
     *  Helper classes – simple POJOs used in the tests
     * ------------------------------------------------------------- */
    public static class SimpleBean {
        public int intField;
        public String strField;
        public Object[] arrField;
    }

    public static class CustomTarget {
        // marker class – no behaviour needed
    }

    /* -------------------------------------------------------------
     *  Minimal implementations of library interfaces required for
     *  constructing a real ObjectResolver instance.
     * ------------------------------------------------------------- */
    private static class TestReadOptions implements ReadOptions {

        private final Map<String, Injector> injectorCache = new HashMap<>();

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
        @Override public int getMaxDepth() { return 100; }
        @Override public int getLruSize() { return 0; }
        @Override public String getTypeNameAlias(String typeName) { return typeName; }
        @Override public boolean isClassCoerced(Class<?> clazz) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return c; }
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) {
            if (c == CustomTarget.class) {
                return (obj, resolver) -> new CustomTarget();
            }
            return null;
        }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return true; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) {
            // Build a map of field name → Injector for the requested class.
            Map<String, Injector> map = new HashMap<>();
            for (Field f : classToTraverse.getDeclaredFields()) {
                f.setAccessible(true);
                map.put(f.getName(), Injector.create(f, f.getName()));
            }
            return map;
        }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    private static class TestReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) {
            JsonObject obj = map.get(id);
            if (obj == null) throw new JsonIoException("Missing reference " + id);
            return obj;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /* -------------------------------------------------------------
     *  Sub‑class exposing the protected constructor and allowing
     *  direct access to the protected methods for testing.
     * ------------------------------------------------------------- */
    private static class TestObjectResolver extends ObjectResolver {
        public TestObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        // expose protected methods for test readability
        @Override public Object readWithFactoryIfExists(Object o, Type inferredType) {
            return super.readWithFactoryIfExists(o, inferredType);
        }

        @Override protected Object resolveArray(Type suggestedType, List<Object> list) {
            return super.resolveArray(suggestedType, list);
        }
    }

    private TestObjectResolver newResolver() {
        return new TestObjectResolver(new TestReadOptions(),
                new TestReferenceTracker(),
                new Converter());
    }

    /* -------------------------------------------------------------
     *  1. assignField – null RHS on a primitive field
     * ------------------------------------------------------------- */
    @Test
    public void testAssignField_nullToPrimitive_setsZero() throws Exception {
        SimpleBean bean = new SimpleBean();
        bean.intField = 42; // non‑default value to prove it gets cleared

        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(bean);

        Field field = SimpleBean.class.getDeclaredField("intField");
        Injector inj = Injector.create(field, "intField");

        TestObjectResolver resolver = newResolver();
        resolver.assignField(jsonObj, inj, null);

        assertEquals("Primitive int field should be reset to 0 when RHS is null",
                0, bean.intField);
    }

    /* -------------------------------------------------------------
     *  2. assignField – null RHS on an Object field
     * ------------------------------------------------------------- */
    @Test
    public void testAssignField_nullToObject_setsNull() throws Exception {
        SimpleBean bean = new SimpleBean();
        bean.strField = "initial";

        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(bean);

        Field field = SimpleBean.class.getDeclaredField("strField");
        Injector inj = Injector.create(field, "strField");

        TestObjectResolver resolver = newResolver();
        resolver.assignField(jsonObj, inj, null);

        assertNull("Object field should be set to null when RHS is null", bean.strField);
    }

    /* -------------------------------------------------------------
     *  3. assignField – array RHS should be wrapped and injected
     * ------------------------------------------------------------- */
    @Test
    public void testAssignField_arrayIsWrappedAndInjected() throws Exception {
        SimpleBean bean = new SimpleBean();

        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(bean);

        Field field = SimpleBean.class.getDeclaredField("arrField");
        Injector inj = Injector.create(field, "arrField");

        String[] source = new String[] { "a", "b" };

        TestObjectResolver resolver = newResolver();
        resolver.assignField(jsonObj, inj, source);

        assertNotNull("Injected array field must not be null", bean.arrField);
        assertTrue("Injected array field must be an array", bean.arrField.getClass().isArray());
        assertEquals("Array length must match source", source.length, bean.arrField.length);
        assertArrayEquals("Array contents must be preserved", source, bean.arrField);
    }

    /* -------------------------------------------------------------
     *  4. readWithFactoryIfExists – custom JsonClassReader is used
     * ------------------------------------------------------------- */
    @Test
    public void testReadWithFactoryIfExists_usesCustomReader() {
        TestObjectResolver resolver = newResolver();

        JsonObject jsonObj = new JsonObject();
        jsonObj.setValue("ignored"); // value is irrelevant for the custom reader
        jsonObj.setType(CustomTarget.class);

        Object result = resolver.readWithFactoryIfExists(jsonObj, CustomTarget.class);
        assertNotNull("Custom reader should produce a non‑null result", result);
        assertTrue("Result must be an instance of CustomTarget", result instanceof CustomTarget);
    }

    /* -------------------------------------------------------------
     *  5. traverseArray – empty string converted to null for non‑String type
     * ------------------------------------------------------------- */
    @Test
    public void testTraverseArray_EmptyStringBecomesNull() {
        TestObjectResolver resolver = newResolver();

        // Target array of Integer (non‑String)
        Integer[] target = new Integer[2];
        JsonObject arrObj = new JsonObject();
        arrObj.setTarget(target);
        arrObj.setItems(new Object[] { "", 123 });
        arrObj.setType(Integer[].class);

        resolver.traverseArray(arrObj);

        assertNull("Empty string should be converted to null for Integer[]", target[0]);
        assertEquals("Second element should retain its value", Integer.valueOf(123), target[1]);
    }

    /* -------------------------------------------------------------
     *  6. resolveArray – creates a JsonObject wrapping an array
     * ------------------------------------------------------------- */
    @Test
    public void testResolveArrayCreatesArrayJsonObject() {
        TestObjectResolver resolver = newResolver();

        List<Object> list = Arrays.asList("x", "y", "z");
        Object result = resolver.resolveArray(String[].class, list);

        assertTrue("Result of resolveArray must be a JsonObject", result instanceof JsonObject);
        JsonObject json = (JsonObject) result;

        // The target should be a String[]
        Object target = json.getTarget();
        assertTrue("Target inside JsonObject must be a String[]", target instanceof String[]);
        String[] arr = (String[]) target;
        assertArrayEquals("Array contents must match the supplied list", new String[] {"x","y","z"}, arr);
    }

    /* -------------------------------------------------------------
     *  7. traverseCollection – simple List of primitives
     * ------------------------------------------------------------- */
    @Test
    public void testTraverseCollection_PrimitiveList() {
        TestObjectResolver resolver = newResolver();

        List<Integer> targetList = new ArrayList<>();
        JsonObject collObj = new JsonObject();
        collObj.setTarget(targetList);
        collObj.setItems(new Object[] { 1, 2, 3 });
        // Simulate a generic type List<Integer>
        collObj.setType(new ParameterizedType() {
            @Override public Type[] getActualTypeArguments() { return new Type[] { Integer.class }; }
            @Override public Type getRawType() { return List.class; }
            @Override public Type getOwnerType() { return null; }
        });

        // The method is protected – we can call it via reflection
        try {
            java.lang.reflect.Method m = ObjectResolver.class.getDeclaredMethod("traverseCollection", JsonObject.class);
            m.setAccessible(true);
            m.invoke(resolver, collObj);
        } catch (Exception e) {
            fail("Reflection invocation of traverseCollection failed: " + e);
        }

        assertEquals("List should contain three elements", 3, targetList.size());
        assertEquals(Integer.valueOf(1), targetList.get(0));
        assertEquals(Integer.valueOf(2), targetList.get(1));
        assertEquals(Integer.valueOf(3), targetList.get(2));
    }
}
