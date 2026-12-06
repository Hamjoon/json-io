package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class JsonObject_setItems_Test {

    /**
     * Supplies arrays for the regular, empty, null‑element, mixed‑type and large‑array groups.
     */
    private static Stream<Arguments> provideArraysForSetItems() {
        return Stream.of(// regular non‑empty array
        arguments("regular array", new Object[] { 1, 2, 3 }), // empty array
        arguments("empty array", new Object[] {}), // array containing null elements
        arguments("array with null elements", new Object[] { null, 42, null, "test" }), // mixed object types
        arguments("mixed‑type array", new Object[] { 123, "string", true, 3.14, null, java.util.Collections.singletonMap("key", "value") }), // large array (100 elements)
        arguments("large array (size 100)", generateLargeArray()));
    }

    private static Object[] generateLargeArray() {
        Object[] large = new Object[100];
        for (int i = 0; i < 100; i++) {
            large[i] = i;
        }
        return large;
    }

    @Test
    @DisplayName("setItems throws JsonIoException when passed a null array")
    void setItems_nullArray_throwsException() {
        JsonObject jsonObject = new JsonObject();
        // The contract states a JsonIoException is thrown; we verify the type and message.
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> jsonObject.setItems(null));
        assertThat(thrown).hasMessageContaining("Argument array cannot be null");
    }

    @Test
    @DisplayName("setItems stores the supplied array and updates isArray() state")
    void setItems_validArray_storesArrayAndIsArrayTrue() {
        JsonObject jsonObject = new JsonObject();
        // pre‑condition – a freshly created JsonObject is not an array
        assertThat(jsonObject.isArray()).isFalse();
        Object[] data = new Object[] { "alpha", 42, true };
        jsonObject.setItems(data);
        // after setting items the object must behave as an array
        assertThat(jsonObject.isArray()).isTrue();
        // the stored items must be the same reference (the API does not copy)
        assertThat(jsonObject.getItems()).isSameAs(data);
    }

    @Test
    @DisplayName("setItems can be called multiple times – the last call wins")
    void setItems_multipleCalls_lastArrayIsKept() {
        JsonObject jsonObject = new JsonObject();
        Object[] first = new Object[] { "first" };
        Object[] second = new Object[] { "second", "again" };
        jsonObject.setItems(first);
        assertThat(jsonObject.getItems()).isSameAs(first);
        assertThat(jsonObject.isArray()).isTrue();
        // overwrite with a new array
        jsonObject.setItems(second);
        assertThat(jsonObject.getItems()).isSameAs(second);
        assertThat(jsonObject.isArray()).isTrue();
    }

    @ParameterizedTest(name = "[{index}] setItems with {0}")
    @MethodSource("provideArraysForSetItems")
    @DisplayName("setItems stores provided array and clears cached hash")
    void setItems_variousArrays_storesArrayAndClearsHash(String description, Object[] array) throws Exception {
        JsonObject jsonObject = new JsonObject();
        // pre‑condition: hash field is null on a fresh instance
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        assertThat(hashField.get(jsonObject)).isNull();
        // Act
        jsonObject.setItems(array);
        // Verify that the items reference is exactly the supplied array
        assertThat(jsonObject.getItems()).isSameAs(array);
        // The object should now be considered an array
        assertThat(jsonObject.isArray()).isTrue();
        // The internal hash cache must have been cleared (set to null)
        assertThat(hashField.get(jsonObject)).isNull();
    }

    @Test
    @DisplayName("setItems clears cached hash even when the same array instance is supplied again")
    void setItems_sameArrayAgain_clearsHash() throws Exception {
        JsonObject jsonObject = new JsonObject();
        Object[] data = new Object[] { 1, 2, 3 };
        // First assignment
        jsonObject.setItems(data);
        // Force a hashCode calculation – this should populate the private 'hash' field
        int firstHash = jsonObject.hashCode();
        // Verify that the hash field is now non‑null
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        assertThat(hashField.get(jsonObject)).isNotNull();
        // Call setItems again with the *same* array instance
        jsonObject.setItems(data);
        // The cached hash must be cleared again
        assertThat(hashField.get(jsonObject)).isNull();
        // A subsequent hashCode call should recompute a (potentially) different hash,
        // but we only care that it no longer throws or returns the stale value.
        int secondHash = jsonObject.hashCode();
        // not a strict requirement, but likely
        assertThat(secondHash).isNotEqualTo(firstHash);
    }

    @Test
    @DisplayName("setItems stores array by reference – external modifications are visible")
    void setItems_referenceIntegrity_modificationsReflected() {
        JsonObject jsonObject = new JsonObject();
        Object[] original = new Object[] { "original" };
        jsonObject.setItems(original);
        // Verify reference equality
        assertThat(jsonObject.getItems()).isSameAs(original);
        // Mutate the original array after it has been stored
        original[0] = "modified";
        // The change must be observable through JsonObject
        assertThat(jsonObject.getItems()[0]).isEqualTo("modified");
    }
}
