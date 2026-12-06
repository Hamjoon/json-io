package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class JsonObject_equals_Test {

    private JsonObject objA;

    private JsonObject objB;

    @BeforeEach
    void setupBeforeEach() {
        objA = new JsonObject();
        objB = new JsonObject();
    }

    /**
     * Provides a small matrix of arguments for {@link #equalsParameterizedScenarios}.
     *
     * <p>Each row contains:
     * <ul>
     *   <li>The object to compare with {@code objA}.</li>
     *   <li>The expected result.</li>
     *   <li>A short description used in the assertion message.</li>
     * </ul>
     */
    private static Stream<Arguments> equalityArguments() {
        JsonObject sameContent = new JsonObject();
        sameContent.put("x", 1);
        JsonObject differentContent = new JsonObject();
        differentContent.put("x", 2);
        return Stream.of(Arguments.of(sameContent, true, "Equal JsonObject with same map entry"), Arguments.of(differentContent, false, "Different JsonObject map entry"), Arguments.of(null, false, "Null argument"), Arguments.of("string", false, "Argument of unrelated type"));
    }

    @Test
    void equalsSameInstance_returnsTrue() {
        assertTrue(objA.equals(objA), "Object should be equal to itself");
    }

    @Test
    void equalsNull_returnsFalse() {
        assertFalse(objA.equals(null), "Object should not be equal to null");
    }

    @Test
    void equalsDifferentClass_returnsFalse() {
        assertFalse(objA.equals("a string"), "Object should not be equal to an instance of another class");
    }

    @Test
    void equalsDifferentItemsArray_returnsFalse() {
        objA.setItems(new Object[] { "one", "two" });
        objB.setItems(new Object[] { "one", "different" });
        assertFalse(objA.equals(objB), "Objects with different 'items' arrays must not be equal");
    }

    @Test
    void equalsDifferentKeysArray_returnsFalse() {
        objA.setKeys(new Object[] { "k1", "k2" });
        objB.setKeys(new Object[] { "k1", "k3" });
        assertFalse(objA.equals(objB), "Objects with different 'keys' arrays must not be equal");
    }

    @Test
    void equalsSameItemsAndKeysButDifferentMap_returnsFalse() {
        objA.setItems(new Object[] { "a" });
        objB.setItems(new Object[] { "a" });
        objA.setKeys(new Object[] { "k" });
        objB.setKeys(new Object[] { "k" });
        objA.put("k", "valueA");
        objB.put("k", "valueB");
        assertFalse(objA.equals(objB), "Objects with same items/keys but different map entries must not be equal");
    }

    @Test
    void equalsAllComponentsEqual_returnsTrue() {
        Object[] items = new Object[] { "x", 42 };
        Object[] keys = new Object[] { "alpha", "beta" };
        objA.setItems(items);
        // clone creates a new array with same element references
        objB.setItems(items.clone());
        objA.setKeys(keys);
        objB.setKeys(keys.clone());
        objA.put("alpha", "value1");
        objA.put("beta", 99);
        objB.put("alpha", "value1");
        objB.put("beta", 99);
        assertTrue(objA.equals(objB), "Objects with identical items, keys and map entries must be equal");
    }

    @Test
    void equalsShallowArrayComparisonUsesReferenceEquality() {
        // Two distinct inner arrays with identical contents – shallow compare should treat them as different
        Object[] innerA = new Object[] { 1, 2 };
        Object[] innerB = new Object[] { 1, 2 };
        objA.setItems(new Object[] { innerA });
        objB.setItems(new Object[] { innerB });
        // No map entries – equality depends solely on shallow array comparison
        assertFalse(objA.equals(objB), "Shallow array comparison should compare inner array references, not contents");
    }

    @Test
    void equalsSameReferenceItemsAndKeys_returnsTrue() {
        Object[] items = new Object[] { "same", 123 };
        Object[] keys = new Object[] { "k1", "k2" };
        // Both objects share the same array instances
        objA.setItems(items);
        objB.setItems(items);
        objA.setKeys(keys);
        objB.setKeys(keys);
        // No map entries – equality is based on reference equality of the arrays
        assertTrue(objA.equals(objB), "Objects sharing the same items/keys array references should be equal");
    }

    @Test
    void equalsNullItemsAndKeysWhenMapsEqual_returnsTrue() {
        // Leave items/keys as null (default) and put identical map entries
        objA.put("a", 1);
        objB.put("a", 1);
        assertTrue(objA.equals(objB), "Objects with null items/keys but identical map entries should be equal");
    }

    @Test
    void equalsOneNullItemsArray_returnsFalse() {
        // objA keeps the default null items array; only objB gets a non‑null array.
        objB.setItems(new Object[] { "only" });
        assertFalse(objA.equals(objB), "Objects where one 'items' array is null must not be equal");
    }

    @Test
    void equalsOneNullKeysArray_returnsFalse() {
        // objA keeps the default null keys array; only objB gets a non‑null array.
        objB.setKeys(new Object[] { "only" });
        assertFalse(objA.equals(objB), "Objects where one 'keys' array is null must not be equal");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("equalityArguments")
    void equalsParameterizedScenarios(Object other, boolean expected, String description) {
        // Arrange: objA already exists and is empty; for the two JsonObject cases we add the same entry.
        if (other instanceof JsonObject && expected) {
            ((JsonObject) other).put("x", 1);
            // Ensure objA has the same entry so that equality can be true.
            objA.put("x", 1);
        }
        // Act & Assert
        assertEquals(expected, objA.equals(other), description);
    }
}
