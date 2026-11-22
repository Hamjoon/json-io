package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ObjectResolverTest {

    /** Simple bean used for injection tests **/
    public static class TestBean {
        public int intField;
        public String strField;
        public double doubleField;
    }

    /** Subclass that makes the protected constructor and methods accessible for testing **/
    private static class TestObjectResolver extends ObjectResolver {
        TestObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        // expose protected methods for direct testing
        @Override
        public Object readWithFactoryIfExists(Object o, Type inferredType) {
            return super.readWithFactoryIfExists(o, inferredType);
        }

        @Override
        public void traverseCollection(JsonObject jsonObj) {
            super.traverseCollection(jsonObj);
        }

        @Override
        public void traverseArray(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }

        @Override
        public Object resolveArray(Type suggestedType, List<Object> list) {
            return super.resolveArray(suggestedType, list);
        }
    }

    private ReadOptions mockReadOptions;
    private ReferenceTracker mockReferenceTracker;
    private Converter mockConverter;
    private TestObjectResolver resolver;

    @Before
    public void setUp() {
        mockReadOptions = Mockito.mock(ReadOptions.class);
        mockReferenceTracker = Mockito.mock(ReferenceTracker.class);
        mockConverter = Mockito.mock(Converter.class);
        resolver = new TestObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    /*** --------------------------------------------------------------------
     *  Tests for assignField(...)
     *  ----------------------------------------------------------------- ***/

    @Test
    public void testAssignField_PrimitiveNullUsesConverter() throws Exception {
        // Arrange
        TestBean bean = new TestBean();
        JsonObject jsonObj = new JsonObject();
        // use reflection to set the private target field inside JsonObject
        java.lang.reflect.Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(jsonObj, bean);

        Field intFld = TestBean.class.getField("intField");
        Injector injector = Injector.create(intFld, "intField");
        // mock ReadOptions to return injector map containing our field
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("intField", injector);
        Mockito.when(mockReadOptions.getDeepInjectorMap(TestBean.class)).thenReturn(injectorMap);
        // mock converter to return default int value when converting null -> int
        Mockito.when(mockConverter.convert(Mockito.isNull(), int.class)).thenReturn(0);

        // Act
        resolver.assignField(jsonObj, injector, null);

        // Assert
        assertEquals(0, bean.intField);
        Mockito.verify(mockConverter).convert(Mockito.isNull(), int.class);
    }

    @Test
    public void testAssignField_NonPrimitiveNullInjectsNull() throws Exception {
        // Arrange
        TestBean bean = new TestBean();
        bean.strField = "initial";
        JsonObject jsonObj = new JsonObject();
        java.lang.reflect.Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(jsonObj, bean);

        Field strFld = TestBean.class.getField("strField");
        Injector injector = Injector.create(strFld, "strField");
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("strField", injector);
        Mockito.when(mockReadOptions.getDeepInjectorMap(TestBean.class)).thenReturn(injectorMap);

        // Act
        resolver.assignField(jsonObj, injector, null);

        // Assert
        assertNull(bean.strField);
    }

    @Test
    public void testAssignField_EmptyStringForNonStringInjectsNull() throws Exception {
        // Arrange
        TestBean bean = new TestBean();
        bean.intField = 42;
        JsonObject jsonObj = new JsonObject();
        java.lang.reflect.Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(jsonObj, bean);

        Field intFld = TestBean.class.getField("intField");
        Injector injector = Injector.create(intFld, "intField");
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("intField", injector);
        Mockito.when(mockReadOptions.getDeepInjectorMap(TestBean.class)).thenReturn(injectorMap);

        // Act
        resolver.assignField(jsonObj, injector, "   "); // empty after trim

        // Assert: empty string for primitive should be treated as null -> zero
        assertEquals(0, bean.intField);
    }

    @Test
    public void testAssignField_DirectValueInjection() throws Exception {
        // Arrange
        TestBean bean = new TestBean();
        JsonObject jsonObj = new JsonObject();
        java.lang.reflect.Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(jsonObj, bean);

        Field strFld = TestBean.class.getField("strField");
        Injector injector = Injector.create(strFld, "strField");
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("strField", injector);
        Mockito.when(mockReadOptions.getDeepInjectorMap(TestBean.class)).thenReturn(injectorMap);

        // Act
        resolver.assignField(jsonObj, injector, "hello world");

        // Assert
        assertEquals("hello world", bean.strField);
    }

    /*** --------------------------------------------------------------------
     *  Tests for readWithFactoryIfExists(...)
     *  ----------------------------------------------------------------- ***/

    @Test
    public void testReadWithFactoryIfExists_NullInferredAndNonJsonObjectReturnsNull() {
        // Arrange
        String primitive = "some string";

        // Act
        Object result = resolver.readWithFactoryIfExists(primitive, null);

        // Assert
        assertNull(result);
    }

    @Test
    public void testReadWithFactoryIfExists_CustomReaderIsInvoked() {
        // Arrange
        JsonObject jsonObj = new JsonObject();
        // we need to set a raw type on the JsonObject so that resolver can find a custom reader
        // use reflection to set the private 'rawType' field (the library uses getRawType())
        try {
            java.lang.reflect.Field rawTypeField = JsonObject.class.getDeclaredField("rawType");
            rawTypeField.setAccessible(true);
            rawTypeField.set(jsonObj, String.class);
        } catch (Exception e) {
            fail("Failed to set raw type via reflection: " + e);
        }

        // mock ReadOptions to return a custom JsonClassReader for String.class
        JsonReader.JsonClassReader mockReader = Mockito.mock(JsonReader.JsonClassReader.class);
        Mockito.when(mockReadOptions.getCustomReader(String.class)).thenReturn(mockReader);
        // mock the reader to return a transformed object
        Mockito.when(mockReader.read(Mockito.any(), Mockito.eq(resolver))).thenReturn("converted");

        // Act
        Object result = resolver.readWithFactoryIfExists(jsonObj, String.class);

        // Assert
        assertEquals("converted", result);
        Mockito.verify(mockReader).read(jsonObj, resolver);
    }

    @Test
    public void testReadWithFactoryIfExists_ReferenceJsonObjectReturnsNull() {
        // Arrange
        JsonObject refObj = new JsonObject();
        // set reference flag via reflection (private boolean 'reference')
        try {
            java.lang.reflect.Field refField = JsonObject.class.getDeclaredField("reference");
            refField.setAccessible(true);
            refField.set(refObj, Boolean.TRUE);
        } catch (Exception e) {
            fail("Failed to set reference flag: " + e);
        }

        // Act
        Object result = resolver.readWithFactoryIfExists(refObj, String.class);

        // Assert
        assertNull(result);
    }

    /*** --------------------------------------------------------------------
     *  Tests for traverseCollection(...)
     *  ----------------------------------------------------------------- ***/

    @Test
    public void testTraverseCollection_NullItemsHandledGracefully() {
        // Arrange
        JsonObject jsonArray = new JsonObject();
        // set items to null
        jsonArray.setItems(null);
        // set target to a concrete collection (ArrayList)
        List<String> targetList = new ArrayList<>();
        try {
            java.lang.reflect.Field targetField = JsonObject.class.getDeclaredField("target");
            targetField.setAccessible(true);
            targetField.set(jsonArray, targetList);
        } catch (Exception e) {
            fail("Failed to set target: " + e);
        }

        // Act
        resolver.traverseCollection(jsonArray);

        // Assert: collection should stay empty, no exception thrown
        assertTrue(targetList.isEmpty());
    }

    @Test
    public void testTraverseCollection_SimpleElementsAdded() {
        // Arrange
        JsonObject jsonArray = new JsonObject();
        jsonArray.setItems(new Object[]{"a", "b", "c"});
        List<String> targetList = new ArrayList<>();
        try {
            java.lang.reflect.Field targetField = JsonObject.class.getDeclaredField("target");
            targetField.setAccessible(true);
            targetField.set(jsonArray, targetList);
        } catch (Exception e) {
            fail("Failed to set target: " + e);
        }

        // Act
        resolver.traverseCollection(jsonArray);

        // Assert
        assertThat(targetList, contains("a", "b", "c"));
    }

    /*** --------------------------------------------------------------------
     *  Tests for traverseArray(...)
     *  ----------------------------------------------------------------- ***/

    @Test
    public void testTraverseArray_PrimitiveArrayAssignment() {
        // Arrange
        int[] intArray = new int[3];
        JsonObject jsonArray = new JsonObject();
        jsonArray.setItems(new Object[]{1, 2, 3});
        // set type to int[]
        try {
            java.lang.reflect.Field rawTypeField = JsonObject.class.getDeclaredField("rawType");
            rawTypeField.setAccessible(true);
            rawTypeField.set(jsonArray, int[].class);
            java.lang.reflect.Field targetField = JsonObject.class.getDeclaredField("target");
            targetField.setAccessible(true);
            targetField.set(jsonArray, intArray);
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }

        // Act
        resolver.traverseArray(jsonArray);

        // Assert
        assertArrayEquals(new int[]{1, 2, 3}, intArray);
    }

    @Test
    public void testTraverseArray_NullElementsHandled() {
        // Arrange
        String[] strArray = new String[3];
        JsonObject jsonArray = new JsonObject();
        jsonArray.setItems(new Object[]{"x", null, "z"});
        try {
            java.lang.reflect.Field rawTypeField = JsonObject.class.getDeclaredField("rawType");
            rawTypeField.setAccessible(true);
            rawTypeField.set(jsonArray, String[].class);
            java.lang.reflect.Field targetField = JsonObject.class.getDeclaredField("target");
            targetField.setAccessible(true);
            targetField.set(jsonArray, strArray);
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }

        // Act
        resolver.traverseArray(jsonArray);

        // Assert
        assertArrayEquals(new String[]{"x", null, "z"}, strArray);
    }

    /*** --------------------------------------------------------------------
     *  Tests for resolveArray(...)
     *  ----------------------------------------------------------------- ***/

    @Test
    public void testResolveArray_WithSuggestedArrayTypeCreatesArray() {
        // Arrange
        List<Object> list = Arrays.asList("a", "b", "c");
        Type suggested = String[].class;

        // Act
        Object result = resolver.resolveArray(suggested, list);

        // Assert
        assertTrue(result instanceof JsonObject);
        JsonObject jsonObj = (JsonObject) result;
        assertEquals(String[].class, jsonObj.getRawType());
        assertArrayEquals(new String[]{"a", "b", "c"}, (Object[]) jsonObj.getTarget());
    }

    @Test
    public void testResolveArray_WithSuggestedCollectionCreatesCollection() {
        // Arrange
        List<Object> list = Arrays.asList(1, 2, 3);
        Type suggested = ArrayList.class; // raw collection type

        // Act
        Object result = resolver.resolveArray(suggested, list);

        // Assert
        assertTrue(result instanceof JsonObject);
        JsonObject jsonObj = (JsonObject) result;
        // target should be an instance of ArrayList
        assertTrue(jsonObj.getTarget() instanceof ArrayList);
        @SuppressWarnings("unchecked")
        List<Integer> targetList = (List<Integer>) jsonObj.getTarget();
        assertThat(targetList, contains(1, 2, 3));
    }

    @Test
    public void testResolveArray_NullSuggestedTypeReturnsObjectArray() {
        // Arrange
        List<Object> list = Arrays.asList(10, 20);

        // Act
        Object result = resolver.resolveArray(null, list);

        // Assert
        assertTrue(result instanceof JsonObject);
        JsonObject jsonObj = (JsonObject) result;
        assertTrue(jsonObj.getTarget() instanceof Object[]);
        assertArrayEquals(new Object[]{10, 20}, (Object[]) jsonObj.getTarget());
    }
}
