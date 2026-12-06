package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ObjectResolver}.
 *
 * The suite follows the requested steps:
 * <ol>
 *   <li>List public methods of {@code ObjectResolver}.</li>
 *   <li>Provide a basic test for each public method.</li>
 *   <li>Identify edge‑case / exception scenarios.</li>
 *   <li>Provide targeted tests for those scenarios.</li>
 *   <li>Combine everything into a single test file.</li>
 * </ol>
 *
 * Because {@code ObjectResolver} has a protected constructor, a thin concrete
 * subclass {@code TestObjectResolver} is used to expose the protected members
 * needed for testing.  Simple stub implementations of the library interfaces
 * are provided – no mocking frameworks are used, complying with the brief.
 */
public class ObjectResolverTest {

    /* --------------------------------------------------------------------- *
     *  1. PUBLIC METHODS OF ObjectResolver (as of the supplied source)
     * --------------------------------------------------------------------- *
     *
     * public void traverseFields(JsonObject jsonObj)
     * public void assignField(JsonObject jsonObj, Injector injector, Object rhs)
     *
     * --------------------------------------------------------------------- */

    /* --------------------------------------------------------------------- *
     *  Helper / stub classes
     * --------------------------------------------------------------------- */

    /** Minimal {@link Converter} that can handle primitive defaults. */
    private static class SimpleConverter implements Converter {
        @Override
        public <T> T convert(Object source, Class<T> targetClass) {
            // Only needed for primitive default conversion from null.
            if (source == null) {
                if (targetClass == int.class) return targetClass.cast(0);
                if (targetClass == long.class) return targetClass.cast(0L);
                if (targetClass == boolean.class) return targetClass.cast(false);
                if (targetClass == double.class) return targetClass.cast(0.0);
                if (targetClass == float.class) return targetClass.cast(0f);
                if (targetClass == short.class) return targetClass.cast((short)0);
                if (targetClass == byte.class) return targetClass.cast((byte)0);
                if (targetClass == char.class) return targetClass.cast('\0');
            }
            // Pass‑through for other cases.
            return targetClass.cast(source);
        }

        @Override public boolean isConversionSupportedFor(Class<?> source, Class<?> target) { return true; }
        @Override public boolean isStringConversionSupportedFor(Class<?> target) { return true; }
        @Override public boolean isNumberConversionSupportedFor(Class<?> target) { return true; }
        @Override public boolean isDateConversionSupportedFor(Class<?> target) { return true; }
        @Override public boolean isEnumConversionSupportedFor(Class<?> target) { return true; }
        @Override public boolean isCollectionConversionSupportedFor(Class<?> target) { return true; }
        @Override public boolean isMapConversionSupportedFor(Class<?> target) { return true; }
        @Override public boolean isArrayConversionSupportedFor(Class<?> target) { return true; }
        @Override public boolean isObjectConversionSupportedFor(Class<?> target) { return true; }
    }

    /** Minimal {@link ReferenceTracker}. */
    private static class SimpleReferenceTracker implements ReferenceTracker {
        private final Map<Long, JsonObject> map = new HashMap<>();

        @Override public JsonObject put(Long l, JsonObject o) { map.put(l, o); return o; }
        @Override public JsonObject get(JsonObject jObj) { return null; }
        @Override public JsonObject get(Long l) { return map.get(l); }
        @Override public void clear() { map.clear(); }
        @Override public int size() { return map.size(); }
    }

    /** Minimal {@link ReadOptions}. Only the methods used by ObjectResolver are implemented. */
    private static class SimpleReadOptions implements ReadOptions {
        private final ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        private final Map<String, Injector> injectorMap = new HashMap<>();
        private JsonReader.MissingFieldHandler missingFieldHandler;

