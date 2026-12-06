package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Stream;
// added import
import org.junit.jupiter.params.provider.Arguments;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.TypeUtilities;

@ExtendWith(MockitoExtension.class)
class ObjectResolver_resolveArray_Test {

    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferenceTracker;

    @Mock
    private Converter mockConverter;

    private TestObjectResolver resolver;

    /**
     * Simple concrete subclass that exposes the protected {@code resolveArray}.
     */
    private static class TestObjectResolver extends ObjectResolver {

        TestObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        /**
         * Delegates to the protected method under test.
         */
        Object callResolveArray(Type suggestedType, List<Object> list) {
            return resolveArray(suggestedType, list);
        }
    }

    private static class MyPojo {

        public int id;
    }

    private static class GenericHolder<T> {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh resolver for each test method.
        resolver = new TestObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    private static Stream<Arguments> collectionProvider() {
        return Stream.of(Arguments.of(ArrayList.class, Arrays.asList("x", "y", "z")), Arguments.of(LinkedHashSet.class, Arrays.asList(1, 2, 3)));
    }

    @Test
    void resolveArray_nullSuggestedType_returnsPlainObjectArray() {
        List<Object> source = Arrays.asList(1, "two", true);
        Object result = resolver.callResolveArray(null, source);
        assertTrue(result instanceof Object[], "Result should be a plain Object[] when suggested type is null");
        assertArrayEquals(source.toArray(), (Object[]) result, "Array contents must match the source list");
    }

    @Test
    void resolveArray_objectSuggestedType_returnsPlainObjectArray() {
        List<Object> source = Arrays.asList("a", "b", "c");
        Object result = resolver.callResolveArray(Object.class, source);
        assertTrue(result instanceof Object[], "Result should be a plain Object[] when suggested type is Object");
        assertArrayEquals(source.toArray(), (Object[]) result, "Array contents must match the source list");
    }

    @Test
    void resolveArray_arraySuggestedType_returnsJsonObjectWithArrayTarget() {
        List<Object> source = Arrays.asList("alpha", "beta");
        // Use a concrete array class as the suggested type.
        Object result = resolver.callResolveArray(String[].class, source);
        assertTrue(result instanceof JsonObject, "Result should be a JsonObject for non‑Collection array types");
        JsonObject json = (JsonObject) result;
        // Verify that the stored type is the one we passed in.
        assertEquals(String[].class, TypeUtilities.getRawClass(json.getType()), "JsonObject must retain the exact suggested type");
        // The target should be a newly‑created array of the correct component type and length.
        Object target = json.getTarget();
        assertNotNull(target, "JsonObject target must not be null");
        assertTrue(target.getClass().isArray(), "Target must be an array");
        assertEquals(String.class, target.getClass().getComponentType(), "Array component type must be String");
        assertEquals(source.size(), Array.getLength(target), "Array length must match the source list size");
        // The items stored in the JsonObject must be the original list elements.
        Object[] items = json.getItems();
        assertArrayEquals(source.toArray(), items, "Items stored in JsonObject must match the source list");
    }

    @ParameterizedTest
    @MethodSource("collectionProvider")
    void resolveArray_collectionSuggestedType_returnsJsonObjectWithCollectionTarget(Class<?> collClass, List<Object> source) {
        Object result = resolver.callResolveArray(collClass, source);
        assertTrue(result instanceof JsonObject, "Result must be a JsonObject for collection types");
        JsonObject json = (JsonObject) result;
        assertEquals(collClass, TypeUtilities.getRawClass(json.getType()), "JsonObject type should match the suggested collection class");
        Object target = json.getTarget();
        assertNotNull(target, "Target collection must not be null");
        assertTrue(collClass.isInstance(target), "Target should be an instance of " + collClass.getSimpleName());
        if (target instanceof List) {
            assertEquals(source, target, "List target should preserve order and elements");
        } else if (target instanceof Set) {
            assertEquals(new HashSet<>(source), target, "Set target should contain all elements");
        }
        Object[] items = json.getItems();
        assertArrayEquals(source.toArray(), items, "Items stored in JsonObject must match source");
    }

    @Test
    void resolveArray_parameterizedCollectionType_returnsJsonObjectWithDefaultListTarget() throws Exception {
        ParameterizedType listStringType = new ParameterizedType() {

            @Override
            public Type[] getActualTypeArguments() {
                return new Type[] { String.class };
            }

            @Override
            public Type getRawType() {
                return List.class;
            }

            @Override
            public Type getOwnerType() {
                return null;
            }
        };
        List<Object> source = Arrays.asList("a", "b");
        Object result = resolver.callResolveArray(listStringType, source);
        assertTrue(result instanceof JsonObject, "Result must be a JsonObject for parameterized collection");
        JsonObject json = (JsonObject) result;
        assertEquals(List.class, TypeUtilities.getRawClass(json.getType()), "Raw type of JsonObject must be List");
        Object target = json.getTarget();
        assertNotNull(target, "Target collection must not be null");
        assertTrue(target instanceof List, "Target should be a List");
        assertEquals(source, target, "Target List should contain the same elements");
        assertArrayEquals(source.toArray(), json.getItems(), "Items array must match source list");
    }

