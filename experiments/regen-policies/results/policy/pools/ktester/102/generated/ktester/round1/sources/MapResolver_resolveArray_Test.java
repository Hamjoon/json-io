package com.cedarsoftware.io;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.TypeUtilities;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class MapResolver_resolveArray_Test {

    // ------------------------------------------------------------------------
    private static ReadOptions readOptions;

    private static ReferenceTracker referenceTracker;

    private static Converter converter;

    private MapResolver resolver;

    // ------------------------------------------------------------------------
    static class TestMapResolver extends MapResolver {

        TestMapResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }
    }

    /**
     * Dummy class used only to expose generic Types via reflection.
     */
    private static class DummyTypes {

        List<String> listString;

        Set<Integer> setInteger;

        List<Object> listObject;
    }

    /**
     * Dummy generic class used only to obtain a TypeVariable instance.
     */
    private static class DummyGeneric<T> {
    }

    @BeforeAll
    static void setupBeforeAll() {
        // static (shared) mocks – they are immutable for the whole suite
        readOptions = mock(ReadOptions.class);
        referenceTracker = mock(ReferenceTracker.class);
        converter = mock(Converter.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh resolver for each test
        resolver = new TestMapResolver(readOptions, referenceTracker, converter);
    }

    @AfterAll
    static void teardownAfterAll() {
        // release static mocks (optional, helps GC in long test runs)
        readOptions = null;
        referenceTracker = null;
        converter = null;
    }

    /**
     * Returns the generic {@link Type} of the supplied field name from the DummyTypes class.
     */
    private static Type getGenericFieldType(String fieldName) throws NoSuchFieldException {
        return DummyTypes.class.getDeclaredField(fieldName).getGenericType();
    }

    // ------------------------------------------------------------------------
    private static Stream<Arguments> nullOrObjectProvider() {
        return Stream.of(Arguments.of(null, Arrays.asList("a", "b", "c")), Arguments.of(Object.class, Arrays.asList(1, 2, 3)));
    }

    @Test
    void resolveArray_nullSuggestedType_returnsPlainObjectArray() {
        List<Object> list = Arrays.asList("a", "b", "c");
        Object result = resolver.resolveArray(null, list);
        assertTrue(result instanceof Object[], "Result should be a plain Object[]");
        assertArrayEquals(list.toArray(), (Object[]) result);
    }

    @Test
    void resolveArray_objectSuggestedType_returnsPlainObjectArray() {
        List<Object> list = Arrays.asList("x", 2, false);
        // raw type = Object
        Type suggested = Object.class;
        Object result = resolver.resolveArray(suggested, list);
        assertTrue(result instanceof Object[], "Result should be a plain Object[] when type is Object");
        assertArrayEquals(list.toArray(), (Object[]) result);
    }

    @Test
    void resolveArray_collectionSuggestedType_returnsJsonObjectWithCollectionTarget() {
        List<Object> list = Arrays.asList("one", "two");
        // Use a concrete collection type – ArrayList
        Type suggested = ArrayList.class;
        Object result = resolver.resolveArray(suggested, list);
        assertTrue(result instanceof JsonObject, "Result must be a JsonObject for collection types");
        JsonObject json = (JsonObject) result;
        // Verify the type stored in the JsonObject matches the suggested type
        assertEquals(suggested, json.getType(), "JsonObject type should be the suggested collection type");
        // Target must be a Collection instance (created via createInstance)
        assertTrue(json.getTarget() instanceof Collection, "Target should be a Collection");
        Collection<?> targetColl = (Collection<?>) json.getTarget();
        // The collection should contain the same elements as the original list
        assertEquals(list, new ArrayList<>(targetColl), "Target collection should contain the list items");
        // Items array stored in the JsonObject must match the original list
        assertArrayEquals(list.toArray(), json.getItems(), "Items stored in JsonObject must match the source list");
    }

    @Test
    void resolveArray_arraySuggestedType_returnsJsonObjectWithArrayTarget() {
        List<Object> list = Arrays.asList("alpha", "beta");
        // Use a concrete array type – String[]
        Type suggested = String[].class;
        Object result = resolver.resolveArray(suggested, list);
        assertTrue(result instanceof JsonObject, "Result must be a JsonObject for array types");
        JsonObject json = (JsonObject) result;
        assertEquals(suggested, json.getType(), "JsonObject type should be the suggested array type");
        // Target must be an array of the correct component type and length
        Object target = json.getTarget();
        assertTrue(target.getClass().isArray(), "Target should be an array");
        assertEquals(String.class, target.getClass().getComponentType(), "Array component type should match the suggested array component type");
        assertEquals(list.size(), java.lang.reflect.Array.getLength(target), "Array length should match the list size");
        // Verify the content of the created array matches the list
        Object[] targetArray = (Object[]) target;
        assertArrayEquals(list.toArray(), targetArray, "Array content should match the source list");
        // Items array stored in the JsonObject must match the original list
        assertArrayEquals(list.toArray(), json.getItems(), "Items stored in JsonObject must match the source list");
    }

    // ------------------------------------------------------------------------
    @Test
    void resolveArray_stringArraySuggestedType_returnsJsonObjectWithStringArrayTarget() {
        List<Object> list = Arrays.asList("x", "y");
        Type suggested = String[].class;
        Object result = resolver.resolveArray(suggested, list);
        assertTrue(result instanceof JsonObject, "Result must be a JsonObject for array types");
        JsonObject json = (JsonObject) result;
        assertEquals(suggested, json.getType(), "JsonObject type should be the suggested array type");
        Object target = json.getTarget();
        assertTrue(target.getClass().isArray(), "Target should be an array");
        assertEquals(String[].class, target.getClass().getComponentType(), "Array component type should be String[] (resulting in String[][])");
        assertEquals(list.size(), Array.getLength(target), "Array length should match list size");
        // The created array is a two‑dimensional array; its first dimension holds String[] elements.
        // Since we only allocate the outer array, its elements are null – we only verify length.
        assertArrayEquals(list.toArray(), json.getItems(), "Items stored in JsonObject must match the source list");
    }

    @Test
    void resolveArray_intPrimitiveArraySuggestedType_returnsJsonObjectWithIntArrayTarget() {
        List<Object> list = Arrays.asList(1, 2, 3);
        Type suggested = int[].class;
        Object result = resolver.resolveArray(suggested, list);
        assertTrue(result instanceof JsonObject, "Result must be a JsonObject for primitive array types");
        JsonObject json = (JsonObject) result;
        assertEquals(suggested, json.getType(), "JsonObject type should be the suggested int[] type");
        Object target = json.getTarget();
        assertTrue(target.getClass().isArray(), "Target should be an array");
        assertEquals(int[].class, target.getClass().getComponentType(), "Array component type should be int[] (resulting in int[][])");
        assertEquals(list.size(), Array.getLength(target), "Array length should match list size");
        assertArrayEquals(list.toArray(), json.getItems(), "Items stored in JsonObject must match the source list");
    }

    // ------------------------------------------------------------------------
    @Test
    void resolveArray_genericListSuggestedType_returnsJsonObjectWithArrayListTarget() throws Exception {
        List<Object> list = Arrays.asList("a", "b");
        // List<String>
        Type suggested = getGenericFieldType("listString");
        Object result = resolver.resolveArray(suggested, list);
        assertTrue(result instanceof JsonObject, "Result must be a JsonObject for collection types");
        JsonObject json = (JsonObject) result;
        assertEquals(suggested, json.getType(), "JsonObject type should be the generic List<String> type");
        assertTrue(json.getTarget() instanceof Collection, "Target should be a Collection");
        Collection<?> targetColl = (Collection<?>) json.getTarget();
        assertEquals(ArrayList.class, targetColl.getClass(), "Concrete collection created via createInstance should be an ArrayList");
        assertEquals(list, new ArrayList<>(targetColl), "Target collection should contain the list items");
        assertArrayEquals(list.toArray(), json.getItems(), "Items stored in JsonObject must match the source list");
    }

    @Test
    void resolveArray_genericSetSuggestedType_returnsJsonObjectWithHashSetTarget() throws Exception {
        List<Object> list = Arrays.asList(1, 2, 3);
        // Set<Integer>
        Type suggested = getGenericFieldType("setInteger");
        Object result = resolver.resolveArray(suggested, list);
        assertTrue(result instanceof JsonObject, "Result must be a JsonObject for collection types");
        JsonObject json = (JsonObject) result;
        assertEquals(suggested, json.getType(), "JsonObject type should be the generic Set<Integer> type");
        assertTrue(json.getTarget() instanceof Set, "Target should be a Set");
        Set<?> targetSet = (Set<?>) json.getTarget();
        assertEquals(HashSet.class, targetSet.getClass(), "Concrete collection created via createInstance should be a HashSet");
        assertEquals(new HashSet<>(list), targetSet, "Target set should contain the list items");
        assertArrayEquals(list.toArray(), json.getItems(), "Items stored in JsonObject must match the source list");
    }

    @Test
    void resolveArray_concreteArrayListSuggestedType_returnsJsonObjectWithArrayListTarget() {
        List<Object> list = Arrays.asList("one", "two");
        Type suggested = ArrayList.class;
        Object result = resolver.resolveArray(suggested, list);
        assertTrue(result instanceof JsonObject, "Result must be a JsonObject for concrete collection types");
        JsonObject json = (JsonObject) result;
        assertEquals(suggested, json.getType(), "JsonObject type should be the concrete ArrayList type");
        assertTrue(json.getTarget() instanceof ArrayList, "Target should be an ArrayList");
        assertEquals(list, json.getTarget(), "Target collection should contain the list items");
        assertArrayEquals(list.toArray(), json.getItems(), "Items stored in JsonObject must match the source list");
    }

    @Test
    void resolveArray_emptyArrayListSuggestedType_returnsJsonObjectWithEmptyArrayList() {
        List<Object> list = Collections.emptyList();
        Type suggested = ArrayList.class;
        Object result = resolver.resolveArray(suggested, list);
        assertTrue(result instanceof JsonObject, "Result must be a JsonObject for concrete collection types");
        JsonObject json = (JsonObject) result;
        assertEquals(suggested, json.getType(), "JsonObject type should be the concrete ArrayList type");
        assertTrue(json.getTarget() instanceof ArrayList, "Target should be an ArrayList");
        assertTrue(((ArrayList<?>) json.getTarget()).isEmpty(), "Target collection should be empty");
        assertEquals(0, json.getItems().length, "Items array should be empty");
    }

    // ------------------------------------------------------------------------
    @Test
    void resolveArray_nonCollectionNonArraySuggestedType_returnsJsonObjectWithArrayTarget() {
        List<Object> list = Arrays.asList("2023-01-01", "2023-12-31");
        Type suggested = Date.class;
        Object result = resolver.resolveArray(suggested, list);
        assertTrue(result instanceof JsonObject, "Result must be a JsonObject for non‑collection, non‑array types");
        JsonObject json = (JsonObject) result;
        assertEquals(suggested, json.getType(), "JsonObject type should be the suggested Date type");
        Object target = json.getTarget();
        assertTrue(target.getClass().isArray(), "Target should be an array");
        assertEquals(Date.class, target.getClass().getComponentType(), "Array component type should be Date");
        assertEquals(list.size(), Array.getLength(target), "Array length should match list size");
        assertArrayEquals(list.toArray(), json.getItems(), "Items stored in JsonObject must match the source list");
    }

    // ------------------------------------------------------------------------
    @Test
    void resolveArray_emptyStringArraySuggestedType_returnsJsonObjectWithEmptyArrayTarget() {
        List<Object> list = Collections.emptyList();
        Type suggested = String[].class;
        Object result = resolver.resolveArray(suggested, list);
        assertTrue(result instanceof JsonObject, "Result must be a JsonObject for array types");
        JsonObject json = (JsonObject) result;
        assertEquals(suggested, json.getType(), "JsonObject type should be the suggested String[] type");
        Object target = json.getTarget();
        assertTrue(target.getClass().isArray(), "Target should be an array");
        assertEquals(String[].class, target.getClass().getComponentType(), "Component type should be String[] (i.e., String[][])");
        assertEquals(0, Array.getLength(target), "Array length should be zero for empty list");
        assertEquals(0, json.getItems().length, "Items array should be empty");
    }

    @Test
    void resolveArray_emptyLinkedListSuggestedType_returnsJsonObjectWithEmptyLinkedList() {
        List<Object> list = Collections.emptyList();
        Type suggested = LinkedList.class;
        Object result = resolver.resolveArray(suggested, list);
        assertTrue(result instanceof JsonObject, "Result must be a JsonObject for collection types");
        JsonObject json = (JsonObject) result;
        assertEquals(suggested, json.getType(), "JsonObject type should be the suggested LinkedList type");
        assertTrue(json.getTarget() instanceof LinkedList, "Target should be a LinkedList");
        assertTrue(((LinkedList<?>) json.getTarget()).isEmpty(), "Target collection should be empty");
        assertEquals(0, json.getItems().length, "Items array should be empty");
    }

    // ------------------------------------------------------------------------
    @Test
    void resolveArray_listWithNullElements_preservesNullsInItemsArray() throws Exception {
        List<Object> list = Arrays.asList(null, "value", null);
        // List<Object>
        Type suggested = getGenericFieldType("listObject");
        Object result = resolver.resolveArray(suggested, list);
        assertTrue(result instanceof JsonObject, "Result must be a JsonObject for collection types");
        JsonObject json = (JsonObject) result;
        assertEquals(suggested, json.getType(), "JsonObject type should be the generic List<Object> type");
        assertTrue(json.getTarget() instanceof Collection, "Target should be a Collection");
        assertArrayEquals(list.toArray(), json.getItems(), "Items array must preserve null entries");
    }

    // ------------------------------------------------------------------------
    @Test
    void resolveArray_nullListArgument_throwsNullPointerException() {
        Type suggested = String[].class;
        assertThrows(NullPointerException.class, () -> resolver.resolveArray(suggested, null), "Passing a null list should result in NPE");
    }

    // ------------------------------------------------------------------------
    @Test
    void resolveArray_typeVariableSuggestedType_throwsNullPointerException() {
        // Create a TypeVariable from a generic class
        Type typeVar;
        if (MapResolver_resolveArray_Test.class.getTypeParameters().length > 0) {
            typeVar = MapResolver_resolveArray_Test.class.getTypeParameters()[0];
        } else {
            // Use the dummy generic type variable
            typeVar = DummyGeneric.class.getTypeParameters()[0];
        }
        List<Object> list = Arrays.asList("a", "b");
        assertThrows(NullPointerException.class, () -> resolver.resolveArray(typeVar, list), "TypeVariable should cause NullPointerException due to raw type being null");
    }

    // ------------------------------------------------------------------------
    @Test
    void resolveArray_abstractCollectionSuggestedType_throwsRuntimeException() {
        List<Object> list = Arrays.asList(1, 2, 3);
        // abstract, but assignable from Collection
        Type suggested = AbstractList.class;
        assertThrows(RuntimeException.class, () -> resolver.resolveArray(suggested, list), "Creating an instance of an abstract collection should throw RuntimeException");
    }

    // ------------------------------------------------------------------------
    @Test
    void resolveArray_nonInstantiableConcreteCollectionSuggestedType_throwsRuntimeException() {
        List<Object> list = Collections.singletonList("x");
        // The internal class used by Collections.emptyList()
        Type suggested = Collections.emptyList().getClass();
        assertThrows(RuntimeException.class, () -> resolver.resolveArray(suggested, list), "Creating an instance of a non‑public concrete collection should throw RuntimeException");
    }

    // ------------------------------------------------------------------------
    @Test
    void resolveArray_voidTypeSuggestedType_throwsIllegalArgumentException() {
        List<Object> list = Collections.singletonList(null);
        // Void.TYPE
        Type suggested = void.class;
        assertThrows(IllegalArgumentException.class, () -> resolver.resolveArray(suggested, list), "Array.newInstance with void.class should throw IllegalArgumentException");
    }

    @ParameterizedTest(name = "suggestedType={0}, list={1}")
    @MethodSource("nullOrObjectProvider")
    void resolveArray_nullOrObjectHandling_returnsPlainObjectArray(Type suggested, List<Object> list) {
        Object result = resolver.resolveArray(suggested, list);
        assertTrue(result instanceof Object[], "Result should be a plain Object[]");
        assertArrayEquals(list.toArray(), (Object[]) result);
    }
}
