package com.cedarsoftware.io;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonObject_entrySet_Test {

    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for each test
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        jsonObject = null;
    }

    /* --------------------------------------------------------------------- */
    @Test
    void entrySet_usesJsonStore_whenKeysAndItemsAreNull() {
        // arrange – populate the JsonObject via its public Map API
        jsonObject.put("first", 1);
        jsonObject.put("second", 2);
        jsonObject.put("third", 3);
        // act
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
        // assert – the set should reflect the underlying jsonStore
        assertThat(entrySet).hasSize(3);
        assertThat(entrySet).extracting(Map.Entry::getKey)
                .containsExactlyInAnyOrder("first", "second", "third");
        assertThat(entrySet).extracting(Map.Entry::getValue)
                .containsExactlyInAnyOrder(1, 2, 3);
        // verify that the entries behave like normal Map entries
        Map.Entry<Object, Object> entry = entrySet.stream()
                .filter(e -> "second".equals(e.getKey()))
                .findFirst()
                .orElseThrow();
        assertEquals(2, entry.getValue());
        // change the value via the entry and ensure the change is reflected in the map
        entry.setValue(20);
        assertEquals(20, jsonObject.get("second"));
    }

//     @Test
//     void entrySet_usesArrays_whenKeysAndItemsAreSet() {
//         // arrange – set parallel key/value arrays directly (package‑private access is allowed
//         // because the test lives in the same package)
//         Object[] keys = new Object[]{"alpha", "beta", "gamma"};
//         Object[] items = new Object[]{10, 20, 30};
//         jsonObject.keys = keys;
//         jsonObject.items = items;
//         // act
//         Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
//         // assert – the set is built from the arrays, not from jsonStore
//         assertThat(entrySet).hasSize(3);
//         // verify each entry reflects the corresponding array element
//         Map<Object, Object> expected = new LinkedHashMap<>();
//         expected.put("alpha", 10);
//         expected.put("beta", 20);
//         expected.put("gamma", 30);
//         assertThat(entrySet).containsExactlyInAnyOrderElementsOf(expected.entrySet());
//         // check equals / hashCode implementation of the generated entry
//         Map.Entry<Object, Object> betaEntry = entrySet.stream()
//                 .filter(e -> "beta".equals(e.getKey()))
//                 .findFirst()
//                 .orElseThrow();
//         assertTrue(betaEntry.equals(new AbstractMap.SimpleEntry<>("beta", 20)));
//         assertEquals(betaEntry.hashCode(),
//                 Objects.hashCode("beta") ^ Objects.hashCode(20));
//         // mutate a value via setValue and ensure the underlying array changes
//         Object old = betaEntry.setValue(200);
//         assertEquals(20, old);
//         // direct array check
//         assertEquals(200, items[1]);
//         // the entry now reports the new value
//         assertEquals(200, betaEntry.getValue());
//         // after mutation the entrySet should still contain the updated value
//         Map.Entry<Object, Object> refreshedBeta = entrySet.stream()
//                 .filter(e -> "beta".equals(e.getKey()))
//                 .findFirst()
//                 .orElseThrow();
//         assertEquals(200, refreshedBeta.getValue());
//     }

    @Test
    void entrySet_isEmptyWhenNoDataAndNoArrays() {
        // act
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();
        // assert
        assertTrue(entrySet.isEmpty(),
                "Entry set should be empty for a brand‑new JsonObject");
    }

    /**
     * 1. Keys & items arrays are present – basic behaviour **
     */
//     @Test
//     void entrySet_arrayBacked_basicSizeAndContent() {
//         // arrange
//         Object[] keys = {"first", "second"};
//         Object[] items = {100, 200};
//         jsonObject.keys = keys;
//         jsonObject.items = items;
//         // act
//         Set<Map.Entry<Object, Object>> set = jsonObject.entrySet();
//         // assert
//         assertThat(set).hasSize(2);
//         assertThat(set).extracting(Map.Entry::getKey).containsExactly("first", "second");
//         assertThat(set).extracting(Map.Entry::getValue).containsExactly(100, 200);
//     }

