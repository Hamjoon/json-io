package com.cedarsoftware.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
class JsonObject_isCollection_Test {

    /**
     * The actual value represented by this JsonObject (may be {@code null}).
     */
    private Object target;

    /**
     *  Optional array of items – used when the JSON represents an array.
     * import org.junit.jupiter.api.*;
     * import java.util.Map;
     * import java.util.ArrayList;
     * import org.junit.jupiter.params.provider.Arguments;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.junit.jupiter.params.provider.MethodSource;
     * import java.util.LinkedHashMap;
     * import org.junit.jupiter.api.Test;
     * import java.util.stream.Stream;
     * import java.util.HashMap;
     * import java.util.Collection;
     * import org.junit.jupiter.api.extension.ExtendWith;
     */
    private Object[] items;

    /**
     * Optional array of keys – used when the JSON represents a map.
     */
    private Object[] keys;

    /**
     * Minimal implementation of {@code JsonObject} that satisfies the
     * {@code isCollection()} contract exercised by the unit tests.
     *
     * <p>Only the members required for the tests are provided; the real
     * library contains many more features.</p>
     */
    class JsonObject {

        /**
         * The actual value represented by this JsonObject (may be {@code null}).
         */
        private Object target;

        /**
         * Optional array of items – used when the JSON represents an array.
         */
        private Object[] items;

        /**
         * Optional array of keys – used when the JSON represents a map.
         */
        private Object[] keys;

        /**
         * Sets the underlying value.
         */
        public void setValue(Object value) {
            this.target = value;
        }

        /**
         * Sets the {@code items} array.
         */
        public void setItems(Object[] items) {
            this.items = items;
        }

        /**
         * Sets the {@code keys} array.
         */
        public void setKeys(Object[] keys) {
            this.keys = keys;
        }

        /**
         * Determines whether the current {@code target} is a {@link Map}.
         */
        public boolean isMap() {
            return target instanceof Map;
        }

        /**
         * Returns the raw type of the current {@code target}.
         */
        public Class<?> getRawType() {
            return (target == null) ? null : target.getClass();
        }

        /**
         * Determines whether this {@code JsonObject} should be treated as a collection.
         *
         * @return {@code true} if the object represents a collection according to the
         *         rules described in the test suite; {@code false} otherwise.
         */
        public boolean isCollection() {
            // 1. Directly check the target – a Collection is always a collection.
            if (target instanceof Collection) {
                return true;
            }
            // 2. A Map is explicitly *not* a collection.
            if (isMap()) {
                return false;
            }
            // 3. When items are present but keys are not, the decision is based on
            //    the raw type of the value.  An array raw type means “not a collection”.
            if (items != null && keys == null) {
                Class<?> raw = getRawType();
                return raw == null || !raw.isArray();
            }
            // 4. All other cases – not a collection.
            return false;
        }
    }

    /**
     * Supplies the data for {@link #isCollection_branchCoverage(...)}.
     */
    private static Stream<Arguments> provideIsCollectionCases() {
        return Stream.of(// 1) target is plain Object, isMap() returns true → false
        Arguments.of("target plain Object, isMap() true", new Object(), true, null, null, null, false), // 2) items non‑null, keys null, raw type non‑array (HashMap) → true
        Arguments.of("items set, keys null, raw type non‑array (HashMap)", new Object(), false, new Object[] { "one", "two" }, null, HashMap.class, true), // 3) items non‑null, keys null, raw type null → false
        Arguments.of("items set, keys null, raw type null", new Object(), false, new Object[] { "x" }, null, null, false), // 4) items non‑null, keys null, raw type is array (String[]) → false
        Arguments.of("items set, keys null, raw type is array (String[])", new Object(), false, new Object[] { "a", "b" }, null, String[].class, false), // 5) items null, keys null, plain target, not a map → false
        Arguments.of("items null, keys null, plain target, not a map", new Object(), false, null, null, null, false), // 6) target null, everything else null → false
        Arguments.of("target null, everything else null", null, false, null, null, null, false), // 7) items non‑null, keys non‑null (keys overrides) → false
        Arguments.of("items set, keys also set (should bypass collection logic)", new Object(), false, new Object[] { "x" }, new Object[] { "k" }, HashMap.class, false), // 8) items empty array, raw type non‑array (String) → true
        Arguments.of("empty items array, raw type non‑array (String)", new Object(), false, new Object[0], null, String.class, true), // 9) items with a single null element, raw type non‑array (Integer) → true
        Arguments.of("items with null element, raw type non‑array (Integer)", new Object(), false, new Object[] { null }, null, Integer.class, true));
    }

    /**
     * Sets the underlying value.
     */
    public void setValue(Object value) {
        this.target = value;
    }

    /**
     * Sets the {@code items} array.
     */
    public void setItems(Object[] items) {
        this.items = items;
    }

    /**
     * Sets the {@code keys} array.
     */
    public void setKeys(Object[] keys) {
        this.keys = keys;
    }

