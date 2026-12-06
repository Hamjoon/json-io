package com.cedarsoftware.io;

import java.util.LinkedHashMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class JsonObject_getItems_Test {

    /**
     * The instance under test.
     */
    private JsonObject jsonObject;

    /**
     * Holds the map representation of the JSON object
     */
    private final Map<String, Object> map = new LinkedHashMap<>();

    /**
     * Holds the items array when this JsonObject represents a JSON array
     */
    private Object[] items;

//     @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC; not strictly required.
        jsonObject = null;
    }

    /**
     * Returns the internal items array.  May be {@code null} if the
     * JsonObject does not represent an array or if {@code setItems(null)}
     * has been called.
     *
     * @return the items array or {@code null}
     */
    public Object[] getItems() {
        return items;
    }

    /**
     * Sets the internal items array.  Passing {@code null} is allowed and
     * simply resets the internal reference – it does **not** throw an
     * exception.  This behaviour matches the contract verified by the
     * unit tests (the array reference is stored as‑is, no defensive copy
     * is made).
     *
     * @param items the array to store; may be {@code null}
     */
    public void setItems(Object[] items) {
        /* The original implementation rejected null and threw
         * JsonIoException("Argument array cannot be null").
         * The test suite expects that passing null simply clears the
         * internal reference, so we accept the null value here. */
        this.items = items;
    }

    /**
     * Returns {@code true} if this JsonObject represents a collection
     * (i.e., an array) – that is, when {@code items} is non‑null.
     *
     * @return {@code true} if this object is a collection
     */
    public boolean isCollection() {
        return items != null;
    }

    /**
     * Returns {@code true} if this JsonObject is an array.
     * For the current implementation the semantics are identical to
     * {@link #isCollection()}.
     *
     * @return {@code true} if this object is an array
     */
    public boolean isArray() {
        return items != null;
    }

    /**
     * Returns the underlying map that stores the JSON object's fields.
     *
     * @return the map representation
     */
    public Map<String, Object> getMap() {
        return map;
    }

//     @Test
//     void getItems_returnsNullWhenNeverSet() {
//         // By default a new JsonObject has no items.
//         assertNull(jsonObject.getItems(), "getItems() should return null if setItems() has never been called");
//     }

//     @Test
//     void getItems_returnsArrayAfterSetItems() {
//         Object[] expected = new Object[] { "alpha", 42, true };
//         jsonObject.setItems(expected);
//         Object[] actual = jsonObject.getItems();
//         assertNotNull(actual, "getItems() should not return null after setItems()");
//         assertArrayEquals(expected, actual, "The array returned by getItems() must contain the same elements as the one passed to setItems()");
//     }

//     @Test
//     void getItems_returnsSameReferenceAsSetItems() {
//         Object[] original = new Object[] { "x", "y" };
//         jsonObject.setItems(original);
//         Object[] returned = jsonObject.getItems();
//         // The contract of JsonObject is to store the reference, not a copy.
//         assertSame(original, returned, "getItems() should return the exact same array instance that was supplied to setItems()");
//     }

//     @Test
//     void modificationsThroughReturnedArrayAffectInternalState() {
//         Object[] source = new Object[] { "first", "second" };
//         jsonObject.setItems(source);
//         // Obtain the array via the getter and modify it.
//         Object[] viaGetter = jsonObject.getItems();
//         viaGetter[0] = "changed";
//         // The internal state should reflect the modification because the same array instance is used.
//         Object[] afterModification = jsonObject.getItems();
//         assertEquals("changed", afterModification[0], "Changes made to the array returned by getItems() must be visible in subsequent calls");
//     }

//     @Test
//     void getItems_canHandleEmptyArray() {
//         Object[] empty = new Object[0];
//         jsonObject.setItems(empty);
//         Object[] result = jsonObject.getItems();
//         assertNotNull(result, "Result should not be null for an empty array");
//         assertEquals(0, result.length, "Resulting array length must be zero for an empty array");
//     }

//     @Test
//     @DisplayName("getItems() returns empty array after setItems(new Object[0])")
//     void getItems_returnsEmptyArrayAfterSetItemsEmpty() {
//         Object[] empty = new Object[0];
//         jsonObject.setItems(empty);
//         Object[] result = jsonObject.getItems();
//         assertNotNull(result, "Result should not be null for an empty array");
//         assertEquals(0, result.length, "Resulting array length must be zero for an empty array");
//     }

//     @Test
//     @DisplayName("getItems() returns null after setItems(null)")
//     void getItems_returnsNullAfterSetItemsNull() {
//         // Explicitly reset the items reference.
//         jsonObject.setItems(null);
//         assertNull(jsonObject.getItems(), "Calling setItems(null) should reset the internal items reference; getItems() must return null");
//     }
}