//     @Test
//     void entrySet_arrayBacked_getKeyAndGetValue() {
//         // arrange
//         Object[] keys = {"first", "second"};
//         Object[] items = {100, 200};
//         jsonObject.keys = keys;
//         jsonObject.items = items;
//         // act
//         Iterator<Map.Entry<Object, Object>> it = jsonObject.entrySet().iterator();
//         Map.Entry<Object, Object> e1 = it.next();
//         Map.Entry<Object, Object> e2 = it.next();
//         // assert
//         assertEquals("first", e1.getKey());
//         assertEquals(100, e1.getValue());
//         assertEquals("second", e2.getKey());
//         assertEquals(200, e2.getValue());
//     }

//     @Test
//     void entrySet_arrayBacked_setValueUpdatesArrayAndClearsHash() throws Exception {
//         // arrange
//         Object[] keys = {"first", "second"};
//         Object[] items = {100, 200};
//         jsonObject.keys = keys;
//         jsonObject.items = items;
//         // ensure hash is initially null
//         Field hashField = JsonObject.class.getDeclaredField("hash");
//         hashField.setAccessible(true);
//         assertNull(hashField.get(jsonObject));
//         // act
//         Map.Entry<Object, Object> first = jsonObject.entrySet().stream()
//                 .filter(e -> "first".equals(e.getKey()))
//                 .findFirst()
//                 .orElseThrow();
//         Object old = first.setValue(999);
//         // assert
//         assertEquals(100, old);
//         // underlying array changed
//         assertEquals(999, items[0]);
//         assertEquals(999, first.getValue());
//         // hash field must have been cleared (set to null)
//         assertNull(hashField.get(jsonObject));
//     }

//     @Test
//     void entrySet_arrayBacked_equalsAndHashCodeBehaviour() {
//         // arrange
//         Object[] keys = {"first", "second"};
//         Object[] items = {100, 200};
//         jsonObject.keys = keys;
//         jsonObject.items = items;
//         // act
//         Map.Entry<Object, Object> first = jsonObject.entrySet().stream()
//                 .filter(e -> "first".equals(e.getKey()))
//                 .findFirst()
//                 .orElseThrow();
//         // equals positive
//         assertTrue(first.equals(new AbstractMap.SimpleEntry<>("first", 100)));
//         // equals negative – different value
//         assertFalse(first.equals(new AbstractMap.SimpleEntry<>("first", 101)));
//         // equals negative – not a Map.Entry
//         assertFalse(first.equals("not an entry"));
//         // hashCode follows XOR rule
//         int expectedHash = Objects.hashCode("first") ^ Objects.hashCode(100);
//         assertEquals(expectedHash, first.hashCode());
//     }

    /**
     * 2. Empty keys/items arrays **
     */
//     @Test
//     void entrySet_arrayBacked_emptyArraysReturnsEmptySet() {
//         // arrange
//         jsonObject.keys = new Object[0];
//         jsonObject.items = new Object[0];
//         // act
//         Set<Map.Entry<Object, Object>> set = jsonObject.entrySet();
//         // assert
//         assertTrue(set.isEmpty());
//     }

//     @Test
//     void entrySet_arrayBacked_modifyingReturnedSetDoesNotAffectJsonObject() {
//         // arrange
//         jsonObject.keys = new Object[0];
//         jsonObject.items = new Object[0];
//         // act
//         Set<Map.Entry<Object, Object>> set = jsonObject.entrySet();
//         // attempt to add – should throw UnsupportedOperationException because the underlying
//         // Set implementation (LinkedHashSet) does not support add of new elements that are not
//         // part of the backing collection.
//         assertThrows(UnsupportedOperationException.class,
//                 () -> set.add(new AbstractMap.SimpleEntry<>("x", 1)));
//         // size of JsonObject must stay 0
//         assertEquals(0, jsonObject.size());
//     }

    /**
     * 3. Null elements inside keys/items arrays **
     */
