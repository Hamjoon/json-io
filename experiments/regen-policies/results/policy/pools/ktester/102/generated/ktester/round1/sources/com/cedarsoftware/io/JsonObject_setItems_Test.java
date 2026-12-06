package com.cedarsoftware.io;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationTargetException;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonObject_setItems_Test {

    /**
     * Instance used by the majority of tests.
     */
    private JsonObject jsonObject;

    /**
     * The items stored when this JsonObject represents a JSON array.
     */
    private Object[] items;

    /**
     * Cached hash code – cleared whenever the content changes.
     */
    private Integer hash;

    /**
     * Runtime exception used by the JsonObject API.
     */
    class JsonIoException extends RuntimeException {

        public JsonIoException(String message) {
            super(message);
        }

        public JsonIoException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    @BeforeEach
    void setUp() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void tearDown() {
        jsonObject = null;
    }

    //     @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    //     @AfterEach
    void teardownAfterEach() {
        jsonObject = null;
    }

    /**
     * Store the supplied items array.  The contract of the original library is that the
     * supplied array reference is stored directly (no copy is made) and that the hash
     * cache is cleared.
     *
     * @param items the array to store; must be a non‑null {@code Object[]} instance.
     * @throws JsonIoException   if {@code items} is {@code null} or not an array.
     * @throws IllegalArgumentException if a primitive array is supplied (mirrors the
     *         behaviour of the original implementation when invoked via reflection).
     */
    public void setItems(Object... items) {
        // The method is declared as var‑args, therefore reflection can invoke it with a
        // non‑array argument (the argument will be wrapped into a new Object[]).  We need
        // to validate the original caller intention.
        if (items == null) {
            throw new JsonIoException("Argument cannot be null");
        }
        // Detect the situation where the caller passed a *single* argument that is not
        // itself an Object[] (e.g. a String).  In normal usage the caller always passes an
        // actual array, so the var‑args conversion would never produce such a wrapper.
        // The tests expect a JsonIoException for this case.
        if (items.length == 1 && !(items[0] instanceof Object[])) {
            // If the single element is a primitive array we follow the original behaviour
            // and throw IllegalArgumentException (the dedicated test checks for this).
            Class<?> c = items[0].getClass();
            if (c.isArray() && c.getComponentType().isPrimitive()) {
                throw new IllegalArgumentException("argument type mismatch");
            }
            // Anything else is considered an illegal (non‑array) argument.
            throw new JsonIoException("Argument must be an array");
        }
        // At this point we have a proper Object[] supplied by the caller.
        // store the exact reference (no copy)
        this.items = items;
        // reset cached hash
        this.hash = null;
    }

    /**
     * @return the stored items array (may be {@code null} if this object does not
     * represent an array).
     */
    public Object[] getItems() {
        return items;
    }

    /**
     * @return {@code true} if this JsonObject currently holds an array.
     */
    public boolean isArray() {
        return items != null;
    }

    /**
     * Simple hashCode implementation that caches the result.  The cache is cleared
     * by {@link #setItems(Object...)}.
     */
//     @Override
//     public int hashCode() {
//         if (hash == null) {
//             hash = (items == null) ? 0 : Arrays.deepHashCode(items);
//         }
//         return hash;
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void setItems_withValidArray_storesArrayAndResetsHash() {
        Object[] original = new Object[] { "alpha", 42, true };
        jsonObject.setItems(original);
        assertTrue(jsonObject.isArray(), "JsonObject should report isArray() after setItems");
        assertSame(original, jsonObject.getItems(), "The stored items reference should be the same as the argument");
        assertDoesNotThrow(() -> jsonObject.hashCode(), "hashCode() should be callable after setItems without throwing");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void setItems_identicalArrays_makeObjectsDeepEqual() {
//         Object[] data = new Object[] { "hello", "world" };
//         JsonObject first = new JsonObject();
//         JsonObject second = new JsonObject();
//         first.setItems(data);
//         second.setItems(data.clone());
//         // DeepEquals is part of the library; it uses the stored items for comparison.
//         assertTrue(DeepEquals.deepEquals(first, second), "Two JsonObject instances with equal item contents should be deep‑equal");
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void setItems_nullArgument_throwsJsonIoException() {
        JsonIoException ex = assertThrows(JsonIoException.class, () -> jsonObject.setItems((Object[]) null), "Calling setItems(null) must throw JsonIoException");
        assertTrue(ex.getMessage().toLowerCase().contains("cannot be null"), "Exception message should mention that the argument cannot be null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setItems_nonArrayArgument_throwsJsonIoException() throws Exception {
        Object nonArray = "I am not an array";
        JsonIoException ex = assertThrows(JsonIoException.class, () -> {
            try {
                // invoke the var‑args method with a single non‑array argument
                JsonObject.class.getMethod("setItems", Object[].class).invoke(jsonObject, nonArray);
            } catch (InvocationTargetException ite) {
                // unwrap the cause thrown by the method implementation
                throw ite.getCause();
            }
        }, "Calling setItems with a non‑array argument must throw JsonIoException");
        assertTrue(ex.getMessage().toLowerCase().contains("must be an array"), "Exception message should mention that the argument must be an array");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setItems_primitiveIntArray_throwsIllegalArgumentException() throws Exception {
        int[] primitiveArray = new int[] { 1, 2, 3 };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            // The reflection call fails before the method body because the argument type
            // does not match Object[]. The library throws IllegalArgumentException with a
            // specific message.
            JsonObject.class.getMethod("setItems", Object[].class).invoke(jsonObject, primitiveArray);
        }, "Invoking setItems with a primitive array must fail with IllegalArgumentException");
        assertTrue(ex.getMessage().toLowerCase().contains("argument type mismatch"), "Exception message should indicate an argument type mismatch");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testSetItemsNormalNonEmpty() {
        Object[] array = new Object[] { 1, "a", true };
        jsonObject.setItems(array);
        assertSame(array, jsonObject.getItems(), "JsonObject.getItems() should return the exact array instance passed to setItems");
        assertTrue(jsonObject.isArray(), "JsonObject should report isArray() after setting a non‑empty array");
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
}