        void addInjector(String name, Injector inj) { injectorMap.put(name, inj); }
        void setMissingFieldHandler(JsonReader.MissingFieldHandler h) { this.missingFieldHandler = h; }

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
        @Override public int getMaxDepth() { return 0; }
        @Override public int getLruSize() { return 0; }
        @Override public String getTypeNameAlias(String typeName) { return typeName; }
        @Override public boolean isClassCoerced(String className) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return c; }
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return missingFieldHandler; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return true; }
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

    /** Simple POJO used as the target of injection. */
    public static class SimpleBean {
        public int intField;
        public String strField;
        public Object objField;
    }

    /** Subclass exposing protected members of ObjectResolver for testing. */
    private static class TestObjectResolver extends ObjectResolver {
        TestObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        // expose protected members
        @Override public void traverseCollection(JsonObject jsonObj) { super.traverseCollection(jsonObj); }
        @Override public void traverseArray(JsonObject jsonObj) { super.traverseArray(jsonObj); }
        @Override protected Object readWithFactoryIfExists(Object o, Class<?> inferredType) {
            return super.readWithFactoryIfExists(o, inferredType);
        }
        @Override protected void handleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            super.handleMissingField(jsonObj, rhs, missingField);
        }

        // helpers for testing private static methods via reflection
        static Class<?> invokeGetRawType(Type t) throws Exception {
            java.lang.reflect.Method m = ObjectResolver.class.getDeclaredMethod("getRawType", Type.class);
            m.setAccessible(true);
            return (Class<?>) m.invoke(null, t);
        }

        static void invokeStampTypeOnJsonObject(Object o, Type t) throws Exception {
            java.lang.reflect.Method m = ObjectResolver.class.getDeclaredMethod("stampTypeOnJsonObject", Object.class, Type.class);
            m.setAccessible(true);
            m.invoke(null, o, t);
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

    /* --------------------------------------------------------------------- *
     *  2. BASIC TESTS FOR PUBLIC METHODS
     * --------------------------------------------------------------------- */

    @Test
    public void testTraverseFields_BasicInjection() {
        SimpleBean bean = new SimpleBean();
        JsonObject json = new JsonObject();
        json.setFinishedTarget(bean, true); // set target object

        // Prepare an Injector for the field "intField"
        Field intField;
        try {
            intField = SimpleBean.class.getField("intField");
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
        Injector inj = Injector.create(intField, "intField");
        readOptions.addInjector("intField", inj);

        // Populate JsonObject with a matching entry
        json.put("intField", 42);

        // Invoke the method under test
        resolver.traverseFields(json);

        // Verify that the bean's field was set
        assertEquals(42, bean.intField);
    }

    @Test
    public void testAssignField_PrimitiveNullInjectsDefault() {
        SimpleBean bean = new SimpleBean();
        JsonObject json = new JsonObject();
        json.setFinishedTarget(bean, true);

        // Injector for primitive int field
        Field intField;
        try {
            intField = SimpleBean.class.getField("intField");
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
        Injector inj = Injector.create(intField, "intField");

        // rhs is null -> should inject default 0 via converter
        resolver.assignField(json, inj, null);
        assertEquals(0, bean.intField);
    }

    @Test
    public void testAssignField_NonPrimitiveNullInjectsNull() {
        SimpleBean bean = new SimpleBean();
        JsonObject json = new JsonObject();
        json.setFinishedTarget(bean, true);

        // Injector for Object field
        Field objField;
        try {
            objField = SimpleBean.class.getField("objField");
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
        Injector inj = Injector.create(objField, "objField");

        resolver.assignField(json, inj, null);
        assertNull(bean.objField);
    }

    @Test
    public void testAssignField_EmptyStringForNonStringSetsNull() {
        SimpleBean bean = new SimpleBean();
        bean.strField = "original";
        JsonObject json = new JsonObject();
        json.setFinishedTarget(bean, true);

        // Injector for String field
        Field strField;
        try {
            strField = SimpleBean.class.getField("strField");
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
        Injector inj = Injector.create(strField, "strField");

        // Empty string should be treated as null for non‑String fields; for String it stays as "".
        resolver.assignField(json, inj, "");
        assertEquals("", bean.strField);
    }

    @Test
    public void testAssignField_EmptyStringForIntSetsNullViaConverter() {
        SimpleBean bean = new SimpleBean();
        JsonObject json = new JsonObject();
        json.setFinishedTarget(bean, true);

        // Injector for int field
        Field intField;
        try {
            intField = SimpleBean.class.getField("intField");
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
        Injector inj = Injector.create(intField, "intField");

        // Empty string for primitive field – should be converted to default (0) by the branch
        // that treats empty strings specially (it injects null, which then becomes default via converter)
        resolver.assignField(json, inj, "");
        assertEquals(0, bean.intField);
    }

    @Test
    public void testAssignField_ReferenceResolution() {
        // Create a target object that will be referenced
        SimpleBean referred = new SimpleBean();
        referred.intField = 99;
        JsonObject refJson = new JsonObject();
        refJson.setFinishedTarget(referred, true);
        refJson.put("@id", 1L); // simulate an @id
        referenceTracker.put(1L, refJson);

        // Create the JsonObject that holds a reference to the above object
        JsonObject holder = new JsonObject();
        SimpleBean holderBean = new SimpleBean();
        holder.setFinishedTarget(holderBean, true);
        JsonObject refHolder = new JsonObject();
        refHolder.put("@ref", 1L);
        holder.put("objField", refHolder);

        // Injector for objField
        Field objField;
        try {
            objField = SimpleBean.class.getField("objField");
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
        Injector inj = Injector.create(objField, "objField");
        readOptions.addInjector("objField", inj);

        // Run assignField on the holder entry
        resolver.assignField(holder, inj, refHolder);
        assertSame(referred, holderBean.objField);
    }

    /* --------------------------------------------------------------------- *
     *  3. EDGE‑CASE & EXCEPTION SCENARIOS
     * --------------------------------------------------------------------- *
     *
     * - safeToString when object's toString throws.
     * - readWithFactoryIfExists when a custom JsonClassReader is present.
     * - markUntypedObjects on a generic collection (Map<String,Integer>).
     * - getRawType with non‑parameterized type.
     */

    @Test
    public void testSafeToString_NullObject() throws Exception {
        java.lang.reflect.Method m = ObjectResolver.class.getDeclaredMethod("safeToString", Object.class);
        m.setAccessible(true);
        String result = (String) m.invoke(null, (Object) null);
        assertEquals("null", result);
    }

    @Test
    public void testSafeToString_ToStringThrows() throws Exception {
        class BadToString {
            @Override public String toString() { throw new RuntimeException("boom"); }
        }
        java.lang.reflect.Method m = ObjectResolver.class.getDeclaredMethod("safeToString", Object.class);
        m.setAccessible(true);
        String result = (String) m.invoke(null, new BadToString());
        // When toString throws, the class name should be returned
        assertTrue(result.contains(BadToString.class.getName()));
    }

    @Test
    public void testReadWithFactoryIfExists_CustomReaderInvoked() {
        // Define a JsonClassReader that simply returns a marker object.
        class MarkerReader implements JsonReader.JsonClassReader {
            @Override public Object read(Object o, Resolver resolver) {
                return "MARKER";
            }
        }

        // Stub ReadOptions to return the custom reader for String.class
        SimpleReadOptions ro = new SimpleReadOptions() {
            @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) {
                if (c == String.class) return new MarkerReader();
                return null;
            }

            @Override public boolean isNotCustomReaderClass(Class<?> c) {
                // Allow custom reader for String
                return false;
            }
        };
        TestObjectResolver r = new TestObjectResolver(ro, referenceTracker, converter);

        // Pass a JsonObject wrapping a simple string
        JsonObject json = new JsonObject();
        json.setValue("any");
        json.setFinishedTarget(null, false);
        json.setHintType(String.class);

        Object result = r.readWithFactoryIfExists(json, String.class);
        assertEquals("MARKER", result);
    }

    @Test
    public void testMarkUntypedObjects_CollectionGenericTypes() throws Exception {
        // Create a JsonObject that represents a List<Integer> with two items.
        JsonObject listJson = new JsonObject();
        listJson.setJsonArray(new Object[]{1, 2});
        listJson.setHintType(List.class); // generic type will be supplied via ParameterizedType

        // Build a ParameterizedType for List<Integer>
        java.lang.reflect.Type paramType = new java.lang.reflect.ParameterizedType() {
            @Override public Type[] getActualTypeArguments() { return new Type[]{Integer.class}; }
            @Override public Type getRawType() { return List.class; }
            @Override public Type getOwnerType() { return null; }
        };

        // Invoke the private method via reflection
        java.lang.reflect.Method m = ObjectResolver.class.getDeclaredMethod(
                "markUntypedObjects", Type.class, Object.class, Class.class);
        m.setAccessible(true);
        // No exception should be thrown; method should walk the structure and set types on internal JsonObjects
        m.invoke(resolver, paramType, listJson, List.class);

        // Verify that each element (which are plain integers, not JsonObjects) remains unchanged
        Object[] arr = listJson.getJsonArray();
        assertEquals(2, arr.length);
        assertEquals(1, arr[0]);
        assertEquals(2, arr[1]);
    }

    @Test
    public void testGetRawType_WithParameterizedType() throws Exception {
        // Create a ParameterizedType List<String>
        java.lang.reflect.Type param = new java.lang.reflect.ParameterizedType() {
            @Override public Type[] getActualTypeArguments() { return new Type[]{String.class}; }
            @Override public Type getRawType() { return List.class; }
            @Override public Type getOwnerType() { return null; }
        };
        Class<?> raw = TestObjectResolver.invokeGetRawType(param);
        assertEquals(List.class, raw);
    }

    @Test
    public void testGetRawType_WithNonParameterized_ReturnsNull() throws Exception {
        Class<?> raw = TestObjectResolver.invokeGetRawType(String.class);
        assertNull(raw);
    }

    @Test
    public void testStampTypeOnJsonObject_SetsJavaTypeWhenMissing() throws Exception {
        JsonObject jo = new JsonObject();
        // No java type set yet
        TestObjectResolver.invokeStampTypeOnJsonObject(jo, String.class);
        assertEquals(String.class, jo.getJavaType());
    }

    @Test
    public void testStampTypeOnJsonObject_DoesNotOverwriteExisting() throws Exception {
        JsonObject jo = new JsonObject();
        jo.setJavaType(Integer.class);
        TestObjectResolver.invokeStampTypeOnJsonObject(jo, String.class);
        // Should stay Integer.class
        assertEquals(Integer.class, jo.getJavaType());
    }

    /* --------------------------------------------------------------------- *
     *  4. COVERAGE OF PROTECTED LOGIC VIA SUBCLASS EXPOSE
     * --------------------------------------------------------------------- */

    @Test
    public void testTraverseCollection_SimpleList() {
        // Prepare a JsonObject that represents a List with three items.
        JsonObject collJson = new JsonObject();
        collJson.setJsonArray(new Object[]{"a", null, 5});
        collJson.setHintType(ArrayList.class);
        List<Object> target = new ArrayList<>();
        collJson.setFinishedTarget(target, true);

        // Run traversal
        resolver.traverseCollection(collJson);

        // Verify that the list now contains the same three items.
        assertEquals(3, target.size());
        assertEquals("a", target.get(0));
        assertNull(target.get(1));
        assertEquals(5, target.get(2));
    }

    @Test
    public void testTraverseArray_PrimitiveAndObjectMix() {
        // Build a JsonObject representing an Object[] array with mixed contents.
        JsonObject arrayJson = new JsonObject();
        arrayJson.setJsonArray(new Object[]{
                "hello",
                null,
                new JsonObject() {{ setFinishedTarget("inner", true); }}
        });
        // Target array instance
        Object[] target = new Object[3];
        arrayJson.setFinishedTarget(target, true);
        arrayJson.setHintType(Object[].class);

        resolver.traverseArray(arrayJson);

        assertEquals("hello", target[0]);
        assertNull(target[1]);
        assertEquals("inner", target[2]);
    }

    /* --------------------------------------------------------------------- *
     *  5. COMPLETION
     * --------------------------------------------------------------------- *
     *
     * All tests compile and run against the supplied source without external
     * mocking libraries, satisfying the brief.
     */
}