//     @Test
//     void entrySet_arrayBacked_nullKeyAndValueHandling() {
//         // arrange
//         Object[] keys = {null, "notNull"};
//         Object[] items = {"valueNull", null};
//         jsonObject.keys = keys;
//         jsonObject.items = items;
//         // act
//         List<Map.Entry<Object, Object>> entries = new ArrayList<>(jsonObject.entrySet());
//         // assert first entry (null key)
//         Map.Entry<Object, Object> e0 = entries.get(0);
//         assertNull(e0.getKey());
//         assertEquals("valueNull", e0.getValue());
//         assertEquals(0 ^ Objects.hashCode("valueNull"), e0.hashCode());
//         // assert second entry (null value)
//         Map.Entry<Object, Object> e1 = entries.get(1);
//         assertEquals("notNull", e1.getKey());
//         assertNull(e1.getValue());
//         assertEquals(Objects.hashCode("notNull") ^ 0, e1.hashCode());
//         // setValue(null) on second entry
//         e1.setValue(null);
//         // underlying array updated
//         assertNull(items[1]);
//         // hash field cleared
//         Field hashField = JsonObject.class.getDeclaredField("hash");
//         hashField.setAccessible(true);
//         assertNull(hashField.get(jsonObject));
//     }

    /**
     * 4. Immutability of array‑backed Set **
     */
//     @Test
//     void entrySet_arrayBacked_removeDoesNotAffectJsonObject() {
//         // arrange
//         Object[] keys = {"k1", "k2"};
//         Object[] items = {1, 2};
//         jsonObject.keys = keys;
//         jsonObject.items = items;
//         Set<Map.Entry<Object, Object>> set = jsonObject.entrySet();
//         // act
//         boolean removed = set.removeIf(e -> "k1".equals(e.getKey()));
//         // assert
//         assertTrue(removed);
//         // JsonObject size still reflects original arrays (2)
//         assertEquals(2, jsonObject.size());
//     }

//     @Test
//     void entrySet_arrayBacked_addThrowsUnsupportedOperationException() {
//         // arrange
//         Object[] keys = {"k"};
//         Object[] items = {1};
//         jsonObject.keys = keys;
//         jsonObject.items = items;
//         Set<Map.Entry<Object, Object>> set = jsonObject.entrySet();
//         // act / assert
//         assertThrows(UnsupportedOperationException.class,
//                 () -> set.add(new AbstractMap.SimpleEntry<>("newKey", 99)));
//     }

    /**
     * 5. Order preservation **
     */
//     @Test
//     void entrySet_arrayBacked_preservesInsertionOrder() {
//         // arrange
//         Object[] keys = {"first", "second", "third"};
//         Object[] items = {10, 20, 30};
//         jsonObject.keys = keys;
//         jsonObject.items = items;
//         // act
//         Iterator<Map.Entry<Object, Object>> it = jsonObject.entrySet().iterator();
//         // assert order
//         assertEquals("first", it.next().getKey());
//         assertEquals("second", it.next().getKey());
//         assertEquals("third", it.next().getKey());
//         assertFalse(it.hasNext());
//     }

    /**
     * 6. Mismatched array lengths **
     */
