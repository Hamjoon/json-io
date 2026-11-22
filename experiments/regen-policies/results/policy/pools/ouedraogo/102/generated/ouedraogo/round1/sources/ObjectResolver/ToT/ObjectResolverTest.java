package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonReader.JsonClassReader;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.*;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ObjectResolver}.
 *
 * The test suite follows the “three experts” narrative by providing one
 * focused test per public or protected method of {@code ObjectResolver}.
 * Helper classes (SimpleReadOptions, SimpleReferenceTracker,
 * SimpleConverter, ParameterizedTypeImpl, TestObjectResolver) are defined
 * inside the test file so that no external library implementations are
 * required – we construct real objects instead of mocking library interfaces.
 */
public class ObjectResolverTest {

    /** Simple POJO used for field injection tests. */
    public static class SampleBean {
        public int intField;
        public String stringField;
        public SampleBean nested;
        public List<String> listField;
    }

    /** Minimal {@link ReadOptions} implementation used by the tests. */
    private static class SimpleReadOptions implements ReadOptions {
        private final Map<Class<?>, Map<String, Injector>> injectorMap = new HashMap<>();
        private final Map<Class<?>, ClassFactory> factories = new HashMap<>();
        private final Map<Class<?>, JsonClassReader> readers = new HashMap<>();
        private MissingFieldHandler missingFieldHandler = null;

        void addInjector(Class<?> clazz, Injector injector) {
            injectorMap.computeIfAbsent(clazz, c -> new HashMap<>())
                       .put(injector.getName(), injector);
        }

        void setFactory(Class<?> clazz, ClassFactory factory) {
            factories.put(clazz, factory);
        }

        void setReader(Class<?> clazz, JsonClassReader reader) {
            readers.put(clazz, reader);
        }

