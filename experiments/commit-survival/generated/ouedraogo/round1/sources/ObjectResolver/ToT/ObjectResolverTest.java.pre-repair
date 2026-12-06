package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class ObjectResolverTest {

    /** -----------------------------------------------------------------------
     *  Simple stub implementations of library interfaces required to construct
     *  an ObjectResolver instance.  They provide just enough behaviour for the
     *  unit‑tests –‑ no external library code is used.
     *  -----------------------------------------------------------------------
     */
    static class SimpleConverter implements Converter {
        @Override
        public Object convert(Object value, Class<?> to) {
            // Very simple conversion –‑ for primitives use wrapper defaults,
            // otherwise just return the value (or null for null input).
            if (value == null) {
                if (to.isPrimitive()) {
                    if (to == boolean.class) return false;
                    if (to == byte.class) return (byte)0;
                    if (to == short.class) return (short)0;
                    if (to == int.class) return 0;
                    if (to == long.class) return 0L;
                    if (to == float.class) return 0f;
                    if (to == double.class) return 0d;
                    if (to == char.class) return '\0';
                }
                return null;
            }
            // If the target type is a primitive wrapper, try a cast.
            if (to.isInstance(value) || to.isPrimitive()) {
                return value;
            }
            // fallback –‑ return the original value.
            return value;
        }

        @Override
        public boolean isConversionSupportedFor(Class<?> from, Class<?> to) {
            // Very permissive for the tests.
            return true;
        }
    }

    static class SimpleReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override
        public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }

        @Override
        public JsonObject get(JsonObject jObj) { return null; }

        @Override
        public JsonObject get(Long jObj) { return map.get(jObj); }

        @Override
        public void clear() { map.clear(); }

        @Override
        public int size() { return map.size(); }
    }

    static class SimpleReadOptions implements ReadOptions {
        private final ClassLoader classLoader = SimpleReadOptions.class.getClassLoader();
        private final Map<String, Injector> injectorMap = new HashMap<>();
        private final Map<Class<?>, JsonReader.JsonClassReader> customReaders = new HashMap<>();

        void addInjector(String name, Injector injector) { injectorMap.put(name, injector); }

        void addCustomReader(Class<?> type, JsonReader.JsonClassReader reader) {
            customReaders.put(type, reader);
        }

        @Override public boolean isFloatingPointDouble() { return false; }
        @Override public boolean isFloatingPointBigDecimal() { return false; }
        @Override public boolean isFloatingPointBoth() { return false; }
        @Override public boolean isIntegerTypeLong() { return false; }
        @Override public boolean isIntegerTypeBigInteger() { return false; }
        @Override public boolean isIntegerTypeBoth() { return false; }
        @Override public boolean isAllowNanAndInfinity() { return false; }
        @Override public ClassLoader getClassLoader() { return classLoader; }
        @Override public boolean isFailOnUnknownType() { return false; }
        @Override public Class<?> getUnknownTypeClass() { return null; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getMaxDepth() { return 100; }
        @Override public int getLruSize() { return 0; }
        @Override public String getTypeNameAlias(String typeName) { return null; }
        @Override public boolean isClassCoerced(String className) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return c; }
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return customReaders.containsKey(clazz); }
        @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return customReaders.get(c); }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return true; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return injectorMap; }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** -----------------------------------------------------------------------
     *  Helper class used for field‑injection tests.
     *  -----------------------------------------------------------------------
     */
    public static class SimpleBean {
        public int intValue;
        public String text;
        public Integer boxedInt;
        public List<String> list;
        public SimpleBean self; // for reference tests
    }

    /** -----------------------------------------------------------------------
     *  Subclass that exposes protected members of ObjectResolver for testing.
     *  -----------------------------------------------------------------------
     */
    static class TestableObjectResolver extends ObjectResolver {

        TestableObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        // expose protected methods
        @Override
        public void traverseCollection(JsonObject jsonObj) {
            super.traverseCollection(jsonObj);
        }

        @Override
        public void traverseArray(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> inferredType) {
            return super.readWithFactoryIfExists(o, inferredType);
        }

        // expose the private static safeToString via reflection in the test
    }

    private SimpleReadOptions readOptions;
    private SimpleReferenceTracker referenceTracker;
    private SimpleConverter converter;
    private TestableObjectResolver resolver;

    @Before
    public void setUp() throws Exception {
        readOptions = new SimpleReadOptions();
        referenceTracker = new SimpleReferenceTracker();
        converter = new SimpleConverter();
        resolver = new TestableObjectResolver(readOptions, referenceTracker, converter);
    }

    /** -----------------------------------------------------------------------
     *  Test that traverseFields correctly injects primitive, boxed and String
     *  fields using the Injector map supplied by ReadOptions.
     *  -----------------------------------------------------------------------
     */
    @Test
    public void testTraverseFieldsAssignsAllSupportedTypes() throws Exception {
        SimpleBean bean = new SimpleBean();

        // Build injector map for SimpleBean
        for (Field f : SimpleBean.class.getDeclaredFields()) {
            f.setAccessible(true);
            Injector inj = Injector.create(f, f.getName());
            readOptions.addInjector(f.getName(), inj);
        }

        // Build JsonObject representing the bean
        JsonObject json = new JsonObject();
        json.setTarget(bean);
        json.put("intValue", 42);
        json.put("text", "hello");
        json.put("boxedInt", 7);
        // invoke the method under test
        resolver.traverseFields(json);

        assertEquals(42, bean.intValue);
        assertEquals("hello", bean.text);
        assertEquals(Integer.valueOf(7), bean.boxedInt);
    }

    /** -----------------------------------------------------------------------
     *  Assign a null value to a primitive field –‑ the resolver must inject the
     *  primitive’s default (zero/false) rather than throwing an exception.
     *  -----------------------------------------------------------------------
     */
    @Test
    public void testAssignFieldNullToPrimitive() throws Exception {
        SimpleBean bean = new SimpleBean();
        bean.intValue = 99; // set a non‑default first

        Field f = SimpleBean.class.getDeclaredField("intValue");
        Injector inj = Injector.create(f, f.getName());

        JsonObject json = new JsonObject();
        json.setTarget(bean);
        // null RHS should reset primitive to default (0)
        resolver.assignField(json, inj, null);

        assertEquals(0, bean.intValue);
    }

    /** -----------------------------------------------------------------------
     *  When a non‑String field receives an empty String, the resolver must treat it
     *  as a null assignment (per the implementation).
     *  -----------------------------------------------------------------------
     */
    @Test
    public void testAssignFieldEmptyStringToNonStringField() throws Exception {
        SimpleBean bean = new SimpleBean();

        Field f = SimpleBean.class.getDeclaredField("boxedInt");
        Injector inj = Injector.create(f, f.getName());

        JsonObject json = new JsonObject();
        json.setTarget(bean);
        resolver.assignField(json, inj, "   "); // empty/blank string

        assertNull(bean.boxedInt);
    }

    /** -----------------------------------------------------------------------
     *  Verify that handleMissingField stores information in the internal
     *  missingFields collection when the MissingFieldHandler is null.
     *  -----------------------------------------------------------------------
     */
    @Test
    public void testHandleMissingFieldStoresEntry() throws Exception {
        // expose the protected method via reflection
        java.lang.reflect.Method mh = ObjectResolver.class.getDeclaredMethod(
                "handleMissingField", JsonObject.class, Object.class, String.class);
        mh.setAccessible(true);

        SimpleBean bean = new SimpleBean();
        JsonObject json = new JsonObject();
        json.setTarget(bean);
        // simulate a missing field called "unknown" with value 123
        mh.invoke(resolver, json, 123, "unknown");

        // Access the private 'missingFields' list from Resolver
        java.lang.reflect.Field missingFld = Resolver.class.getDeclaredField("missingFields");
        missingFld.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<?> list = (List<?>) missingFld.get(resolver);
        assertEquals(1, list.size());

        // verify that the stored Missingfields object contains the right data
        java.lang.reflect.Field targetFld = list.get(0).getClass().getDeclaredField("target");
        java.lang.reflect.Field nameFld = list.get(0).getClass().getDeclaredField("missingField");
        java.lang.reflect.Field valueFld = list.get(0).getClass().getDeclaredField("value");
        targetFld.setAccessible(true);
        nameFld.setAccessible(true);
        valueFld.setAccessible(true);
        assertSame(bean, targetFld.get(list.get(0)));
        assertEquals("unknown", nameFld.get(list.get(0)));
        assertEquals(123, valueFld.get(list.get(0)));
    }

    /** -----------------------------------------------------------------------
     *  Test traversal of a Collection that contains enum values.
     *  -----------------------------------------------------------------------
     */
    enum Color { RED, GREEN, BLUE }

    @Test
    public void testTraverseCollectionWithEnumValues() throws Exception {
        // Prepare a collection field
        class EnumHolder {
            public EnumSet<Color> colors = EnumSet.noneOf(Color.class);
        }
        EnumHolder holder = new EnumHolder();

        // Build injector map for the field
        Field f = EnumHolder.class.getDeclaredField("colors");
        Injector inj = Injector.create(f, f.getName());
        readOptions.addInjector("colors", inj);

        // Build JsonObject representing the collection with @enum metadata
        JsonObject json = new JsonObject();
        json.setTarget(holder);
        JsonObject collObj = new JsonObject();
        collObj.put("@enum", Color.class.getName());
        collObj.setJsonArray(new Object[]{"RED", "GREEN"});
        json.put("colors", collObj);

        resolver.traverseFields(json);

        assertTrue(holder.colors.contains(Color.RED));
        assertTrue(holder.colors.contains(Color.GREEN));
        assertEquals(2, holder.colors.size());
    }

    /** -----------------------------------------------------------------------
     *  Verify array traversal works for primitive wrappers and nested JsonObjects.
     *  -----------------------------------------------------------------------
     */
    @Test
    public void testTraverseArrayWithMixedElements() throws Exception {
        // target array: Object[] where first element is Integer, second is SimpleBean
        JsonObject root = new JsonObject();
        Object[] array = new Object[2];
        root.setTarget(array);
        root.setHintType(Object[].class);
        root.setJsonArray(new Object[]{
                5,
                // JsonObject representing a SimpleBean instance
                createSimpleBeanJsonObject("inner")
        });
        root.setLength(2); // length needed for traverseArray

        resolver.traverseArray(root);

        assertEquals(Integer.valueOf(5), array[0]);
        assertNotNull(array[1]);
        SimpleBean innerBean = (SimpleBean) array[1];
        assertEquals("inner", innerBean.text);
    }

    private JsonObject createSimpleBeanJsonObject(String textValue) throws Exception {
        SimpleBean bean = new SimpleBean();
        bean.text = textValue;
        JsonObject j = new JsonObject();
        j.setTarget(bean);
        // No @type needed –‑ field type will be inferred from target
        return j;
    }

    /** -----------------------------------------------------------------------
     *  Custom JsonClassReader test –‑ ensure readWithFactoryIfExists delegates to the
     *  reader when a custom reader is registered.
     *  -----------------------------------------------------------------------
     */
    @Test
    public void testReadWithFactoryCustomReader() throws Exception {
        class CustomObj {
            public String value;
        }
        class CustomReader implements JsonReader.JsonClassReader {
            @Override
            public Object read(Object o, Resolver resolver) {
                CustomObj co = new CustomObj();
                co.value = "fromReader";
                return co;
            }
        }

        // Register the custom reader for CustomObj
        readOptions.addCustomReader(CustomObj.class, new CustomReader());

        // Create a JsonObject that would trigger the custom reader
        JsonObject json = new JsonObject();
        json.setJavaType(CustomObj.class);
        json.setValue(null); // value not used by our reader

        Object result = resolver.readWithFactoryIfExists(json, CustomObj.class);
        assertNotNull(result);
        assertTrue(result instanceof CustomObj);
        assertEquals("fromReader", ((CustomObj) result).value);
    }

    /** -----------------------------------------------------------------------
     *  safeToString should never throw –‑ when toString throws, it must return the
     *  class name.
     *  -----------------------------------------------------------------------
     */
    @Test
    public void testSafeToStringHandlesException() throws Exception {
        // Access private static method via reflection
        java.lang.reflect.Method m = ObjectResolver.class.getDeclaredMethod("safeToString", Object.class);
        m.setAccessible(true);

        Object bad = new Object() {
            @Override
            public String toString() {
                throw new RuntimeException("boom");
            }
        };
        String result = (String) m.invoke(null, bad);
        assertEquals(bad.getClass().toString(), result);
    }

    /** -----------------------------------------------------------------------
     *  Verify that markUntypedObjects correctly stamps @type on a nested JsonObject
     *  when generic type information is present.
     *  -----------------------------------------------------------------------
     */
    @Test
    public void testMarkUntypedObjectsStampsType() throws Exception {
        // Create a generic List<String> JsonObject without type on inner element
        List<String> list = new ArrayList<>();
        list.add("hello");
        JsonObject inner = new JsonObject();
        inner.put("0", "hello"); // simulate array element
        JsonObject outer = new JsonObject();
        outer.setJsonArray(new Object[]{inner});
        outer.setHintType(List.class);

        // Prepare a ParameterizedType for List<String>
        java.lang.reflect.Type paramType = new java.lang.reflect.ParameterizedType() {
            @Override public Type[] getActualTypeArguments() { return new Type[]{String.class}; }
            @Override public Type getRawType() { return List.class; }
            @Override public Type getOwnerType() { return null; }
        };

        // invoke private method
        java.lang.reflect.Method markMethod = ObjectResolver.class.getDeclaredMethod(
                "markUntypedObjects", Type.class, Object.class, Class.class);
        markMethod.setAccessible(true);
        markMethod.invoke(resolver, paramType, outer, List.class);

        // After stamping, the inner JsonObject should have its java type set to String.class
        JsonObject stamped = (JsonObject) ((Object[]) outer.getJsonArray())[0];
        assertEquals(String.class, stamped.getJavaType());
    }
}
