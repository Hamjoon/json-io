package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.function.BiConsumer;

@ExtendWith(MockitoExtension.class)
class JsonObject_keySet_Test {

    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    private static Stream<Arguments> nullKeysProvider() {
        return Stream.of(// 1. delegate to jsonStore.keySet() – live view
        Arguments.of("Delegate to jsonStore.keySet() – live view with entries 1 and 2", (Consumer<JsonObject>) jo -> {
            jo.put(1, "one");
            jo.put(2, "two");
        }, (BiConsumer<JsonObject, Set<Object>>) (jo, set) -> {
            // the set should contain the two keys
            assertThat(set).containsExactlyInAnyOrder(1, 2).hasSize(2);
            // it must be the live view returned by JsonObject.keySet()
            assertThat(set).isSameAs(jo.keySet());
            // mutating the set must affect the JsonObject
            set.remove(2);
            assertThat(jo.containsKey(2)).isFalse();
            assertThat(jo.size()).isEqualTo(1);
        }), // 2. removal from map reflected in previously obtained set
        Arguments.of("Live view reflects removal performed on the map after set acquisition", (Consumer<JsonObject>) jo -> {
            jo.put(1, "one");
            jo.put(2, "two");
        }, (BiConsumer<JsonObject, Set<Object>>) (jo, set) -> {
            jo.remove(2);
            assertThat(set).doesNotContain(2);
            assertThat(set).containsExactlyInAnyOrder(1);
        }), // 3. empty map returns empty set
        Arguments.of("Empty JsonObject (no keys array, no map entries) yields empty set", (Consumer<JsonObject>) jo -> {
        }, // no setup required – leave JsonObject empty
        (BiConsumer<JsonObject, Set<Object>>) (jo, set) -> assertThat(set).isEmpty()));
    }

    private static Stream<Arguments> nonNullKeysProvider() {
        return Stream.of(// 1. snapshot from keys array, order preserved
        Arguments.of("Snapshot from keys array ['a','b','c'] preserving order", (Consumer<JsonObject>) jo -> {
            Object[] keys = new Object[] { "a", "b", "c" };
            jo.setKeys(keys);
        }, (BiConsumer<JsonObject, Set<Object>>) (jo, set) -> {
            assertThat(set).isInstanceOf(LinkedHashSet.class).containsExactly("a", "b", "c").hasSize(3);
            // mutating the snapshot must not affect the underlying map
            set.remove("a");
            assertThat(set).doesNotContain("a");
            // no map entries
            assertThat(jo.entrySet()).isEmpty();
        }), // 2. keys array masks jsonStore entries
        Arguments.of("Keys array ['x','y'] masks jsonStore entry ['z'->'zvalue']", (Consumer<JsonObject>) jo -> {
            jo.setKeys(new Object[] { "x", "y" });
            jo.put("z", "zvalue");
        }, (BiConsumer<JsonObject, Set<Object>>) (jo, set) -> {
            assertThat(set).isInstanceOf(LinkedHashSet.class).containsExactly("x", "y").doesNotContain("z").hasSize(2);
        }), // 3. snapshot remains unchanged after jsonStore mutation
        Arguments.of("Snapshot ['p','q'] remains unchanged after adding ['r'->'rvalue'] to jsonStore", (Consumer<JsonObject>) jo -> {
            jo.setKeys(new Object[] { "p", "q" });
        }, (BiConsumer<JsonObject, Set<Object>>) (jo, set) -> {
            assertThat(set).containsExactly("p", "q");
            jo.put("r", "rvalue");
            // the previously obtained set must stay unchanged
            assertThat(set).containsExactly("p", "q");
        }));
    }

    @Test
    void keySet_returnsSetFromKeysArray_whenKeysIsNotNull() {
        // GIVEN – a JsonObject with an explicit keys array
        Object[] keys = new Object[] { "alpha", "beta", "gamma" };
        jsonObject.setKeys(keys);
        // WHEN
        Set<Object> result = jsonObject.keySet();
        // THEN – the set contains exactly the elements from the array, preserving order
        assertThat(result).isInstanceOf(LinkedHashSet.class).containsExactly("alpha", "beta", "gamma").hasSize(3);
        // The returned set must be a *new* collection; mutating it must not affect the internal map.
        result.remove("alpha");
        assertThat(result).doesNotContain("alpha");
        // The underlying jsonStore is still empty because we never put anything into it.
        assertThat(jsonObject.entrySet()).isEmpty();
    }

    @Test
    void keySet_returnsMapKeySet_whenKeysIsNull() {
        // GIVEN – a JsonObject without a keys array, populated via put()
        jsonObject.put("one", 1);
        jsonObject.put("two", 2);
        jsonObject.put("three", 3);
        // WHEN
        Set<Object> result = jsonObject.keySet();
        // THEN – the set is the view of jsonStore.keySet()
        Set<Object> expected = new HashSet<>(Arrays.asList("one", "two", "three"));
        assertThat(result).isSameAs(jsonObject.keySet()).containsExactlyInAnyOrderElementsOf(expected).hasSize(3);
        // Mutating the returned set must affect the underlying map (standard Map view behaviour)
        result.remove("two");
        assertThat(jsonObject.containsKey("two")).isFalse();
        assertThat(jsonObject.size()).isEqualTo(2);
    }

    @Test
    void keySet_isEmptyWhenNoKeysAndNoMapEntries() {
        // GIVEN – a freshly constructed JsonObject (keys == null, jsonStore empty)
        // WHEN
        Set<Object> result = jsonObject.keySet();
        // THEN
        assertThat(result).isEmpty();
    }

    /**
     * Group: {@code keySet} when the internal {@code keys} array is {@code null}.
     *
     * <p>Three cases are exercised:
     * <ol>
     *   <li>Delegation to {@code jsonStore.keySet()} – the returned set is a live view.</li>
     *   <li>The live view reflects removals performed directly on the map.</li>
     *   <li>When the map is empty the returned set is empty.</li>
     * </ol>
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("nullKeysProvider")
//     void keySet_whenKeysArrayIsNull(String description, Consumer<JsonObject> setup, Consumer<Set<Object>> assertions) {
//         // GIVEN
//         setup.accept(jsonObject);
//         // WHEN
//         Set<Object> result = jsonObject.keySet();
//         // THEN
//         assertions.accept(jsonObject, result);
//     }

    /**
     * Group: {@code keySet} when the internal {@code keys} array is <strong>not</strong> {@code null}.
     *
     * <p>Three cases are exercised:
     * <ol>
     *   <li>The returned set is a {@link LinkedHashSet} snapshot of the {@code keys} array,
     *       preserving insertion order.</li>
     *   <li>The snapshot ignores any entries that might exist in {@code jsonStore}.</li>
     *   <li>Mutating the underlying map after the snapshot does not affect the already‑obtained set.</li>
     * </ol>
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("nonNullKeysProvider")
//     void keySet_whenKeysArrayIsNotNull(String description, Consumer<JsonObject> setup, Consumer<Set<Object>> assertions) {
//         // GIVEN
//         setup.accept(jsonObject);
//         // WHEN
//         Set<Object> result = jsonObject.keySet();
//         // THEN
//         assertions.accept(jsonObject, result);
//     }
}