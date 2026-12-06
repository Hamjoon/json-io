import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Array;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonObject_hashCode_Test {

    class BadKey {

        @Override
        public int hashCode() {
            throw new IllegalStateException("bad key");
        }
    }

//     class BadKey {

        @Override
        public int hashCode() {
            throw new IllegalStateException("bad key");
        }
    }

    /**
     * Helper that mimics the private {@code JsonObject.hashCode(Object,Map)} logic.
     */
    private static int deepArrayHash(Object array, Map<Object, Integer> seen) {
        if (array == null) {
            return 0;
        }
        // Guard against cycles
        if (seen.containsKey(array)) {
            return seen.get(array);
        }
        int result = 1;
        // provisional value to break cycles
        seen.put(array, result);
        int length = Array.getLength(array);
        for (int i = 0; i < length; i++) {
            Object element = Array.get(array, i);
            int elementHash;
            if (element != null && element.getClass().isArray()) {
                elementHash = deepArrayHash(element, seen);
            } else {
                elementHash = Objects.hashCode(element);
            }
            result = (31 * result) + elementHash;
        }
        seen.put(array, result);
        return result;
    }

    /**
     * Computes the expected hash code using the same algorithm as {@link JsonObject#hashCode()}.
     */
//     private static int expectedHash(JsonObject obj) {
//         int result = 1;
//         Object[] keys = obj.getKeys();
//         if (keys != null) {
//             result = (31 * result) + deepArrayHash(keys, new IdentityHashMap<>());
//         }
//         Object[] items = obj.getItems();
//         if (items != null) {
//             result = (31 * result) + deepArrayHash(items, new IdentityHashMap<>());
//         }
//         if (!obj.isEmpty()) {
//             // JsonObject implements Map, so entrySet() reflects the internal jsonStore.
//             result = (31 * result) + obj.entrySet().hashCode();
//         }
//         return result;
//     }

//     @Test
//     void hashCodeEmptyObject() {
//         JsonObject obj = new JsonObject();
//         int actual = obj.hashCode();
//         int expected = expectedHash(obj);
//         assertEquals(expected, actual, "Hash code for an empty JsonObject should match the algorithm");
//         assertEquals(1, actual, "Empty JsonObject should have hash code 1");
//     }

//     @Test
//     void hashCodeWithItemsOnly() {
//         JsonObject obj = new JsonObject();
//         obj.setItems(new Object[] { "alpha", 42, null });
//         int actual = obj.hashCode();
//         int expected = expectedHash(obj);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void hashCodeWithKeysOnly() {
//         JsonObject obj = new JsonObject();
//         obj.setKeys(new Object[] { "k1", "k2", "k3" });
//         int actual = obj.hashCode();
//         int expected = expectedHash(obj);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void hashCodeWithMapEntries() {
//         JsonObject obj = new JsonObject();
//         obj.put("one", 1);
//         obj.put("two", "second");
//         obj.put("three", true);
//         int actual = obj.hashCode();
//         int expected = expectedHash(obj);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void hashCodeCachingBehaviour() {
//         JsonObject obj = new JsonObject();
//         obj.put("a", 10);
//         obj.setItems(new Object[] { "x", "y" });
//         // computes and caches
//         int first = obj.hashCode();
//         // should return cached value
//         int second = obj.hashCode();
//         assertEquals(first, second, "Subsequent calls must return the cached hash code");
//         // Mutate after caching – the hash must stay the same because it is cached
//         obj.put("b", 20);
//         int afterMutation = obj.hashCode();
//         assertEquals(first, afterMutation, "Hash code must remain unchanged after mutation because it is cached");
//     }

//     @Test
//     void hashCodeWithAllComponents() {
//         JsonObject obj = new JsonObject();
//         obj.setKeys(new Object[] { "kA", "kB" });
//         obj.setItems(new Object[] { new int[] { 1, 2 }, "value" });
//         obj.put("extra", 99);
//         int actual = obj.hashCode();
//         int expected = expectedHash(obj);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void hashCodeKeysOnlySingleElement() {
//         JsonObject obj = new JsonObject();
//         obj.setKeys(new Object[] { "a" });
//         int actual = obj.hashCode();
//         // keys hash = deepArrayHash(["a"]) = 31*1 + Objects.hashCode("a") = 31*1 + 97 = 128
//         // result = 31*1 + 128 = 159
//         assertEquals(159, actual, "Hash with keys=['a'] must be 159");
//         assertEquals(expectedHash(obj), actual);
//     }

//     @Test
//     void hashCodeItemsOnlySingleElement() {
//         JsonObject obj = new JsonObject();
//         obj.setItems(new Object[] { 1 });
//         int actual = obj.hashCode();
//         // items hash = deepArrayHash([1]) = 31*1 + Objects.hashCode(1) = 31*1 + 1 = 32
//         // result = 31*1 + 32 = 32
//         assertEquals(32, actual, "Hash with items=[1] must be 32");
//         assertEquals(expectedHash(obj), actual);
//     }

