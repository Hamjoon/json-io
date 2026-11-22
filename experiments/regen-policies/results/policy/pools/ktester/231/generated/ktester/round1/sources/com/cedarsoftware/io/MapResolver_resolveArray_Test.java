import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MapResolver_resolveArray_Test {

    @Mock
//     private ReadOptions mockReadOptions;

    @Mock
//     private ReferenceTracker mockReferenceTracker;

    @Mock
//     private Converter mockConverter;

//     private MapResolver resolver;

    class Sample {

        List<String> list;
    }

    class Generic<T> {
    }

//     class Sample {

        List<String> list;
    }

//     class Generic<T> {
    }

//     class Sample {

        List<String> list;
    }

//     class Generic<T> {
    }

    // Generic class used in a few tests
    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete instance of MapResolver using the protected constructor.
        // The anonymous subclass gives us access to the protected resolveArray method.
//         resolver = new MapResolver(mockReadOptions, mockReferenceTracker, mockConverter) {
        };
    }

    @Test
    void resolveArray_nullSuggestedType_returnsPlainObjectArray() {
        // GIVEN
        List<Object> source = Arrays.asList(1, "two", true);
        // WHEN
        Object result = resolver.resolveArray(null, source);
        // THEN
        assertTrue(result instanceof Object[], "Result should be an Object[]");
        Object[] array = (Object[]) result;
        assertArrayEquals(source.toArray(), array, "Array contents must match the source list");
    }

    @Test
    void resolveArray_ObjectClassSuggestedType_returnsPlainObjectArray() {
        // GIVEN
        Type suggested = Object.class;
        List<Object> source = List.of("a", 2, 3L);
        // WHEN
        Object result = resolver.resolveArray(suggested, source);
        // THEN
        assertTrue(result instanceof Object[], "Result should be an Object[]");
        assertArrayEquals(source.toArray(), (Object[]) result);
    }

//     @Test
//     void resolveArray_CollectionSuggestedType_returnsJsonObjectWithCollectionTarget() {
//         // GIVEN
//         Type suggested = List.class;
//         List<Object> source = List.of("x", "y", "z");
//         // WHEN
//         Object result = resolver.resolveArray(suggested, source);
//         // THEN
//         assertTrue(result instanceof JsonObject, "Result should be a JsonObject");
//         JsonObject json = (JsonObject) result;
//         assertEquals(suggested, json.getType(), "JsonObject.type must be the suggested type");
//         Object target = json.getTarget();
//         assertTrue(target instanceof Collection, "Target should be a Collection");
//         Collection<?> coll = (Collection<?>) target;
//         assertEquals(source.size(), coll.size(), "Target collection size must match source list");
//         assertArrayEquals(source.toArray(), json.getItems(), "Items array must match source list");
//     }

//     @Test
//     void resolveArray_ArraySuggestedType_returnsJsonObjectWithArrayTarget() {
//         // GIVEN
//         Type suggested = String[].class;
//         List<Object> source = List.of("one", "two", "three");
//         // WHEN
//         Object result = resolver.resolveArray(suggested, source);
//         // THEN
//         assertTrue(result instanceof JsonObject, "Result should be a JsonObject");
//         JsonObject json = (JsonObject) result;
//         assertEquals(suggested, json.getType(), "JsonObject.type must be the suggested type");
//         Object target = json.getTarget();
//         assertTrue(target.getClass().isArray(), "Target should be an array");
//         assertEquals(String.class, target.getClass().getComponentType(), "Array component type must be String");
//         assertEquals(source.size(), Array.getLength(target), "Array length must match source list size");
//         assertArrayEquals(source.toArray(), json.getItems(), "Items array must match source list");
//     }

//     @Test
//     void resolveArray_CollectionSuggestedType_List_returnsJsonObjectWithCollectionTarget() {
//         Type suggested = List.class;
//         List<Object> source = List.of(10, 20, 30);
//         Object result = resolver.resolveArray(suggested, source);
//         assertTrue(result instanceof JsonObject, "Result should be a JsonObject");
//         JsonObject json = (JsonObject) result;
//         assertEquals(suggested, json.getType(), "JsonObject.type must be the suggested type");
//         assertTrue(json.getTarget() instanceof Collection, "Target should be a Collection");
//         Collection<?> coll = (Collection<?>) json.getTarget();
//         assertEquals(source.size(), coll.size(), "Target collection size must match source list");
//         assertArrayEquals(source.toArray(), json.getItems(), "Items must match source");
//     }

//     @Test
//     void resolveArray_CollectionSuggestedType_Set_returnsJsonObjectWithSetTarget() {
//         Type suggested = Set.class;
//         List<Object> source = List.of("x", "y", "z");
//         Object result = resolver.resolveArray(suggested, source);
//         assertTrue(result instanceof JsonObject, "Result should be a JsonObject");
//         JsonObject json = (JsonObject) result;
//         assertEquals(suggested, json.getType(), "JsonObject.type must be the suggested type");
//         assertTrue(json.getTarget() instanceof Set, "Target should be a Set");
//         Set<?> set = (Set<?>) json.getTarget();
//         assertEquals(source.size(), set.size(), "Target set size must match source list");
//         assertArrayEquals(source.toArray(), json.getItems(), "Items must match source");
//     }