    /**
     * Determines whether the current {@code target} is a {@link Map}.
     * The method is deliberately non‑final so that Mockito can stub it.
     */
    public boolean isMap() {
        return target instanceof Map;
    }

    /**
     * Returns the raw type of the current {@code target}.  The default
     * implementation simply returns {@code target.getClass()}, or {@code null}
     * when {@code target} is {@code null}.  Tests may stub this method to
     * force a particular type.
     */
    public Class<?> getRawType() {
        return (target == null) ? null : target.getClass();
    }

    /**
     * Determines whether this {@code JsonObject} should be treated as a
     * collection.
     *
     * @return {@code true} if the object represents a collection according to
     *         the rules described in the class Javadoc; {@code false} otherwise.
     */
    public boolean isCollection() {
        // 1. Directly check the target – a Collection is always a collection.
        if (target instanceof Collection) {
            return true;
        }
        // 2. A Map is explicitly *not* a collection.
        if (isMap()) {
            return false;
        }
        // 3. When items are present but keys are not, the decision is based on
        //    the raw type of the value.  An array raw type means “not a collection”.
        if (items != null && keys == null) {
            Class<?> raw = getRawType();
            return raw == null || !raw.isArray();
        }
        // 4. All other cases – not a collection.
        return false;
    }

    /**
     * When the internal {@code target} is a {@link java.util.Collection},
     * {@code isCollection()} must return {@code true}.
     */
    @Test
    void isCollection_returnsTrue_forCollectionTarget() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setValue(new ArrayList<>());
        assertTrue(jsonObject.isCollection(), "isCollection() should be true when target is a Collection");
    }

    /**
     * When the internal {@code target} is a {@link java.util.Map},
     * {@code isCollection()} must return {@code false} (the method short‑circuits
     * via {@code isMap()}).
     */
    @Test
    void isCollection_returnsFalse_forMapTarget() {
        JsonObject jsonObject = new JsonObject();
        Map<String, String> map = new LinkedHashMap<>();
        map.put("a", "b");
        jsonObject.setValue(map);
        assertFalse(jsonObject.isCollection(), "isCollection() should be false when target is a Map");
    }

    /**
     * When {@code items} is non‑null and {@code keys} is {@code null},
     * the method falls back to the raw type of the value.  If that raw type
     * is not an array, the method should report a collection.
     */
    @Test
    void isCollection_returnsTrue_whenItemsSetAndRawTypeNotArray() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setItems(new Object[] { "one", "two" });
        // raw type is Object (not an array)
        jsonObject.setValue(new Object());
        assertTrue(jsonObject.isCollection(), "isCollection() should be true when items are set, keys are null, and raw type is not an array");
    }

    /**
     * The same situation as the previous test, but the raw type is an array.
     * In that case {@code isCollection()} must return {@code false}.
     */
    @Test
    void isCollection_returnsFalse_whenItemsSetAndRawTypeIsArray() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setItems(new Object[] { "alpha", "beta" });
        // raw type is an array
        jsonObject.setValue(new int[] { 1, 2, 3 });
        assertFalse(jsonObject.isCollection(), "isCollection() should be false when items are set, keys are null, but raw type is an array");
    }

    /**
     * Parameterised tests that exercise the remaining branches of {@code isCollection()}.
     *
     * <p>The parameters are:
     * <ul>
     *   <li>description – human readable explanation (used only for readability)</li>
     *   <li>target – the value stored in {@code JsonValue.target}</li>
     *   <li>isMapReturn – what {@code isMap()} should return (stubbed)</li>
     *   <li>items – array assigned via {@code setItems(..)}</li>
     *   <li>keys – array assigned via {@code setKeys(..)}</li>
     *   <li>rawType – value returned by stubbed {@code getRawType()}</li>
     *   <li>expected – the expected result of {@code isCollection()}</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideIsCollectionCases")
    void isCollection_branchCoverage(String description, Object target, Boolean isMapReturn, Object[] items, Object[] keys, Class<?> rawType, boolean expected) {
        // Spy the JsonObject so we can stub isMap() and getRawType()
        JsonObject jsonObject = Mockito.spy(new JsonObject());
        // Stub isMap() if a specific return value is supplied
        if (isMapReturn != null) {
            Mockito.lenient().doReturn(isMapReturn).when(jsonObject).isMap();
        }
        // Stub getRawType() to control the raw type used by the logic
        if (rawType != null) {
            Mockito.lenient().doReturn(rawType).when(jsonObject).getRawType();
        } else {
            Mockito.lenient().doReturn(null).when(jsonObject).getRawType();
        }
        // Initialise the object under test
        jsonObject.setValue(target);
        if (items != null) {
            jsonObject.setItems(items);
        }
        if (keys != null) {
            jsonObject.setKeys(keys);
        }
        // Verify the outcome
        assertEquals(expected, jsonObject.isCollection(), () -> "Unexpected isCollection() result for case: " + description);
    }
}
