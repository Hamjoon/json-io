import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonObject_asTwoArrays_Test {

    /**
     * Names of the hidden map entries used by JsonObject
     */
    private static String KEYS;

    private static String ITEMS;

//     class LocalRefJsonObject extends JsonObject {

//         @Override
//         public boolean isReference() {
//             return true;
//         }
    }

//     class LocalRefJsonObject extends JsonObject {

        @Override
        public boolean isReference() {
            return true;
        }
    }

    /**
     * Helper subclass that forces {@code isReference()} to be true.
     */
//     class RefJsonObject extends JsonObject {

//         @Override
//         public boolean isReference() {
//             return true;
//         }
    }

//     class LocalRefJsonObject extends JsonObject {

        @Override
        public boolean isReference() {
            return true;
        }
    }

//     class LocalRefJsonObject extends JsonObject {

        @Override
        public boolean isReference() {
            return true;
        }
    }

    /**
     * Helper subclass that forces {@code isReference()} to be true.
     */
    @BeforeAll
    static void initConstants() throws Exception {
        // JsonValue defines the hidden constants; they are package‑private static fields.
//         Field fKeys = JsonValue.class.getDeclaredField("KEYS");
        fKeys.setAccessible(true);
        KEYS = (String) fKeys.get(null);
//         Field fItems = JsonValue.class.getDeclaredField("ITEMS");
        fItems.setAccessible(true);
        ITEMS = (String) fItems.get(null);
    }

    /**
     * Helper to assert that two arrays are equal (including null elements).
     */
    private static void assertArrayEquals(Object[] expected, Object[] actual, String message) {
        assertEquals(expected.length, actual.length, message + " (different lengths)");
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], actual[i], message + " (difference at index " + i + ")");
        }
    }

    /**
     * When a JsonObject is empty {@code asTwoArrays()} must return a pair of
     * zero‑length arrays.
     */
//     @Test
//     void asTwoArraysOnEmptyMap_returnsEmptyArrays() {
//         JsonObject obj = new JsonObject();
//         Map.Entry<Object[], Object[]> entry = obj.asTwoArrays();
//         assertNotNull(entry, "Returned entry must not be null");
//         assertEquals(0, entry.getKey().length, "Key array should be empty");
//         assertEquals(0, entry.getValue().length, "Value array should be empty");
//     }

    /**
     * For a populated JsonObject the method must return arrays that contain the
     * map's keys and values in the same order as the map's iterator.
     */
//     @Test
//     void asTwoArraysPopulated_returnsCorrespondingArrays() {
//         JsonObject obj = new JsonObject();
//         obj.put("a", 1);
//         obj.put("b", "two");
//         // include a null value to verify handling
//         obj.put("c", null);
//         Map.Entry<Object[], Object[]> entry = obj.asTwoArrays();
//         Object[] keys = entry.getKey();
//         Object[] values = entry.getValue();
//         assertArrayEquals(new Object[] { "a", "b", "c" }, keys, "Key array must reflect insertion order");
//         assertArrayEquals(new Object[] { 1, "two", null }, values, "Value array must reflect insertion order");
//     }

    /**
     * The first call stores the generated arrays under the internal {@code KEYS}
     * and {@code ITEMS} entries. Subsequent calls must return the *same* arrays
     * and must **not** incorporate modifications made to the map after the first
     * call.
     */
//     @Test
//     void asTwoArraysCalledTwice_returnsSameArraysAndIgnoresLaterChanges() {
//         JsonObject obj = new JsonObject();
//         obj.put("x", 10);
//         // first invocation creates and stores the arrays
//         Map.Entry<Object[], Object[]> first = obj.asTwoArrays();
//         // mutate the map after the arrays have been stored
//         obj.put("y", 20);
//         // second invocation must return the previously stored arrays
//         Map.Entry<Object[], Object[]> second = obj.asTwoArrays();
//         // the array instances must be identical (not newly created)
//         assertSame(first.getKey(), second.getKey(), "Key array instances should be the same across calls");
//         assertSame(first.getValue(), second.getValue(), "Value array instances should be the same across calls");
//         // the stored arrays must not contain the later addition
//         assertArrayEquals(new Object[] { "x" }, first.getKey(), "Stored key array must not include entries added after first call");
//         assertArrayEquals(new Object[] { 10 }, first.getValue(), "Stored value array must not include entries added after first call");
//     }

    /**
     * Group: Create arrays when KEYS absent and not a reference
     */