    @Test
    void resolveArray_primitiveIntArray_returnsJsonObjectWithIntArrayTarget() {
        List<Object> source = Arrays.asList(1, 2, 3);
        Object result = resolver.callResolveArray(int[].class, source);
        assertTrue(result instanceof JsonObject, "Result must be a JsonObject for primitive array");
        JsonObject json = (JsonObject) result;
        assertEquals(int[].class, TypeUtilities.getRawClass(json.getType()), "Stored type must be int[].class");
        Object target = json.getTarget();
        assertNotNull(target, "Target int[] must not be null");
        assertTrue(target.getClass().isArray(), "Target must be an array");
        assertEquals(int.class, target.getClass().getComponentType(), "Component type must be int");
        assertEquals(source.size(), Array.getLength(target), "Array length must match source");
        int[] expected = new int[] { 1, 2, 3 };
        assertArrayEquals(expected, (int[]) target, "int[] contents must match source");
        assertArrayEquals(source.toArray(), json.getItems(), "Items stored in JsonObject must match source");
    }

    @Test
    void resolveArray_customNonCollectionType_returnsJsonObjectWithArrayTarget() {
        List<Object> source = Arrays.asList(Collections.singletonMap("id", 1), Collections.singletonMap("id", 2));
        Object result = resolver.callResolveArray(MyPojo.class, source);
        assertTrue(result instanceof JsonObject, "Result must be a JsonObject for custom non‑collection type");
        JsonObject json = (JsonObject) result;
        assertEquals(MyPojo.class, TypeUtilities.getRawClass(json.getType()), "Stored type must be MyPojo.class");
        Object target = json.getTarget();
        assertNotNull(target, "Target array must not be null");
        assertTrue(target.getClass().isArray(), "Target must be an array");
        assertEquals(MyPojo.class, target.getClass().getComponentType(), "Component type must be MyPojo");
        assertEquals(source.size(), Array.getLength(target), "Array length must match source size");
        assertArrayEquals(source.toArray(), json.getItems(), "Items stored in JsonObject must match source");
    }

    @Test
    void resolveArray_emptyListWithCollection_returnsEmptyCollectionTarget() {
        List<Object> source = Collections.emptyList();
        Object result = resolver.callResolveArray(HashSet.class, source);
        assertTrue(result instanceof JsonObject, "Result must be a JsonObject");
        JsonObject json = (JsonObject) result;
        assertEquals(HashSet.class, TypeUtilities.getRawClass(json.getType()), "Stored type must be HashSet.class");
        Object target = json.getTarget();
        assertNotNull(target, "Target collection must not be null");
        assertTrue(target instanceof Set, "Target should be a Set");
        assertTrue(((Set<?>) target).isEmpty(), "Target Set must be empty");
        assertEquals(0, json.getItems().length, "Items array length must be 0");
    }

    @Test
    void resolveArray_listWithNullElements_preservesNulls() {
        List<Object> source = Arrays.asList(null, "value", null);
        Object result = resolver.callResolveArray(ArrayList.class, source);
        assertTrue(result instanceof JsonObject, "Result must be a JsonObject");
        JsonObject json = (JsonObject) result;
        Object target = json.getTarget();
        assertNotNull(target, "Target collection must not be null");
        assertTrue(target instanceof List, "Target should be a List");
        List<?> targetList = (List<?>) target;
        assertEquals(source, targetList, "Target List must preserve null elements in order");
        assertArrayEquals(source.toArray(), json.getItems(), "Items array must preserve null elements");
    }

    @Test
    void resolveArray_nullListArgument_throwsNullPointerException_nullSuggested() {
        assertThrows(NullPointerException.class, () -> resolver.callResolveArray(null, null), "Null list should cause NullPointerException regardless of suggested type");
    }

    @Test
    void resolveArray_nullListArgument_throwsNullPointerException_arraySuggested() {
        assertThrows(NullPointerException.class, () -> resolver.callResolveArray(String[].class, null), "Null list should cause NullPointerException even with valid array type");
    }

    @Test
    void resolveArray_typeVariableSuggested_throwsNullPointerException() {
        TypeVariable<?> typeVar = GenericHolder.class.getTypeParameters()[0];
        List<Object> source = Arrays.asList("x", "y");
        assertThrows(NullPointerException.class, () -> resolver.callResolveArray(typeVar, source), "TypeVariable without raw class should cause NullPointerException");
    }

    @Test
    void resolveArray_abstractCollection_throwsRuntimeException() {
        List<Object> source = Arrays.asList("elem");
        assertThrows(RuntimeException.class, () -> resolver.callResolveArray(Collection.class, source), "Instantiating abstract Collection should throw RuntimeException");
    }

    @Test
    void resolveArray_interfaceCollection_throwsRuntimeException() {
        List<Object> source = Collections.emptyList();
        assertThrows(RuntimeException.class, () -> resolver.callResolveArray(Set.class, source), "Instantiating interface Set should throw RuntimeException");
    }

    @Test
    void resolveArray_nonInstantiableConcreteCollection_throwsRuntimeException() {
        Class<?> emptyListClass = Collections.emptyList().getClass();
        List<Object> source = Collections.emptyList();
        assertThrows(RuntimeException.class, () -> resolver.callResolveArray(emptyListClass, source), "Instantiating a concrete collection with private constructor should throw RuntimeException");
    }

    @Test
    void resolveArray_invalidArrayComponent_throwsIllegalArgumentException() {
        // Attempt to resolve an int[] array with non‑numeric elements, which should fail.
        List<Object> source = Arrays.asList("a", "b");
        assertThrows(IllegalArgumentException.class, () -> resolver.callResolveArray(int[].class, source), "Invalid array component conversion should throw IllegalArgumentException");
    }
}