//     @Test
//     void hashCodeKeysAndItemsBothSingleElement() {
//         JsonObject obj = new JsonObject();
//         obj.setKeys(new Object[] { "a" });
//         obj.setItems(new Object[] { 1 });
//         int actual = obj.hashCode();
//         // after keys: 159, after items: 31*159 + 32 = 4961
//         assertEquals(4961, actual, "Hash with keys=['a'] and items=[1] must be 4961");
//         assertEquals(expectedHash(obj), actual);
//     }

//     @Test
//     void hashCodeJsonStoreNonEmpty() {
//         JsonObject obj = new JsonObject();
//         // map entry only
//         obj.put("x", "y");
//         int actual = obj.hashCode();
//         // We compare with the expected algorithm; exact numeric value is not asserted here.
//         assertEquals(expectedHash(obj), actual);
//     }

//     @Test
//     void hashCodeAllComponentsPopulated() {
//         JsonObject obj = new JsonObject();
//         obj.setKeys(new Object[] { "a" });
//         obj.setItems(new Object[] { 1 });
//         obj.put("x", "y");
//         int actual = obj.hashCode();
//         // Expected value from description: 153 792
//         assertEquals(153792, actual, "Hash with keys, items and a map entry must be 153792");
//         assertEquals(expectedHash(obj), actual);
//     }

//     @Test
//     void hashCodeCachingAfterMutation() {
//         JsonObject obj = new JsonObject();
//         obj.setKeys(new Object[] { "a" });
//         // computes and caches (should be 159)
//         int first = obj.hashCode();
//         assertEquals(159, first, "First hash computation must be 159");
//         // Mutate after caching – hash must stay the same
//         obj.put("newKey", "newValue");
//         int second = obj.hashCode();
//         assertEquals(first, second, "Hash code must remain cached after mutation");
//     }

//     @Test
//     void hashCodeKeysArrayContainingNull() {
//         JsonObject obj = new JsonObject();
//         obj.setKeys(new Object[] { null });
//         int actual = obj.hashCode();
//         // deepArrayHash([null]) = 31*1 + 0 = 31
//         // result = 31*1 + 31 = 62
//         assertEquals(62, actual, "Hash with keys=[null] must be 62");
//         assertEquals(expectedHash(obj), actual);
//     }

//     @Test
//     void hashCodeEmptyKeysAndEmptyItemsArrays() {
//         JsonObject obj = new JsonObject();
//         // non‑null empty array
//         obj.setKeys(new Object[] {});
//         // non‑null empty array
//         obj.setItems(new Object[] {});
//         int actual = obj.hashCode();
//         // deepArrayHash(empty) = 1
//         // after keys: 31*1 + 1 = 32
//         // after items: 31*32 + 1 = 993
//         assertEquals(993, actual, "Hash with empty keys and empty items arrays must be 993");
//         assertEquals(expectedHash(obj), actual);
//     }

//     @Test
//     void hashCodeJsonStoreKeyThrowsException() {
//         JsonObject obj = new JsonObject();
//         // A key whose hashCode() always throws IllegalStateException
//         class BadKey {
// 
//             @Override
//             public int hashCode() {
//                 throw new IllegalStateException("bad key");
//             }
//         }
//         obj.put(new BadKey(), "value");
//         // The exception should propagate out of JsonObject.hashCode()
//         IllegalStateException ex = assertThrows(IllegalStateException.class, obj::hashCode, "hashCode() must propagate exception from a map key's hashCode()");
//         assertEquals("bad key", ex.getMessage());
//     }

//     @ParameterizedTest(name = "[{index}] keys={0}, items={1} → expected={2}")
//     @CsvSource({ // format: keysDescription, itemsDescription, expectedHash
//     // keys only
//     // items only
//     // both
//     // completely empty (already covered, but kept for completeness)
//     "'a', '', 159", "'', 1, 32", "'a', 1, 4961", "'', '', 1" })
//     void hashCodeParameterized(String keysDesc, String itemsDesc, int expected) {
//         JsonObject obj = new JsonObject();
//         if (!keysDesc.isEmpty()) {
//             obj.setKeys(new Object[] { keysDesc });
//         }
//         if (!itemsDesc.isEmpty()) {
//             // itemsDesc may be a number; we parse it as Integer
//             Object item = itemsDesc.matches("-?\\d+") ? Integer.valueOf(itemsDesc) : itemsDesc;
//             obj.setItems(new Object[] { item });
//         }
//         int actual = obj.hashCode();
//         assertEquals(expected, actual, "Parameterized hash mismatch");
//         assertEquals(expectedHash(obj), actual);
//     }
}