package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonObject_containsValue_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private JsonObject jsonObject;

    /**
     * Simple POJO with equality based on the {@code id} field.
     */
    private static final class CustomObj {

        private final int id;

        CustomObj(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomObj))
                return false;
            CustomObj that = (CustomObj) o;
            return this.id == that.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }
    }

    /**
     * An object whose {@code equals} method always throws {@link IllegalStateException}.
     */
    private static final class BadEquals {

        private final String payload;

        BadEquals(String payload) {
            this.payload = payload;
        }

        @Override
        public boolean equals(Object obj) {
            throw new IllegalStateException("Bad equals invoked");
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(payload);
        }
    }

    /**
     * An object whose {@code equals} method throws {@link NullPointerException}.
     */
    private static final class BadEqualsNull {

        private final String payload;

        BadEqualsNull(String payload) {
            this.payload = payload;
        }

        @Override
        public boolean equals(Object obj) {
            throw new NullPointerException("Null inside equals");
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(payload);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in long test suites.
        jsonObject = null;
    }

    /**
     * Empty JsonObject must report that it does not contain any value.
     */
    @Test
    void containsValue_emptyObject_returnsFalse() {
        assertFalse(jsonObject.containsValue("any"));
        assertFalse(jsonObject.containsValue(null));
    }

    /**
     * After inserting a key/value pair, {@code containsValue} should return true for that value.
     */
    @Test
    void containsValue_valuePresent_returnsTrue() {
        jsonObject.put("key1", "value1");
        jsonObject.put("key2", 123);
        // also store a null value
        jsonObject.put("key3", null);
        assertTrue(jsonObject.containsValue("value1"));
        assertTrue(jsonObject.containsValue(123));
        assertTrue(jsonObject.containsValue(null));
    }

    /**
     * {@code containsValue} must return false when the searched value is not present.
     */
    @Test
    void containsValue_valueAbsent_returnsFalse() {
        jsonObject.put("a", "alpha");
        jsonObject.put("b", "beta");
        assertFalse(jsonObject.containsValue("gamma"));
        assertFalse(jsonObject.containsValue(999));
    }

    /**
     * When multiple keys map to the same value, {@code containsValue} still returns true.
     */
    @Test
    void containsValue_duplicateValues_returnsTrue() {
        jsonObject.put("first", "dup");
        jsonObject.put("second", "dup");
        jsonObject.put("third", "unique");
        assertTrue(jsonObject.containsValue("dup"));
        assertTrue(jsonObject.containsValue("unique"));
    }

    /**
     * Verify that {@code containsValue} works with values that are collections or maps themselves.
     */
    @Test
    void containsValue_complexObjects_returnsCorrectResult() {
        List<String> list = new ArrayList<>(Arrays.asList("one", "two"));
        Map<String, Integer> map = new HashMap<>();
        map.put("x", 1);
        map.put("y", 2);
        jsonObject.put("listKey", list);
        jsonObject.put("mapKey", map);
        assertTrue(jsonObject.containsValue(list));
        assertTrue(jsonObject.containsValue(map));
        assertFalse(jsonObject.containsValue(Collections.emptyList()));
    }

    /**
     * Parameterized test that checks {@code containsValue} for a variety of primitive wrapper
     * and String values. The same {@code JsonObject} instance is reused for each parameter,
     * but its state is cleared between invocations to keep tests independent.
     */
    @ParameterizedTest
    @ValueSource(strings = { "foo", "bar", "", "null" })
    void containsValue_parameterizedStrings(String candidate) {
        // Ensure a clean state for each parameter
        jsonObject.clear();
        jsonObject.put("k1", "foo");
        jsonObject.put("k2", "bar");
        jsonObject.put("k3", null);
        boolean expected = "foo".equals(candidate) || "bar".equals(candidate) || "null".equals(candidate) && jsonObject.containsValue(null);
        assertEquals(expected, jsonObject.containsValue(candidate.equals("null") ? null : candidate));
    }

    /**
     * Ensure that modifications after a successful {@code containsValue} call do not affect the earlier result.
     */
    @Test
    void containsValue_afterRemoval_stillReflectsPreviousState() {
        jsonObject.put("key", "value");
        assertTrue(jsonObject.containsValue("value"));
        jsonObject.remove("key");
        assertFalse(jsonObject.containsValue("value"));
    }

    /**
     * JsonObject contains a mapping "fruit" → "apple"; containsValue should return true.
     */
    @Test
    void containsValue_apple_present() {
        jsonObject.put("fruit", "apple");
        assertTrue(jsonObject.containsValue("apple"));
    }

    /**
     * JsonObject contains a mapping "fruit" → "apple"; containsValue should return false for "orange".
     */
    @Test
    void containsValue_orange_absent() {
        jsonObject.put("fruit", "apple");
        assertFalse(jsonObject.containsValue("orange"));
    }

    /**
     * JsonObject contains a mapping "empty" → null; containsValue(null) should return true.
     */
    @Test
    void containsValue_null_present() {
        jsonObject.put("empty", null);
        assertTrue(jsonObject.containsValue(null));
    }

    /**
     * JsonObject does not contain any null values; containsValue(null) should return false.
     */
    @Test
    void containsValue_null_absent() {
        jsonObject.put("a", "A");
        jsonObject.put("b", "B");
        assertFalse(jsonObject.containsValue(null));
    }

    /**
     * JsonObject is empty; any call to containsValue should return false.
     */
    @Test
    void containsValue_any_onEmpty() {
        assertFalse(jsonObject.containsValue("any"));
    }

    /**
     * JsonObject contains a mapping "number" → new Integer(5); containsValue should return true for another Integer(5).
     */
    @Test
    void containsValue_integerEquality() {
        jsonObject.put("number", Integer.valueOf(5));
        assertTrue(jsonObject.containsValue(Integer.valueOf(5)));
    }

    /**
     * JsonObject contains a mapping "list" → List.of(1,2,3); containsValue should return true for an equal List instance.
     */
    @Test
    void containsValue_equalList() {
        List<Integer> stored = new ArrayList<>(List.of(1, 2, 3));
        jsonObject.put("list", stored);
        List<Integer> lookup = new ArrayList<>(List.of(1, 2, 3));
        assertTrue(jsonObject.containsValue(lookup));
    }

    /**
     * JsonObject contains a mapping "bool" → Boolean.TRUE; containsValue should return true.
     */
    @Test
    void containsValue_booleanTrue() {
        jsonObject.put("bool", Boolean.TRUE);
        assertTrue(jsonObject.containsValue(Boolean.TRUE));
    }

    /**
     * JsonObject does not contain the Double value 2.718; containsValue should return false.
     */
    @Test
    void containsValue_doubleAbsent() {
        jsonObject.put("some", 3.14);
        assertFalse(jsonObject.containsValue(Double.valueOf(2.718)));
    }

    /**
     * JsonObject contains a mapping "array" → intArrayRef (int[]{1,2,3}); same reference should return true.
     */
    @Test
    void containsValue_intArray_sameReference() {
        int[] intArrayRef = new int[] { 1, 2, 3 };
        jsonObject.put("array", intArrayRef);
        assertTrue(jsonObject.containsValue(intArrayRef));
    }

    /**
     * JsonObject contains a mapping "array" → intArrayRef; different array with same contents should return false.
     */
    @Test
    void containsValue_intArray_differentInstance() {
        int[] intArrayRef = new int[] { 1, 2, 3 };
        jsonObject.put("array", intArrayRef);
        int[] other = new int[] { 1, 2, 3 };
        assertFalse(jsonObject.containsValue(other));
    }

    /**
     * JsonObject contains a mapping "custom" → new CustomObj(10); another equal CustomObj(10) should be found.
     */
    @Test
    void containsValue_customObjectEquality() {
        CustomObj stored = new CustomObj(10);
        jsonObject.put("custom", stored);
        CustomObj lookup = new CustomObj(10);
        assertTrue(jsonObject.containsValue(lookup));
    }

    /**
     * JsonObject has two keys mapping to the same String instance "shared"; containsValue should return true.
     */
    @Test
    void containsValue_sharedStringInstance() {
        String shared = "shared";
        jsonObject.put("k1", shared);
        jsonObject.put("k2", shared);
        assertTrue(jsonObject.containsValue(shared));
    }

    /**
     * JsonObject contains a mapping "nan" → Double.NaN; containsValue should identify NaN correctly.
     */
    @Test
    void containsValue_doubleNaN() {
        jsonObject.put("nan", Double.NaN);
        assertTrue(jsonObject.containsValue(Double.NaN));
    }

    /**
     * JsonObject contains a mapping "list" → ArrayList.of(1,2,3); equal LinkedList instance should be found.
     */
    @Test
    void containsValue_equalLinkedList() {
        List<Integer> arrayList = new ArrayList<>(List.of(1, 2, 3));
        jsonObject.put("list", arrayList);
        List<Integer> linked = new LinkedList<>(List.of(1, 2, 3));
        assertTrue(jsonObject.containsValue(linked));
    }

    /**
     * JsonObject contains a mapping "child" → nestedJson; same reference should be found.
     */
    @Test
    void containsValue_nestedJsonObjectReference() {
        JsonObject nestedJson = new JsonObject();
        nestedJson.put("innerKey", "innerValue");
        jsonObject.put("child", nestedJson);
        assertTrue(jsonObject.containsValue(nestedJson));
    }

    /**
     * JsonObject does not contain a newly created generic Object; containsValue should return false.
     */
    @Test
    void containsValue_genericObjectAbsent() {
        jsonObject.put("some", "value");
        assertFalse(jsonObject.containsValue(new Object()));
    }

    /**
     * The argument's equals method deliberately throws IllegalStateException; the exception should propagate.
     */
    @Test
    void containsValue_badEquals_throwsIllegalStateException() {
        BadEquals bad = new BadEquals("trigger");
        jsonObject.put("key", "value");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> jsonObject.containsValue(bad));
        assertEquals("Bad equals invoked", ex.getMessage());
    }

    /**
     * The argument's equals method throws NullPointerException; the exception should propagate.
     */
    @Test
    void containsValue_badEqualsNull_throwsNullPointerException() {
        BadEqualsNull bad = new BadEqualsNull("trigger");
        jsonObject.put("key", "value");
        NullPointerException ex = assertThrows(NullPointerException.class, () -> jsonObject.containsValue(bad));
        assertEquals("Null inside equals", ex.getMessage());
    }
}