        void setMissingFieldHandler(MissingFieldHandler handler) {
            this.missingFieldHandler = handler;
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
        @Override public boolean isClassCoerced(Class<?> clazz) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return c; }
        @Override public MissingFieldHandler getMissingFieldHandler() { return missingFieldHandler; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public ClassFactory getClassFactory(Class<?> c) { return factories.get(c); }
        @Override public JsonClassReader getCustomReader(Class<?> c) { return readers.get(c); }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return true; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) {
            return injectorMap.getOrDefault(classToTraverse, Collections.emptyMap());
        }
        @Override public void clearCaches() {}
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return null; }
        @Override public Object getCustomOption(String key) { return null; }
    }

    /** Minimal {@link ReferenceTracker} implementation used by the tests. */
    private static class SimpleReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { return map.put(l, o); }
        @Override public JsonObject get(Long id) { return map.get(id); }
        @Override public JsonObject getOrThrow(Long id) {
            JsonObject obj = map.get(id);
            if (obj == null) throw new IllegalArgumentException("Missing reference " + id);
            return obj;
        }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Minimal {@link Converter} implementation used by the tests. */
    private static class SimpleConverter implements Converter {
        @Override public <T> T convert(Object source, Class<T> targetClass) {
            if (source == null) {
                // Primitive defaults
                if (targetClass == int.class) return (T) Integer.valueOf(0);
                if (targetClass == long.class) return (T) Long.valueOf(0L);
                if (targetClass == boolean.class) return (T) Boolean.FALSE;
                if (targetClass == double.class) return (T) Double.valueOf(0.0);
                return null;
            }
            // simple direct cast for test purposes
            return targetClass.cast(source);
        }

        @Override public boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target) {
            // accept everything for the test, except arrays (handled elsewhere)
            return !target.isArray();
        }
    }

    /** Simple {@link ParameterizedType} implementation for test purposes. */
    private static class ParameterizedTypeImpl implements ParameterizedType {
        private final Type raw;
        private final Type[] args;
        private final Type owner;

        ParameterizedTypeImpl(Type raw, Type[] args) {
            this.raw = raw;
            this.args = args.clone();
            this.owner = null;
        }

        @Override public Type[] getActualTypeArguments() { return args.clone(); }
        @Override public Type getRawType() { return raw; }
        @Override public Type getOwnerType() { return owner; }

        @Override public boolean equals(Object o) {
            if (!(o instanceof ParameterizedType)) return false;
            ParameterizedType that = (ParameterizedType) o;
            return Objects.equals(getRawType(), that.getRawType())
                    && Arrays.equals(getActualTypeArguments(), that.getActualTypeArguments())
                    && Objects.equals(getOwnerType(), that.getOwnerType());
        }

        @Override public int hashCode() {
            return Arrays.hashCode(getActualTypeArguments())
                    ^ Objects.hashCode(getRawType())
                    ^ Objects.hashCode(getOwnerType());
        }

        @Override public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append(((Class<?>) raw).getName());
            if (args.length > 0) {
                sb.append("<");
                for (int i = 0; i < args.length; i++) {
                    if (i > 0) sb.append(", ");
                    sb.append(args[i].getTypeName());
                }
                sb.append(">");
            }
            return sb.toString();
        }
    }

    /** Subclass exposing protected members for testing. */
    private static class TestObjectResolver extends ObjectResolver {
        TestObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        // expose the protected methods we need to call directly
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
        @Override protected Object resolveArray(Type suggestedType, List<Object> list) {
            return super.resolveArray(suggestedType, list);
        }
    }

    private SimpleReadOptions readOptions;
    private SimpleReferenceTracker referenceTracker;
    private SimpleConverter converter;
    private TestObjectResolver resolver;

    @Before
    public void setUp() {
        readOptions = new SimpleReadOptions();
        referenceTracker = new SimpleReferenceTracker();
        converter = new SimpleConverter();
        resolver = new TestObjectResolver(readOptions, referenceTracker, converter);
    }

    /** Helper to create an {@link Injector} for a given field name. */
    private Injector makeInjector(Class<?> beanClass, String fieldName) throws NoSuchFieldException {
        Field field = beanClass.getDeclaredField(fieldName);
        field.setAccessible(true);
        return Injector.create(field, fieldName);
    }

    /** 1️⃣ Test {@link ObjectResolver#traverseFields(JsonObject)} – normal field injection. */
    @Test
    public void testTraverseFieldsNormalInjection() throws Exception {
        // Prepare bean and its JsonObject representation
        SampleBean bean = new SampleBean();
        JsonObject json = new JsonObject();
        json.setTarget(bean);
        json.put("intField", 42);
        json.put("stringField", "hello");

        // Register injectors
        readOptions.addInjector(SampleBean.class, makeInjector(SampleBean.class, "intField"));
        readOptions.addInjector(SampleBean.class, makeInjector(SampleBean.class, "stringField"));

        resolver.traverseFields(json);

        assertEquals(42, bean.intField);
        assertEquals("hello", bean.stringField);
    }

    /** 2️⃣ Test {@link ObjectResolver#assignField(JsonObject, Injector, Object)} – null primitive handling. */
    @Test
    public void testAssignFieldNullPrimitive() throws Exception {
        SampleBean bean = new SampleBean();
        bean.intField = 99; // set a non‑default value first
        JsonObject json = new JsonObject();
        json.setTarget(bean);

        Injector intInjector = makeInjector(SampleBean.class, "intField");
        // rhs is null – should become 0 for primitive int
        resolver.assignField(json, intInjector, null);
        assertEquals(0, bean.intField);
    }

    /** 3️⃣ Test {@link ObjectResolver#assignField(JsonObject, Injector, Object)} – JsonObject reference handling. */
    @Test
    public void testAssignFieldReference() throws Exception {
        // Create the referenced object
        SampleBean targetRef = new SampleBean();
        targetRef.intField = 7;
        JsonObject refJson = new JsonObject();
        refJson.setTarget(targetRef);
        refJson.put("@ref", 123L); // simulate @ref entry
        refJson.setReferenceId(123L);
        referenceTracker.put(123L, refJson);

        // Create the holder object
        SampleBean holder = new SampleBean();
        JsonObject holderJson = new JsonObject();
        holderJson.setTarget(holder);
        holderJson.put("nested", refJson); // nested field points to a reference

        // Register injector for nested field
        readOptions.addInjector(SampleBean.class, makeInjector(SampleBean.class, "nested"));

        resolver.traverseFields(holderJson);
        assertNotNull(holder.nested);
        assertEquals(7, holder.nested.intField);
    }

    /** 4️⃣ Test {@link ObjectResolver#handleMissingField(JsonObject, Object, String)} – storing a missing field. */
    @Test
    public void testHandleMissingFieldStoresValue() throws Exception {
        // Provide a MissingFieldHandler that just records calls
        final List<String> called = new ArrayList<>();
        readOptions.setMissingFieldHandler((target, fieldName, value) -> called.add(fieldName + "=" + value));

        SampleBean bean = new SampleBean();
        JsonObject json = new JsonObject();
        json.setTarget(bean);
        // Simulate a missing field "unknown" with a simple value
        resolver.handleMissingField(json, "someValue", "unknown");
        // The handler should have been called once
        assertEquals(1, called.size());
        assertEquals("unknown=someValue", called.get(0));
    }

    /** 5️⃣ Test {@link ObjectResolver#traverseCollection(JsonObject)} – simple List<String> collection. */
    @Test
    public void testTraverseCollectionSimpleList() throws Exception {
        // Build a JsonObject that wraps a List
        List<String> list = new ArrayList<>();
        JsonObject collJson = new JsonObject();
        collJson.setTarget(list);
        collJson.setItems(new Object[]{"a", "b", "c"});

        // Parameterized type List<String>
        ParameterizedTypeImpl pType = new ParameterizedTypeImpl(List.class,
                new Type[]{String.class});
        collJson.setType(pType);

        resolver.traverseCollection(collJson);
        assertEquals(Arrays.asList("a", "b", "c"), list);
    }

    /** 6️⃣ Test {@link ObjectResolver#traverseArray(JsonObject)} – primitive int[] array handling. */
    @Test
    public void testTraverseArrayPrimitiveInt() throws Exception {
        int[] intArray = new int[3];
        JsonObject arrayJson = new JsonObject();
        arrayJson.setTarget(intArray);
        arrayJson.setItems(new Object[]{1, 2, 3});
        // type is int[]
        arrayJson.setType(int[].class);

        resolver.traverseArray(arrayJson);
        assertArrayEquals(new int[]{1, 2, 3}, intArray);
    }

    /** 7️⃣ Test {@link ObjectResolver#readWithFactoryIfExists(Object, Type)} – custom class factory path. */
    @Test
    public void testReadWithFactoryIfExistsUsesClassFactory() throws Exception {
        // Dummy class for factory creation
        class FactoryCreated { public String hello = "world"; }

        // Register a ClassFactory that creates a FactoryCreated instance
        readOptions.setFactory(FactoryCreated.class, (json, resolver) -> new FactoryCreated());

        // Create a JsonObject with explicit type but no target yet
        JsonObject json = new JsonObject();
        json.setType(FactoryCreated.class);
        json.setValue(null); // no value, will rely on factory

        Object result = resolver.readWithFactoryIfExists(json, FactoryCreated.class);
        assertNotNull(result);
        assertTrue(result instanceof FactoryCreated);
        assertEquals("world", ((FactoryCreated) result).hello);
    }

    /** 8️⃣ Test {@link ObjectResolver#readWithFactoryIfExists(Object, Type)} – custom reader path. */
    @Test
    public void testReadWithFactoryIfExistsUsesCustomReader() throws Exception {
        class CustomRead { public int value; }

        // Custom reader that creates CustomRead and sets value = 55
        JsonClassReader reader = (obj, r) -> {
            CustomRead cr = new CustomRead();
            cr.value = 55;
            return cr;
        };
        readOptions.setReader(CustomRead.class, reader);

        JsonObject json = new JsonObject();
        json.setType(CustomRead.class);
        json.setValue(null);

        Object result = resolver.readWithFactoryIfExists(json, CustomRead.class);
        assertNotNull(result);
        assertTrue(result instanceof CustomRead);
        assertEquals(55, ((CustomRead) result).value);
    }

    /** 9️⃣ Test {@link ObjectResolver#resolveArray(Type, List)} – generic List<String> conversion. */
    @Test
    public void testResolveArrayCreatesJsonObjectForList() {
        ParameterizedTypeImpl pType = new ParameterizedTypeImpl(List.class,
                new Type[]{String.class});
        List<Object> items = Arrays.asList("x", "y", "z");
        Object result = resolver.resolveArray(pType, items);
        assertTrue(result instanceof JsonObject);
        JsonObject json = (JsonObject) result;
        assertEquals(pType, json.getType());
        assertTrue(json.getTarget() instanceof List);
        List<?> targetList = (List<?>) json.getTarget();
        assertEquals(items, targetList);
    }

    /** 1️⃣0️⃣ Test {@link ObjectResolver#markUntypedObjects(Type, JsonObject)} indirectly via assignField.
     *  Ensure that a nested generic Map gets its leaf types stamped when the field type is a ParameterizedType.
     */
    @Test
    public void testMarkUntypedObjectsStampsNestedTypes() throws Exception {
        // Bean with a generic Map field
        class MapBean {
            public Map<String, Integer> mapField;
        }
        MapBean bean = new MapBean();
        JsonObject beanJson = new JsonObject();
        beanJson.setTarget(bean);

        // Prepare a JsonObject representing the map with missing leaf types
        JsonObject mapJson = new JsonObject();
        mapJson.put("key1", 10);
        mapJson.put("key2", 20);
        // No @type on leaf values

        // Set map field entry in beanJson
        beanJson.put("mapField", mapJson);

        // Register injector for mapField
        Injector mapInjector = Injector.create(MapBean.class.getDeclaredField("mapField"), "mapField");
        readOptions.addInjector(MapBean.class, mapInjector);

        // Define field type ParameterizedType<Map<String,Integer>>
        ParameterizedTypeImpl mapFieldType = new ParameterizedTypeImpl(Map.class,
                new Type[]{String.class, Integer.class});
        // Simulate that the field type will be used inside assignField
        // (assignField extracts the generic type from the injector)
        // We'll cheat by setting the field's generic type via reflection (not needed – injector already returns it)

        // Run traversal
        resolver.traverseFields(beanJson);

        // After traversal, the map should be instantiated and contain Integer values
        assertNotNull(bean.mapField);
        assertEquals(Integer.valueOf(10), bean.mapField.get("key1"));
        assertEquals(Integer.valueOf(20), bean.mapField.get("key2"));
    }
}
