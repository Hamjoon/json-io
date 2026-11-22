package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.DeepEquals;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.InvocationTargetException;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonObject_setItems_Test {

    /**
     * Instance used by the majority of tests.
     */
    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        jsonObject = null;
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setItems_withValidArray_storesArrayAndResetsHash() {
        Object[] original = new Object[] { "alpha", 42, true };
        // Act
        jsonObject.setItems(original);
        // Assert – the object reports itself as an array
        assertTrue(jsonObject.isArray(), "JsonObject should report isArray() after setItems");
        // The internal items are the same reference (the contract does not copy)
        assertSame(original, jsonObject.getItems(), "The stored items reference should be the same as the argument");
        // hash must be cleared – a newly constructed JsonObject has hash == null,
        // and calling hashCode() after setItems should compute a fresh value.
        // We verify that calling hashCode() does not throw and returns a value.
        assertDoesNotThrow(() -> jsonObject.hashCode(), "hashCode() should be callable after setItems without throwing");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setItems_identicalArrays_makeObjectsDeepEqual() {
        Object[] data = new Object[] { "hello", "world" };
        JsonObject first = new JsonObject();
        JsonObject second = new JsonObject();
        first.setItems(data);
        // clone to ensure different reference but same content
        second.setItems(data.clone());
        assertTrue(DeepEquals.deepEquals(first, second), "Two JsonObject instances with equal item contents should be deep‑equal");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setItems_nullArgument_throwsJsonIoException() {
        JsonIoException ex = assertThrows(JsonIoException.class, () -> jsonObject.setItems(null), "Calling setItems(null) must throw JsonIoException");
        assertTrue(ex.getMessage().contains("cannot be null"), "Exception message should mention that the argument cannot be null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setItems_nonArrayArgument_throwsJsonIoException() {
        // The method signature requires Object[], but we can bypass compile‑time checking
        // by using reflection to invoke it with a non‑array argument.
        Object nonArray = "I am not an array";
        JsonIoException ex = assertThrows(JsonIoException.class, () -> {
            try {
                // Use reflection to call the method with an illegal argument type.
                JsonObject.class.getMethod("setItems", Object[].class).invoke(jsonObject, nonArray);
            } catch (InvocationTargetException ite) {
                // The underlying method throws JsonIoException – rethrow its cause
                throw ite.getCause();
            }
        }, "Calling setItems with a non‑array argument must throw JsonIoException");
        assertTrue(ex.getMessage().contains("must be an array"), "Exception message should mention that the argument must be an array");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setItems_primitiveIntArray_throwsJsonIoException() {
        int[] primitiveArray = new int[] { 1, 2, 3 };
        JsonIoException ex = assertThrows(JsonIoException.class, () -> {
            try {
                // The method expects Object[], so we need to cast via reflection.
                JsonObject.class.getMethod("setItems", Object[].class).invoke(jsonObject, primitiveArray);
            } catch (InvocationTargetException ite) {
                // The underlying method throws JsonIoException – rethrow its cause
                throw ite.getCause();
            }
        }, "Calling setItems with a primitive array must throw JsonIoException");
        assertTrue(ex.getMessage().contains("must be an array"), "Exception message should mention that the argument must be an array");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testSetItemsNormalNonEmpty() {
        // input: [1, "a", true]
        Object[] array = new Object[] { 1, "a", true };
        // Act
        jsonObject.setItems(array);
        // Assert – the same reference is stored
        assertSame(array, jsonObject.getItems(), "JsonObject.getItems() should return the exact array instance passed to setItems");
        // The object must report that it represents an array
        assertTrue(jsonObject.isArray(), "JsonObject should report isArray() after setting a non‑empty array");
        // hashCode must be callable and produce a value (hash field is reset internally)
        assertDoesNotThrow(() -> jsonObject.hashCode(), "Calling hashCode() after setItems should not throw");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testSetItemsNormalEmpty() {
        Object[] empty = new Object[0];
        jsonObject.setItems(empty);
        assertSame(empty, jsonObject.getItems(), "JsonObject.getItems() should return the exact empty array instance passed to setItems");
        assertTrue(jsonObject.isArray(), "Even an empty array should make isArray() return true");
        assertEquals(0, jsonObject.getItems().length, "Stored array length must be 0");
        assertDoesNotThrow(() -> jsonObject.hashCode(), "hashCode() must be callable after setting an empty array");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testSetItemsArrayContainingNullElements() {
        Object[] withNulls = new Object[] { null, null };
        jsonObject.setItems(withNulls);
        assertSame(withNulls, jsonObject.getItems(), "Array containing nulls must be stored unchanged");
        assertTrue(jsonObject.isArray(), "Object with null elements should still be reported as an array");
        assertEquals(2, jsonObject.getItems().length, "Length of stored array must match input length");
        assertNull(jsonObject.getItems()[0], "First element should be null");
        assertNull(jsonObject.getItems()[1], "Second element should be null");
        assertDoesNotThrow(() -> jsonObject.hashCode(), "hashCode() must not throw even when items contain nulls");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testSetItemsWithNullArray() {
        JsonIoException ex = assertThrows(JsonIoException.class, () -> jsonObject.setItems(null), "Calling setItems(null) must throw JsonIoException");
        assertTrue(ex.getMessage().contains("cannot be null"), "Exception message should mention that the argument cannot be null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testSetItemsWithNonArrayObjectViaReflection() {
        // Using reflection to bypass compile‑time type checking
        Object nonArray = "I am not an array";
        JsonIoException ex = assertThrows(JsonIoException.class, () -> {
            try {
                JsonObject.class.getMethod("setItems", Object[].class).invoke(jsonObject, nonArray);
            } catch (InvocationTargetException ite) {
                // The underlying method throws JsonIoException – rethrow its cause
                throw ite.getCause();
            }
        }, "Calling setItems with a non‑array argument must throw JsonIoException");
        assertTrue(ex.getMessage().contains("must be an array"), "Exception message should mention that the argument must be an array");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testSetItemsWithPrimitiveArrayViaReflection() {
        // Primitive int[] cannot be passed to a method expecting Object[]
        int[] primitiveArray = new int[] { 1, 2, 3 };
        // Reflection will detect the type mismatch before the method body runs,
        // resulting in IllegalArgumentException.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> JsonObject.class.getMethod("setItems", Object[].class).invoke(jsonObject, primitiveArray), "Invoking setItems with a primitive array must fail with IllegalArgumentException");
        assertTrue(ex.getMessage().contains("argument type mismatch"), "Exception message should indicate an argument type mismatch");
    }
}