//     @Test
//     void createArraysWhenKeysAbsentAndNotReference() {
//         JsonObject obj = new JsonObject();
//         obj.put("a", 1);
//         obj.put("b", 2);
//         Map.Entry<Object[], Object[]> entry = obj.asTwoArrays();
//         assertArrayEquals(new Object[] { "a", "b" }, entry.getKey(), "Keys must be in insertion order");
//         assertArrayEquals(new Object[] { 1, 2 }, entry.getValue(), "Values must correspond to the keys");
//         // internal hidden entries must now exist
//         assertTrue(obj.containsKey(KEYS), "JsonObject should now contain hidden KEYS entry");
//         assertTrue(obj.containsKey(ITEMS), "JsonObject should now contain hidden ITEMS entry");
//         assertSame(entry.getKey(), obj.get(KEYS), "Stored KEYS reference must be the same array");
//         assertSame(entry.getValue(), obj.get(ITEMS), "Stored ITEMS reference must be the same array");
//     }

    /**
     * Group: Do not recreate arrays when KEYS already present (second call)
     */
//     @Test
//     void doNotRecreateArraysWhenKeysAlreadyPresent() {
//         JsonObject obj = new JsonObject();
//         obj.put("x", 10);
//         obj.put("y", 20);
//         // first call creates the hidden arrays
//         Map.Entry<Object[], Object[]> first = obj.asTwoArrays();
//         // add a new entry after creation
//         obj.put("z", 30);
//         // second call must return the *same* arrays
//         Map.Entry<Object[], Object[]> second = obj.asTwoArrays();
//         assertSame(first.getKey(), second.getKey(), "Key array instance must be identical on second call");
//         assertSame(first.getValue(), second.getValue(), "Value array instance must be identical on second call");
//         // ensure the arrays still contain only the original entries
//         assertArrayEquals(new Object[] { "x", "y" }, first.getKey(), "Arrays must not include the later added entry");
//         assertArrayEquals(new Object[] { 10, 20 }, first.getValue(), "Arrays must not include the later added entry");
//     }

    /**
     * Group: Skip array creation when object is a reference (isReference() == true)
     */
//     @Test
//     void skipArrayCreationWhenReferenceTrue() {
//         // Subclass that forces isReference() to be true
//         class LocalRefJsonObject extends JsonObject {
// 
//             @Override
//             public boolean isReference() {
//                 return true;
//             }
//         }
//         JsonObject refObj = new LocalRefJsonObject();
//         refObj.put("p", "alpha");
//         Map.Entry<Object[], Object[]> entry = refObj.asTwoArrays();
//         // No hidden KEYS/ITEMS should have been created
//         assertFalse(refObj.containsKey(KEYS), "Reference object must not create KEYS entry");
//         assertFalse(refObj.containsKey(ITEMS), "Reference object must not create ITEMS entry");
//         // Both parts of the returned entry are null
//         assertNull(entry.getKey(), "Entry key must be null for reference object without stored arrays");
//         assertNull(entry.getValue(), "Entry value must be null for reference object without stored arrays");
//     }

    /**
     * Group: Skip array creation when KEYS already present but not a reference
     */
//     @Test
//     void skipArrayCreationWhenKeysAlreadyPresentButNotReference() {
//         JsonObject obj = new JsonObject();
//         obj.put("m", 5);
//         // first call creates hidden arrays
//         Map.Entry<Object[], Object[]> first = obj.asTwoArrays();
//         // second call should not recreate them
//         Map.Entry<Object[], Object[]> second = obj.asTwoArrays();
//         assertSame(first.getKey(), second.getKey(), "Key array must be the same instance on subsequent calls");
//         assertSame(first.getValue(), second.getValue(), "Value array must be the same instance on subsequent calls");
//     }

    /**
     * Group: Returned SimpleImmutableEntry is immutable
     */
