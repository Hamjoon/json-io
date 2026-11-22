import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
// import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.JsonObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.Collection;
import java.util.stream.Stream;
import java.lang.reflect.Type;
import java.lang.reflect.Array;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ObjectResolver_resolveArray_Test {

    // -----------------------------------------------------------------------
    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferenceTracker;

    @Mock
//     private Converter mockConverter;

    private TestableObjectResolver resolver;

    class LocalHolder {

        List<String> list;
    }

    class LocalGeneric<T> {
    }

    class Holder {

        List<String> list;
    }

    class Generic<T> {
    }

    /**
     * Subclass that makes {@code resolveArray} visible for testing.
     */
    private static class TestableObjectResolver extends ObjectResolver {

//         TestableObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override
        public Object resolveArray(Type suggestedType, List<Object> list) {
            return super.resolveArray(suggestedType, list);
        }
    }

    /**
     * A concrete collection class with no public no‑arg constructor.
     */
    public static class NoPublicCtorCollection extends ArrayList<Object> {

        private NoPublicCtorCollection() {
            // private constructor to trigger the expected exception
        }
    }

//     class LocalHolder {

        List<String> list;
    }

//     class LocalGeneric<T> {
    }

    // Simple generic class for type variable tests
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh resolver for every test – the constructor is protected,
        // but we are inside a subclass, so we can call it directly.
        resolver = new TestableObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    /**
     * Helper to obtain a ParameterizedType for List<String>.
     */
    private static Type getListStringParameterizedType() throws NoSuchFieldException {
        class LocalHolder {

            List<String> list;
        }
        return LocalHolder.class.getDeclaredField("list").getGenericType();
    }

    /**
     * Helper to obtain a TypeVariable (generic placeholder).
     */
    private static Type getTypeVariable() {
        class LocalGeneric<T> {
        }
        return LocalGeneric.class.getTypeParameters()[0];
    }

    /**
     * Test data provider for the positive scenarios.
     */
    static Stream<Arguments> providePositiveScenarios() throws Exception {
        return Stream.of(Arguments.of("Collection List", List.class, Arrays.asList(10, 20, 30), JsonObject.class, List.class, null), Arguments.of("Concrete HashSet", HashSet.class, Arrays.asList(1, 2, 2, 3), JsonObject.class, HashSet.class, new HashSet<>(Arrays.asList(1, 2, 3))), Arguments.of("String array", String[].class, Arrays.asList("x", "y", "z"), JsonObject.class, String[].class, null), Arguments.of("Empty Integer array", Integer[].class, Collections.emptyList(), JsonObject.class, Integer[].class, null), Arguments.of("Parameterized List<String>", getListStringParameterizedType(), Arrays.asList("alpha", "beta"), JsonObject.class, List.class, null), Arguments.of("Primitive int array", int[].class, Arrays.asList(1, 2, 3), JsonObject.class, int[].class, null), Arguments.of("Multi‑dimensional String[][]", String[][].class, Arrays.asList(new Object[] { "a1", "a2" }, new Object[] { "b1", "b2" }), JsonObject.class, String[][].class, null), Arguments.of("Date array", Date.class, Arrays.asList("2023-01-01", "2023-12-31"), JsonObject.class, Date[].class, null), Arguments.of("Empty ArrayList", ArrayList.class, Collections.emptyList(), JsonObject.class, ArrayList.class, Collections.emptyList()), Arguments.of("String array with nulls", String[].class, Arrays.asList("first", null, "third"), JsonObject.class, String[].class, null), Arguments.of("Queue interface", Queue.class, Arrays.asList(10, 20, 30), JsonObject.class, Queue.class, null), Arguments.of("NoPublicCtorCollection", ObjectResolver_resolveArray_Test.NoPublicCtorCollection.class, Collections.emptyList(), JsonObject.class, ObjectResolver_resolveArray_Test.NoPublicCtorCollection.class, null));
    }

    @Test
    void resolveArray_nullSuggestedType_returnsPlainObjectArray() {
        // GIVEN
        List<Object> source = Arrays.asList("a", 1, true);
        // WHEN
        Object result = resolver.resolveArray(null, source);
        // THEN
        assertTrue(result instanceof Object[], "Result should be a plain Object[] when suggested type is null");
        assertArrayEquals(source.toArray(), ((Object[]) result));
    }

    @Test
    void resolveArray_rawObjectSuggestedType_returnsPlainObjectArray() {
        // GIVEN
        List<Object> source = Collections.singletonList("single");
        // raw type is Object
        Type suggested = Object.class;
        // WHEN
        Object result = resolver.resolveArray(suggested, source);
        // THEN
        assertTrue(result instanceof Object[], "Result should be a plain Object[] when raw type is Object");
        assertArrayEquals(source.toArray(), ((Object[]) result));
    }

    @Test
    void resolveArray_collectionSuggestedType_returnsJsonObjectWithCollectionTarget() {
        // GIVEN
        List<Object> source = Arrays.asList(1, 2, 3);
        // raw type is a Collection
        Type suggested = List.class;
        // WHEN
        Object result = resolver.resolveArray(suggested, source);
        // THEN
        assertTrue(result instanceof JsonObject, "Result should be a JsonObject when the suggested type is a Collection");
        JsonObject json = (JsonObject) result;
        // The JsonObject should store the original suggested type.
        assertEquals(suggested, json.getType(), "JsonObject.type must be the suggested type");
        // The target must be an instance of the concrete collection type returned by createInstance().
        // createInstance() creates an ArrayList for List.class, so we verify that.
        assertNotNull(json.getTarget(), "JsonObject.target must not be null");
        assertTrue(json.getTarget() instanceof List, "Target should be a List when suggested type is List.class");
        // The items stored in the JsonObject must match the source list.
        assertArrayEquals(source.toArray(), json.getItems(), "JsonObject.items must contain the original list elements");
    }

    @Test
    void resolveArray_arraySuggestedType_returnsJsonObjectWithArrayTarget() {
        // GIVEN
        List<Object> source = Arrays.asList("x", "y");
        // raw type is an array
        Type suggested = String[].class;
        // WHEN
        Object result = resolver.resolveArray(suggested, source);
        // THEN
        assertTrue(result instanceof JsonObject, "Result should be a JsonObject when the suggested type is an array");
        JsonObject json = (JsonObject) result;
        // Verify the stored type.
        assertEquals(suggested, json.getType(), "JsonObject.type must be the suggested array type");
        // The target must be an array of the correct component type and length.
        assertNotNull(json.getTarget(), "JsonObject.target must not be null");
        assertTrue(json.getTarget().getClass().isArray(), "Target should be an array");
        assertEquals(String.class, json.getTarget().getClass().getComponentType(), "Array component type must match the suggested type");
        assertEquals(source.size(), Array.getLength(json.getTarget()), "Array length must match the size of the source list");
        // The items stored in the JsonObject must match the source list.
        assertArrayEquals(source.toArray(), json.getItems(), "JsonObject.items must contain the original list elements");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("providePositiveScenarios")
    void resolveArray_positiveScenarios(String description, Type suggestedType, List<Object> source, Class<?> expectedResultClass, Class<?> expectedTargetClass, Object expectedTargetContent) {
        // WHEN
        Object result = resolver.resolveArray(suggestedType, source);
        // THEN – result must be a JsonObject (except the first two null/Object cases handled elsewhere)
        assertTrue(expectedResultClass.isInstance(result), "Result should be instance of " + expectedResultClass.getSimpleName());
        JsonObject json = (JsonObject) result;
        assertEquals(suggestedType, json.getType(), "JsonObject.type must match the suggested type");
        // Verify items array
        assertArrayEquals(source.toArray(), json.getItems(), "JsonObject.items must contain the original list elements");
        // Verify target instance and its content where applicable
        Object target = json.getTarget();
        assertNotNull(target, "JsonObject.target must not be null");
        assertTrue(expectedTargetClass.isInstance(target), "Target should be instance of " + expectedTargetClass.getSimpleName());
        if (expectedTargetContent != null) {
            if (target instanceof Collection) {
                assertEquals(new HashSet<>(((Collection<?>) expectedTargetContent)), new HashSet<>(((Collection<?>) target)), "Target collection contents must match expected");
            } else if (target.getClass().isArray()) {
                assertArrayEquals((Object[]) expectedTargetContent, (Object[]) target, "Target array contents must match expected");
            }
        }
        // Special checks for primitive arrays
        if (target.getClass().isArray() && target.getClass().getComponentType().isPrimitive()) {
            int length = Array.getLength(target);
            assertEquals(source.size(), length, "Primitive array length must match source size");
            for (int i = 0; i < length; i++) {
                assertEquals(((Number) source.get(i)).intValue(), Array.getInt(target, i), ("Primitive array element at index " + i) + " must match");
            }
        }
        // For multi‑dimensional arrays, only verify outer length
        if ((target instanceof Object[]) && target.getClass().getComponentType().isArray()) {
            assertEquals(source.size(), Array.getLength(target), "Outer array length must match source size");
        }
    }

    @Test
    void resolveArray_nullList_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> resolver.resolveArray(String[].class, null), "Calling resolveArray with a null list should throw NPE");
    }

    @Test
    void resolveArray_typeVariableRawClassNull_throwsException() {
        Type typeVariable = getTypeVariable();
        List<Object> source = Arrays.asList("a", "b");
        // The method will attempt to call TypeUtilities.getRawClass which returns null,
        // leading to a NullPointerException or IllegalArgumentException later.
        assertThrows(RuntimeException.class, () -> resolver.resolveArray(typeVariable, source), "TypeVariable with null raw class should cause a runtime exception");
    }

//     @Test
//     void resolveArray_abstractCollection_throwsException() {
//         List<Object> source = Arrays.asList(1, 2, 3);
//         assertThrows(RuntimeException.class, () -> resolver.resolveArray(AbstractList.class, source), "Abstract collection types should cause an exception when createInstance is invoked");
//     }

    @Test
    void resolveArray_collectionWithoutPublicNoArgCtor_throwsException() {
        List<Object> source = Collections.emptyList();
        assertThrows(RuntimeException.class, () -> resolver.resolveArray(NoPublicCtorCollection.class, source), "Collection implementation without public no‑arg constructor should cause an exception");
    }
}