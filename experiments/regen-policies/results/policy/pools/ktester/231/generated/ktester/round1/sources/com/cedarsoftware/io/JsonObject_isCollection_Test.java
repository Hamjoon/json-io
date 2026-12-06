import com.cedarsoftware.io.JsonObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonObject_isCollection_Test {

    private JsonObject jsonObject;

    class LocalThrowingJsonObject extends JsonObject {

        @Override
        public boolean isMap() {
            throw new IllegalStateException("forced exception");
        }
    }

    /* -----------------------------------------------------------------
       Helper subclass used in one test to force an exception from isMap()
       ----------------------------------------------------------------- */
//     class LocalThrowingJsonObject extends JsonObject {

        @Override
        public boolean isMap() {
            throw new IllegalStateException("forced exception");
        }
    }

    /* -----------------------------------------------------------------
       Helper subclass used in one test to force an exception from isMap()
       ----------------------------------------------------------------- */
    class ThrowingJsonObject extends JsonObject {

        @Override
        public boolean isMap() {
            throw new IllegalStateException("forced exception");
        }
    }

//     class LocalThrowingJsonObject extends JsonObject {

        @Override
        public boolean isMap() {
            throw new IllegalStateException("forced exception");
        }
    }

    /* -----------------------------------------------------------------
    Helper subclass used in one test to force an exception from isMap()
    -----------------------------------------------------------------
     */
    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        jsonObject = null;
    }

//     static Stream<Class<? extends Collection<?>>> collectionProvider() {
//         return Stream.of(ArrayList.class, HashSet.class);
//     }

    static Stream<Arguments> nonCollectionProvider() {
        // target, items, keys, typeString
        return Stream.of(Arguments.of("All fields null", null, null, null, null), Arguments.of("Plain String target, no items", "plain string", null, null, null), Arguments.of("Map target, no items", new HashMap<>(), null, null, null));
    }

    static Stream<Arguments> arrayTypeProvider() {
        // items set, keys null, raw type resolves to an array → false
        // items set, raw type resolves to non‑array class → true
        return Stream.of(Arguments.of("Items set, raw type is int[] (array)", new Object[] { 1, 2 }, null, "int[]", false), Arguments.of("Items set, raw type is java.util.ArrayList (non‑array)", new Object[] { "a", "b" }, null, "java.util.ArrayList", true));
    }

    /**
     * target is a Collection → isCollection() must be true
     */
//     @Test
//     void whenTargetIsCollection_thenTrue() {
//         Collection<?> collection = collectionClass.getDeclaredConstructor().newInstance();
//         collection.addAll(Arrays.asList("a", "b"));
//         jsonObject.setValue(collection);
//         assertTrue(jsonObject.isCollection(), "JsonObject should report a Collection target as a collection");
//     }

    /**
     * target is a Map → isCollection() must be false
     */
    @Test
    void whenTargetIsMap_thenFalse() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        jsonObject.setValue(map);
        assertFalse(jsonObject.isCollection(), "JsonObject should report a Map target as NOT a collection");
    }

    /**
     * items != null, keys == null, raw type is a non‑array class (e.g. String) → true.
     * The raw type is derived from the current target; we set a non‑array target.
     */
    @Test
    void whenItemsSetAndRawTypeNotArray_thenTrue() {
        // raw type will be String.class
        jsonObject.setValue("dummy");
        // items non‑null, keys stay null
        jsonObject.setItems(new Object[] { "hello" });
        assertTrue(jsonObject.isCollection(), "When items are present and raw type is not an array, isCollection() should be true");
    }

    /**
     * items != null, keys == null, raw type is an array class → false.
     * We set the target to an array to make getRawType() return an array class.
     */
    @Test
    void whenItemsSetAndRawTypeIsArray_thenFalse() {
        // raw type will be int[].class
        jsonObject.setValue(new int[] { 1, 2, 3 });
        jsonObject.setItems(new Object[] { "ignored" });
        assertFalse(jsonObject.isCollection(), "When items are present but raw type is an array, isCollection() should be false");
    }

    /**
     * No special state → false
     */
    @Test
    void whenNoSpecialState_thenFalse() {
        // target is null, items and keys are null
        assertFalse(jsonObject.isCollection(), "Default JsonObject (no target, no items) must not be reported as a collection");
    }

    /* -------------------------------------------------------------
    Group: Non-collection detection
    -------------------------------------------------------------
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("nonCollectionProvider")
//     void whenNonCollectionScenarios_thenFalse(String description, Object target, Object[] items, Object[] keys, String typeString) {
//         if (target != null) {
//             jsonObject.setValue(target);
//         }
//         if (items != null) {
//             jsonObject.setItems(items);
//         }
//         if (keys != null) {
//             jsonObject.setKeys(keys);
//         }
//         if (typeString != null) {
//             jsonObject.setTypeString(typeString);
//         }
//         assertFalse(jsonObject.isCollection(), "Expected false for scenario: " + description);
//     }

    /* -------------------------------------------------------------
    Group: Array type handling
    -------------------------------------------------------------
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("arrayTypeProvider")
//     void whenArrayTypeHandling_thenExpected(String description, Object[] items, Object[] keys, String typeString, boolean expected) {
//         jsonObject.setItems(items);
//         if (keys != null) {
//             jsonObject.setKeys(keys);
//         }
//         if (typeString != null) {
//             jsonObject.setTypeString(typeString);
//         }
//         assertEquals(expected, jsonObject.isCollection(), "Scenario failed: " + description);
//     }

    /* -------------------------------------------------------------
    Group: Items with keys present
    -------------------------------------------------------------
     */
//     @Test
//     void whenItemsAndKeysBothSet_thenFalse() {
//         jsonObject.setItems(new Object[] { 1, 2 });
//         jsonObject.setKeys(new Object[] { "a", "b" });
//         // raw type non‑array but guard fails because keys != null
//         jsonObject.setTypeString("java.util.ArrayList");
//         assertFalse(jsonObject.isCollection(), "When both items and keys are present the method must return false");
//     }

    /* -------------------------------------------------------------
    Group: Raw type unavailable
    -------------------------------------------------------------
     */
//     @Test
//     void whenRawTypeCannotBeResolved_thenFalse() {
//         jsonObject.setItems(new Object[] { 1, 2 });
//         // set an invalid type string so getRawType() returns null
//         jsonObject.setTypeString("non.existent.ClassName");
//         assertFalse(jsonObject.isCollection(), "If the raw type cannot be resolved, isCollection() must return false");
//     }

    /* -------------------------------------------------------------
    Group: isCollection when isMap throws exception
    -------------------------------------------------------------
     */
    @Test
    void whenIsMapThrowsException_isCollectionPropagates() {
        // Subclass that deliberately breaks isMap()
        class LocalThrowingJsonObject extends JsonObject {

            @Override
            public boolean isMap() {
                throw new IllegalStateException("forced exception");
            }
        }
        JsonObject throwing = new LocalThrowingJsonObject();
        Executable act = throwing::isCollection;
        IllegalStateException ex = assertThrows(IllegalStateException.class, act, "Exception from isMap() must propagate through isCollection()");
        assertEquals("forced exception", ex.getMessage());
    }
}