//     @Test
//     void returnedEntryIsImmutable() {
//         JsonObject obj = new JsonObject();
//         obj.put("k1", "v1");
//         Map.Entry<Object[], Object[]> entry = obj.asTwoArrays();
//         // SimpleImmutableEntry throws UnsupportedOperationException on setValue
//         assertThrows(UnsupportedOperationException.class, () -> entry.setValue(new Object[0]), "Attempting to modify the immutable entry must throw");
//     }

    /**
     * Group: Null key and null value handling
     */
//     @Test
//     void nullKeyAndNullValueArePreserved() {
//         JsonObject obj = new JsonObject();
//         obj.put(null, null);
//         Map.Entry<Object[], Object[]> entry = obj.asTwoArrays();
//         assertEquals(1, entry.getKey().length, "Key array length must be 1");
//         assertEquals(1, entry.getValue().length, "Value array length must be 1");
//         assertNull(entry.getKey()[0], "Null key must be stored as null");
//         assertNull(entry.getValue()[0], "Null value must be stored as null");
//         // hidden entries must reference the same arrays
//         assertSame(entry.getKey(), obj.get(KEYS));
//         assertSame(entry.getValue(), obj.get(ITEMS));
//     }

    /**
     * Group: Non‑String key types are preserved
     */
//     @Test
//     void nonStringKeyTypesArePreserved() {
//         JsonObject obj = new JsonObject();
//         obj.put(123, "numeric");
//         obj.put(true, false);
//         Map.Entry<Object[], Object[]> entry = obj.asTwoArrays();
//         assertArrayEquals(new Object[] { 123, true }, entry.getKey(), "Integer and Boolean keys must be kept as their original types");
//         assertArrayEquals(new Object[] { "numeric", false }, entry.getValue(), "Corresponding values must be preserved");
//     }

    /**
     * Group: Arrays remain unchanged after map mutation
     */
//     @Test
//     void arraysSnapshotIsImmutableAfterMapMutation() {
//         JsonObject obj = new JsonObject();
//         obj.put("a", 1);
//         obj.put("b", 2);
//         Map.Entry<Object[], Object[]> entry = obj.asTwoArrays();
//         // mutate the map
//         obj.put("c", 3);
//         // the previously obtained arrays must stay unchanged
//         assertEquals(2, entry.getKey().length, "Snapshot array length must stay 2");
//         assertArrayEquals(new Object[] { "a", "b" }, entry.getKey(), "Snapshot keys must not include the later addition");
//         assertArrayEquals(new Object[] { 1, 2 }, entry.getValue(), "Snapshot values must not include the later addition");
//     }

    /**
     * Group: Reference object with pre‑existing KEYS entries returns stored arrays
     */
//     @Test
//     void referenceObjectWithPreExistingKeysItemsReturnsStoredArrays() {
//         class LocalRefJsonObject extends JsonObject {
// 
//             @Override
//             public boolean isReference() {
//                 return true;
//             }
//         }
//         LocalRefJsonObject obj = new LocalRefJsonObject();
//         // pre‑populate hidden entries with custom arrays
//         Object[] preKeys = new Object[] { "preKey" };
//         Object[] preItems = new Object[] { 42 };
//         obj.put(KEYS, preKeys);
//         obj.put(ITEMS, preItems);
//         Map.Entry<Object[], Object[]> entry = obj.asTwoArrays();
//         // The method must return the pre‑populated arrays unchanged
//         assertSame(preKeys, entry.getKey(), "Returned key array must be the pre‑populated instance");
//         assertSame(preItems, entry.getValue(), "Returned value array must be the pre‑populated instance");
//     }

    /**
     * Group: ClassCastException when KEYS entry is not an Object[]
     */
//     @Test
//     void classCastExceptionWhenKeysEntryIsNotArray() {
//         JsonObject obj = new JsonObject();
//         // corrupt the hidden KEYS entry with a non‑array value
//         obj.put(KEYS, "string-not-array");
//         // a valid empty array for ITEMS
//         obj.put(ITEMS, new Object[0]);
//         // The guard prevents creation of new arrays, then a cast is attempted.
//         assertThrows(ClassCastException.class, obj::asTwoArrays, "A non‑array KEYS value must cause ClassCastException");
//     }
}