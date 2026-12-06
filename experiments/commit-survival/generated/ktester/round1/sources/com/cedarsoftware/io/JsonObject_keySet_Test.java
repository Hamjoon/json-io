package com.cedarsoftware.io;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for {@link JsonObject#keySet()}.
 *
 * The tests verify that the live view returned by {@code JsonObject.keySet()}
 * behaves like the view returned by {@link java.util.Map#keySet()} – i.e.
 * modifications through the set are reflected in the underlying map and
 * vice‑versa, the iteration order matches insertion order, and unsupported
 * operations throw the expected exceptions.
 */
@ExtendWith(MockitoExtension.class)
class JsonObject_keySet_Test {

    private JsonObject jsonObject;
    private Set<Object> keySet;

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for each test
        jsonObject = new JsonObject();
        // obtain the live view
        keySet = jsonObject.keySet();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        jsonObject = null;
        keySet = null;
    }

    @Test
    void keySet_isEmptyWhenJsonObjectIsNew() {
        assertThat(keySet).isEmpty();
        assertThat(jsonObject.size()).isZero();
    }

    @Test
    void keySet_reflectsInsertedEntries() {
        jsonObject.put("alpha", 1);
        jsonObject.put("beta", 2);
        jsonObject.put("gamma", 3);
        // The key set should contain exactly the inserted keys in insertion order.
        assertThat(keySet).hasSize(3).containsExactly("alpha", "beta", "gamma");
    }

    @Test
    void keySet_isLiveView_andRemovalAffectsJsonObject() {
        jsonObject.put("one", 1);
        jsonObject.put("two", 2);
        jsonObject.put("three", 3);
        // Remove a key via the set view.
        boolean removed = keySet.remove("two");
        assertThat(removed).isTrue();
        // The JsonObject map must no longer contain the removed entry.
        assertThat(jsonObject.containsKey("two")).isFalse();
        assertThat(jsonObject.size()).isEqualTo(2);
        assertThat(keySet).doesNotContain("two").containsExactly("one", "three");
    }

    @Test
    void keySet_modificationsAreReflectedBackToJsonObject() {
        // Add entries directly to the JsonObject.
        jsonObject.put("x", "X");
        jsonObject.put("y", "Y");
        // Remove via the set and then add a new key via the set's add operation.
        // Note: Set.add() on a Map.keySet() adds a mapping with a null value.
        boolean removed = keySet.remove("x");
        assertThat(removed).isTrue();
        // value will be null
        boolean added = keySet.add("z");
        assertThat(added).isTrue();
        // Verify the underlying JsonObject state.
        assertThat(jsonObject.containsKey("x")).isFalse();
        assertThat(jsonObject.containsKey("y")).isTrue();
        assertThat(jsonObject.containsKey("z")).isTrue();
        assertThat(jsonObject.get("z")).isNull();
        // Final view should match expected keys.
        assertThat(keySet).containsExactly("y", "z");
    }

    @Test
    void keySet_iterationOrderMatchesInsertionOrder() {
        jsonObject.put("first", 1);
        jsonObject.put("second", 2);
        jsonObject.put("third", 3);
        // Iterate and collect keys to verify order.
        StringBuilder sb = new StringBuilder();
        for (Object key : keySet) {
            sb.append(key).append(',');
        }
        // Expected order is the same as insertion order.
        assertThat(sb.toString()).isEqualTo("first,second,third,");
    }

    @Test
    void keySet_isEmptyAfterClear() {
        jsonObject.put("a", 1);
        jsonObject.put("b", 2);
        // remove all entries
        jsonObject.clear();
        assertThat(jsonObject.keySet()).isEmpty();
        assertThat(jsonObject.size()).isZero();
    }

    @Test
    void keySet_reflectsRemovalViaJsonObjectRemove() {
        jsonObject.put("one", 1);
        jsonObject.put("two", 2);
        jsonObject.put("three", 3);
        // remove directly from map
        jsonObject.remove("two");
        assertThat(keySet).containsExactly("one", "three");
    }

    @Test
    void keySet_allowsNullKey() {
        jsonObject.put(null, "nullValue");
        jsonObject.put("present", "yes");
        assertThat(keySet).containsExactly(null, "present");
        assertThat(jsonObject.get(null)).isEqualTo("nullValue");
    }

    @Test
    void keySet_liveViewAfterPut() {
        // Obtain the view first.
        Set<Object> earlyView = jsonObject.keySet();
        // Add entries after the view has been captured.
        jsonObject.put("a", 1);
        jsonObject.put("b", 2);
        // The previously obtained view must reflect the new keys.
        assertThat(earlyView).containsExactly("a", "b");
    }

    @Test
    void keySet_unsupportedAddOperation() {
        // Map.keySet() does not support add – it must throw UnsupportedOperationException.
        assertThatThrownBy(() -> keySet.add("newKey"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void keySet_unsupportedAddAllOperation() {
        assertThatThrownBy(() -> keySet.addAll(Arrays.asList("x", "y")))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void keySet_unsupportedRemoveAllOperation() {
        assertThatThrownBy(() -> keySet.removeAll(Collections.singleton("any")))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void keySet_unsupportedRetainAllOperation() {
        assertThatThrownBy(() -> keySet.retainAll(Collections.singleton("any")))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void keySet_iteratorIllegalState_beforeNext() {
        Iterator<Object> it = keySet.iterator();
        assertThatThrownBy(it::remove).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void keySet_iteratorIllegalState_doubleRemove() {
        jsonObject.put("x", 1);
        Iterator<Object> it = keySet.iterator();
        // first element
        it.next();
        // legal removal
        it.remove();
        assertThatThrownBy(it::remove).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void keySet_nullCollectionArguments_containsAll() {
        assertThatThrownBy(() -> keySet.containsAll(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void keySet_nullCollectionArguments_removeAll() {
        assertThatThrownBy(() -> keySet.removeAll(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void keySet_nullCollectionArguments_retainAll() {
        assertThatThrownBy(() -> keySet.retainAll(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void keySet_nullCollectionArguments_toArray() {
        // Cast null to Object[] to disambiguate the overloaded toArray methods.
        assertThatThrownBy(() -> keySet.toArray((Object[]) null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void keySet_sizeAfterRemovalViaKeySet() {
        jsonObject.put("alpha", 1);
        jsonObject.put("beta", 2);
        // Remove through the set view.
        assertThat(keySet.remove("alpha")).isTrue();
        // After removal only one entry should remain.
        assertThat(jsonObject.size()).isEqualTo(1);
        assertThat(keySet).containsExactly("beta");
    }
}