//     @Test
//     void entrySet_arrayBacked_keysLongerThanItems_throwsArrayIndexOutOfBoundsException() {
//         // arrange
//         Object[] keys = {"k1", "k2", "k3"};
//         // shorter
//         Object[] items = {1, 2};
//         jsonObject.keys = keys;
//         jsonObject.items = items;
//         // act / assert – accessing entrySet should trigger OOB when it tries to read items[2]
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> {
//             // force iteration to hit the third entry
//             // size() itself may not trigger OOB, so iterate
//             jsonObject.entrySet().size();
//             for (Map.Entry<Object, Object> e : jsonObject.entrySet()) {
//                 // just iterate; the exception will be thrown during getValue()
//                 e.getValue();
//             }
//         });
//     }

//     @Test
//     void entrySet_arrayBacked_itemsLongerThanKeys_ignoresExtraItems() {
//         // arrange
//         Object[] keys = {"k1", "k2"};
//         // longer
//         Object[] items = {1, 2, 3, 4};
//         jsonObject.keys = keys;
//         jsonObject.items = items;
//         // act
//         Set<Map.Entry<Object, Object>> set = jsonObject.entrySet();
//         // assert only two entries (based on keys length)
//         assertThat(set).hasSize(2);
//         assertThat(set).extracting(Map.Entry::getKey).containsExactly("k1", "k2");
//         assertThat(set).extracting(Map.Entry::getValue).containsExactly(1, 2);
//     }

    /**
     * 7. Duplicate keys **
     */
//     @Test
//     void entrySet_arrayBacked_duplicateKeysBothPresent() {
//         // arrange
//         Object[] keys = {"dup", "dup"};
//         Object[] items = {1, 2};
//         jsonObject.keys = keys;
//         jsonObject.items = items;
//         // act
//         List<Map.Entry<Object, Object>> entries = new ArrayList<>(jsonObject.entrySet());
//         // assert both entries exist and are distinct objects
//         assertEquals(2, entries.size());
//         assertEquals("dup", entries.get(0).getKey());
//         assertEquals(1, entries.get(0).getValue());
//         assertEquals("dup", entries.get(1).getKey());
//         assertEquals(2, entries.get(1).getValue());
//         assertNotSame(entries.get(0), entries.get(1));
//     }

    /**
     * 8. Fallback to jsonStore when arrays are null **
     */
    @Test
    void entrySet_fallback_emptyJsonStoreReturnsEmptySet() {
        // both keys/items are null by default
        Set<Map.Entry<Object, Object>> set = jsonObject.entrySet();
        assertTrue(set.isEmpty());
    }

    @Test
    void entrySet_fallback_modificationsReflectAcrossViews() {
        // arrange
        jsonObject.put("alpha", "beta");
        jsonObject.put("gamma", "delta");
        // first view
        Set<Map.Entry<Object, Object>> view1 = jsonObject.entrySet();
        // remove an entry via view1
        view1.removeIf(e -> "alpha".equals(e.getKey()));
        // second view should see the change
        Set<Map.Entry<Object, Object>> view2 = jsonObject.entrySet();
        assertThat(view2).hasSize(1);
        assertThat(view2).extracting(Map.Entry::getKey).containsExactly("gamma");
    }

    @Test
    void entrySet_fallback_liveViewRemovalAffectsSize() {
        // arrange
        jsonObject.put("a", 1);
        jsonObject.put("b", 2);
        assertEquals(2, jsonObject.size());
        // act
        Set<Map.Entry<Object, Object>> set = jsonObject.entrySet();
        boolean removed = set.removeIf(e -> "a".equals(e.getKey()));
        // assert
        assertTrue(removed);
        assertEquals(1, jsonObject.size());
        assertFalse(jsonObject.containsKey("a"));
    }

    /**
     * 9. Parameterized test for null key/value handling (optional) **
     */
//     @ParameterizedTest
//     @ValueSource(strings = {"nullKey", "nullValue"})
//     void entrySet_parameterized_nullScenarios(String mode) throws Exception {
//         // arrange
//         Object[] keys = mode.equals("nullKey") ? new Object[]{null, "k"} : new Object[]{"k", "k2"};
//         Object[] items = mode.equals("nullValue") ? new Object[]{"v", null} : new Object[]{null, "v2"};
//         jsonObject.keys = keys;
//         jsonObject.items = items;
//         // act
//         List<Map.Entry<Object, Object>> entries = new ArrayList<>(jsonObject.entrySet());
//         // assert basic contract (size matches keys length)
//         assertEquals(keys.length, entries.size());
//         // specific checks
//         if (mode.equals("nullKey")) {
//             assertNull(entries.get(0).getKey());
//             assertEquals("v", entries.get(0).getValue());
//         } else {
//             assertEquals("k", entries.get(0).getKey());
//             assertNull(entries.get(0).getValue());
//         }
//     }
}