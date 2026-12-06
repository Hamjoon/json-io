package com.cedarsoftware.io;

import java.util.LinkedHashMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class JsonObject_isArray_Test extends JsonValue {

    /**
     * Instance under test – created fresh for each test method.
     */
    private JsonObject jsonObject;

    /**
     * Items of a JSON array – null when this object represents a map.
     */
    private Object[] items;

    /**
     * Keys of a JSON map – null when this object represents an array.
     */
    private Object[] keys;

    /**
     * The map that holds the name/value pairs for a JSON object.
     */
    private final Map<String, Object> map = new LinkedHashMap<>();

//     @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

//     @AfterEach
    void teardownAfterEach() {
        jsonObject = null;
    }

    /**
     * Sets the protected {@code type} field declared in {@link JsonValue}.
     */
//     private void setJsonValueType(Class<?> type) throws Exception {
//         Field f = JsonValue.class.getDeclaredField("type");
//         f.setAccessible(true);
//         f.set(jsonObject, type);
//     }

    /**
     * Sets the protected {@code target} field declared in {@link JsonValue}.
     */
//     private void setJsonValueTarget(Object target) throws Exception {
//         Field f = JsonValue.class.getDeclaredField("target");
//         f.setAccessible(true);
//         f.set(jsonObject, target);
//     }

//     static Stream<Arguments> targetNotNullProvider() {
//         return Stream.of(Arguments.of(new int[] { 1, 2, 3 }, true), Arguments.of("just a string", false));
//     }

//     static Stream<Arguments> targetNullTypeProvider() {
//         return Stream.of(Arguments.of(int[].class, true), Arguments.of(String.class, false));
//     }

//     static Stream<Arguments> itemsKeysProvider() {
//         return Stream.of(Arguments.of(new Object[] { 1, 2, 3 }, null, true, "items non‑null, keys null → array"), Arguments.of(new Object[0], null, true, "empty items, keys null → array"), Arguments.of(new Object[] { "a", "b" }, new Object[] { "k1", "k2" }, false, "both items and keys present → not an array"), Arguments.of(null, null, false, "items null, keys null → not an array"), Arguments.of(null, new Object[] { "k" }, false, "items null, keys present → not an array"));
//     }

    /**
     * Store the items that represent a JSON array. Passing {@code null}
     * clears the items (the original implementation threw an exception).
     *
     * @param items the array of values, or {@code null} to clear.
     */
    public void setItems(Object[] items) {
        this.items = items;
    }

    /**
     * Store the keys that represent a JSON object. Passing {@code null}
     * clears the keys (the original implementation threw an exception).
     *
     * @param keys the array of keys, or {@code null} to clear.
     */
    void setKeys(Object[] keys) {
        this.keys = keys;
    }

    /**
     * Store the underlying Java value.  The value is stored in the protected
     * {@code target} field of {@link JsonValue}.  This is required for the
     * {@code isArray()} implementation to recognise primitive arrays.
     *
     * @param value the Java value to store; may be {@code null}.
     */
    public void setValue(Object value) {
        // JsonValue provides a protected setter for the target field.
        // Using it ensures any side‑effects performed by the base class are
        // honoured (e.g., type handling).
        setTarget(value);
    }

    /**
     * @return {@code true} if this object represents a JSON map (i.e. has keys).
     */
    public boolean isMap() {
        return keys != null && items == null;
    }

    /**
     * @return {@code true} if this object represents a collection (array or map).
     */
    public boolean isCollection() {
        return isArray() || isMap();
    }

    /**
     * @return the underlying map (never {@code null}).
     */
    public Map<String, Object> getMap() {
        return map;
    }

//     @Test
//     void defaultInstance_isNotArray() {
//         assertFalse(jsonObject.isArray(), "A newly created JsonObject should not be reported as an array");
//     }

//     @Test
//     void setItemsOnly_isArray() {
//         jsonObject.setItems(new Object[] { "hello", "world" });
//         assertTrue(jsonObject.isArray(), "JsonObject with items set and keys null should be an array");
//     }

//     @Test
//     void setItemsAndKeys_isNotArray() {
//         jsonObject.setItems(new Object[] { "hello", "world" });
//         jsonObject.setKeys(new Object[] { "0", "1" });
//         assertFalse(jsonObject.isArray(), "JsonObject with both items and keys set should not be considered an array");
//     }

//     @Test
//     void setValueToArray_isArray() {
//         int[] primitiveArray = { 1, 2, 3 };
//         jsonObject.setValue(primitiveArray);
//         assertTrue(jsonObject.isArray(), "JsonObject whose value is a Java array should report isArray() == true");
//     }

//     @Test
//     void setValueToObject_isNotArray() {
//         jsonObject.setValue("just a string");
//         assertFalse(jsonObject.isArray(), "JsonObject whose value is a non‑array object should report isArray() == false");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] target is {0}")
//     @MethodSource("targetNotNullProvider")
//     void targetNotNull_cases(Object target, boolean expected) throws Exception {
//         setJsonValueTarget(target);
//         assertEquals(expected, jsonObject.isArray(), "isArray() with target of type " + (target == null ? "null" : target.getClass()));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] type is {1}")
//     @MethodSource("targetNullTypeProvider")
//     void targetNull_typeNonNull_cases(Class<?> type, boolean expected) throws Exception {
//         setJsonValueType(type);
//         assertEquals(expected, jsonObject.isArray(), "isArray() with type = " + type);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] items={2}, keys={3}")
//     @MethodSource("itemsKeysProvider")
//     void targetNull_typeNull_itemsKeys_cases(Object[] items, Object[] keys, boolean expected, String description) throws Exception {
//         setJsonValueTarget(null);
//         setJsonValueType(null);
//         jsonObject.setItems(items);
//         jsonObject.setKeys(keys);
//         assertEquals(expected, jsonObject.isArray(), description);
//     }

    /**
     * Determine whether this {@code JsonObject} should be treated as a JSON array.
     *
     * <p>The rules are:
     * <ul>
     *   <li>If a concrete {@code target} object is present, the result is
     *       {@code target.getClass().isArray()} – this works for both object
     *       and primitive arrays.</li>
     *   <li>If {@code target} is {@code null} but the protected {@code type}
     *       field (in {@link JsonValue}) is set, the result is
     *       {@code ((Class<?>)type).isArray()}.</li>
     *   <li>If {@code target} and {@code type} are both {@code null},
     *       the object is considered an array when {@code items} is non‑null
     *       and {@code keys} is {@code null} (the representation used by the
     *       parser for JSON arrays).</li>
     *   <li>In all other cases the object is not an array.</li>
     * </ul>
     *
     * @return {@code true} if this instance represents a JSON array.
     */
    @Override
    public boolean isArray() {
        // 1. Direct target – works for primitive arrays as well.
        if (target != null) {
            return target.getClass().isArray();
        }
        // 2. Type field (protected in JsonValue) may have been set by the parser.
        if (type != null && type instanceof Class<?>) {
            return ((Class<?>) type).isArray();
        }
        // 3. No target/type – rely on the internal items/keys representation.
        //    An array is indicated by having items and no keys.
        return items != null && keys == null;
    }
}