//     @Test
//     void resolveArray_ArraySuggestedType_StringArray_returnsJsonObjectWithArrayTarget() {
//         Type suggested = String[].class;
//         List<Object> source = List.of("one", "two");
//         Object result = resolver.resolveArray(suggested, source);
//         assertTrue(result instanceof JsonObject, "Result should be a JsonObject");
//         JsonObject json = (JsonObject) result;
//         assertEquals(suggested, json.getType(), "JsonObject.type must be the suggested type");
//         Object target = json.getTarget();
//         assertTrue(target.getClass().isArray(), "Target should be an array");
//         assertEquals(String.class, target.getClass().getComponentType(), "Component type must be String");
//         assertEquals(source.size(), Array.getLength(target), "Array length must match source size");
//         assertArrayEquals(source.toArray(), json.getItems(), "Items must match source");
//     }

//     @Test
//     void resolveArray_ArraySuggestedType_PrimitiveIntArray_returnsJsonObjectWithArrayTarget() {
//         Type suggested = int[].class;
//         List<Object> source = List.of(1, 2, 3);
//         Object result = resolver.resolveArray(suggested, source);
//         assertTrue(result instanceof JsonObject, "Result should be a JsonObject");
//         JsonObject json = (JsonObject) result;
//         assertEquals(suggested, json.getType(), "JsonObject.type must be the suggested type");
//         Object target = json.getTarget();
//         assertTrue(target.getClass().isArray(), "Target should be an array");
//         assertEquals(int.class, target.getClass().getComponentType(), "Component type must be int");
//         assertEquals(source.size(), Array.getLength(target), "Array length must match source size");
//         assertArrayEquals(source.toArray(), json.getItems(), "Items must match source");
//     }

//     @Test
//     void resolveArray_GenericCollectionSuggestedType_ListString_returnsJsonObject() throws NoSuchFieldException {
//         class Sample {
// 
//             List<String> list;
//         }
//         Field field = Sample.class.getDeclaredField("list");
//         Type suggested = field.getGenericType();
//         List<Object> source = List.of("one", "two");
//         Object result = resolver.resolveArray(suggested, source);
//         assertTrue(result instanceof JsonObject, "Result should be a JsonObject");
//         JsonObject json = (JsonObject) result;
//         assertEquals(suggested, json.getType(), "JsonObject.type must retain generic information");
//         assertTrue(json.getTarget() instanceof Collection, "Target should be a Collection");
//         assertArrayEquals(source.toArray(), json.getItems(), "Items must match source");
//     }

    @Test
    void resolveArray_EmptyList_nullSuggestedType_returnsEmptyObjectArray() {
        List<Object> source = Collections.emptyList();
        Object result = resolver.resolveArray(null, source);
        assertTrue(result instanceof Object[], "Result should be an Object[]");
        assertEquals(0, ((Object[]) result).length, "Array length must be 0");
    }

//     @Test
//     void resolveArray_EmptyList_CollectionSuggestedType_returnsJsonObjectWithEmptyCollection() {
//         Type suggested = List.class;
//         List<Object> source = Collections.emptyList();
//         Object result = resolver.resolveArray(suggested, source);
//         assertTrue(result instanceof JsonObject, "Result should be a JsonObject");
//         JsonObject json = (JsonObject) result;
//         assertEquals(suggested, json.getType());
//         assertTrue(json.getTarget() instanceof Collection);
//         assertEquals(0, ((Collection<?>) json.getTarget()).size(), "Target collection must be empty");
//         assertEquals(0, json.getItems().length, "Items array must be empty");
//     }

//     @Test
//     void resolveArray_EmptyList_ArraySuggestedType_returnsJsonObjectWithZeroLengthArray() {
//         Type suggested = String[].class;
//         List<Object> source = Collections.emptyList();
//         Object result = resolver.resolveArray(suggested, source);
//         assertTrue(result instanceof JsonObject);
//         JsonObject json = (JsonObject) result;
//         assertEquals(suggested, json.getType());
//         Object target = json.getTarget();
//         assertTrue(target.getClass().isArray());
//         assertEquals(0, Array.getLength(target), "Target array length must be 0");
//         assertEquals(0, json.getItems().length, "Items array must be empty");
//     }

//     @Test
//     void resolveArray_ListWithNullElements_preservesNulls() {
//         Type suggested = List.class;
//         List<Object> source = Arrays.asList(null, "value", null);
//         Object result = resolver.resolveArray(suggested, source);
//         assertTrue(result instanceof JsonObject);
//         JsonObject json = (JsonObject) result;
//         assertArrayEquals(source.toArray(), json.getItems(), "Items must preserve nulls");
//         Collection<?> target = (Collection<?>) json.getTarget();
//         assertEquals(3, target.size(), "Target collection size must match source");
//         Iterator<?> it = target.iterator();
//         assertNull(it.next());
//         assertEquals("value", it.next());
//         assertNull(it.next());
//     }

    @Test
    void resolveArray_NullList_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> resolver.resolveArray(null, null));
    }

    @Test
    void resolveArray_TypeVariableRawTypeNull_throwsNullPointerException() {
        class Generic<T> {
        }
        TypeVariable<?> typeVar = Generic.class.getTypeParameters()[0];
        assertThrows(NullPointerException.class, () -> resolver.resolveArray(typeVar, List.of(1, 2, 3)));
    }

//     @Test
//     void resolveArray_AbstractCollection_throwsException() {
//         Type suggested = AbstractList.class;
//         List<Object> source = List.of(10, 20);
//         assertThrows(RuntimeException.class, () -> resolver.resolveArray(suggested, source));
//     }

    @Test
    void resolveArray_VoidArraySuggestedType_throwsIllegalArgumentException() {
        Type suggested = Void[].class;
        List<Object> source = List.of(1);
        assertThrows(IllegalArgumentException.class, () -> resolver.resolveArray(suggested, source));
    }
}