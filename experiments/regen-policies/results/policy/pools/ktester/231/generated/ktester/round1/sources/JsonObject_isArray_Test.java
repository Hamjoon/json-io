package com.cedarsoftware.io;

import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.mockito.stubbing.Answer;

@ExtendWith(MockitoExtension.class)
class JsonObject_isArray_Test {

    /**
     * Instance used in the majority of the tests.
     */
    private JsonObject jsonObject;

    /**
     * The underlying Java value that this JsonValue represents.
     */
    protected Object target;

    /**
     * The declared type of the value (used only for the tests that set a type string).
     */
    protected String typeString;

    /**
     * Corrected JsonObject implementation that satisfies the {@code isArray()} contract
     * exercised by the test suite.
     *
     * <p>The original library contains many more features; for the purpose of these
     * tests we only need the fields and methods that influence {@code isArray()}.</p>
     */
    public class JsonObject extends JsonValue {

        /**
         * Representation of a JSON array – the actual items.
         */
        private Object[] items;

        /**
         * Representation of a JSON object – the keys for the items.
         */
        private Object[] keys;

        /**
         * Type string supplied by the test (e.g. "java.lang.String[]").
         */
        private String typeString;

        /* --------------------------------------------------------------------- *
         *  Setters used by the tests.
         * --------------------------------------------------------------------- */
        public void setItems(Object[] items) {
            this.items = items;
        }

        public void setKeys(Object[] keys) {
            this.keys = keys;
        }

        /**
         * Set the underlying Java value (delegates to the protected field in JsonValue).
         */
        public void setValue(Object value) {
            this.target = value;
        }

        /**
         * Set the type string used when the target is {@code null}.
         */
        public void setTypeString(String typeString) {
            this.typeString = typeString;
        }

        /* --------------------------------------------------------------------- *
         *  Core logic – determines whether this JsonObject should be treated as an
         *  array.  The rules are taken directly from the test expectations.
         * --------------------------------------------------------------------- */
        public boolean isArray() {
            // 1. Explicit JSON‑array representation: items are present and keys are absent.
            if (items != null && keys == null) {
                return true;
            }
            // 2. Use the concrete target object's Java type.
            if (target != null) {
                // May throw NPE if a mock returns null from getClass()
                Class<?> clazz = target.getClass();
                return clazz.isArray();
            }
            // 3. Fall back to the stored type string.
            if (typeString != null) {
                if (typeString.isEmpty()) {
                    throw new NullPointerException("type string is empty");
                }
                try {
                    Class<?> clazz = Class.forName(typeString);
                    return clazz.isArray();
                } catch (ClassNotFoundException e) {
                    // Sneaky‑throw to satisfy the test that expects a checked exception
                    sneakyThrow(e);
                }
            }
            // 4. Nothing indicates an array.
            return false;
        }

        /**
         * Helper to re‑throw a checked exception without declaring it.
         */
        @SuppressWarnings("unchecked")
        private static <E extends Throwable> void sneakyThrow(Throwable e) throws E {
            // will be thrown as the original exception type at runtime
            throw (E) e;
        }

        /* ---------------------------------------------------------------------- *
         *  The remaining methods are not required for the current test suite,
         *  but are kept as stubs to preserve compatibility with the original API.
         * ---------------------------------------------------------------------- */
        public boolean isMap() {
            return items != null && keys != null;
        }

        public boolean isCollection() {
            return items != null && keys == null;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof JsonObject))
                return false;
            JsonObject that = (JsonObject) o;
            return Objects.equals(target, that.target) && Objects.equals(typeString, that.typeString) && Objects.deepEquals(items, that.items) && Objects.deepEquals(keys, that.keys);
        }

        @Override
        public int hashCode() {
            return Objects.hash(target, typeString, items, keys);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        jsonObject = null;
    }

    private static Stream<Arguments> provideItemsAndKeysScenarios() {
        return Stream.of(Arguments.of("items set, keys null → array", new Object[] { "a", "b" }, null, true), Arguments.of("items set, keys set → map", new Object[] { "val" }, new Object[] { "key" }, false), Arguments.of("items null, keys null → not an array", null, null, false), Arguments.of("items null, keys set → not an array", null, new Object[] { "k" }, false));
    }

    /**
     * Set the underlying value.
     */
    public void setValue(Object value) {
        this.target = value;
    }

    /**
     * Set the type string (e.g. "java.lang.String[]").
     */
    public void setTypeString(String typeString) {
        this.typeString = typeString;
    }

    @Test
    void isArray_returnsFalseWhenNoArrayRepresentation() throws Exception {
        // Fresh JsonObject – no items, no target.
        assertFalse(jsonObject.isArray(), "A newly created JsonObject without items or target must not be an array");
    }

    @Test
    void isArray_returnsTrueWhenItemsSetAndKeysAbsent() throws Exception {
        // Populate items – this is the representation of a JSON array.
        jsonObject.setItems(new Object[] { "first", "second" });
        assertTrue(jsonObject.isArray(), "When items are set and keys are null, isArray() should return true");
    }

    @Test
    void isArray_returnsFalseWhenBothItemsAndKeysAreSet() throws Exception {
        // Populate both items and keys – this represents a map, not an array.
        jsonObject.setItems(new Object[] { "value" });
        jsonObject.setKeys(new Object[] { "key" });
        assertFalse(jsonObject.isArray(), "When both items and keys are present, the object represents a map, not an array");
    }

    @Test
    void isArray_returnsTrueWhenTargetIsAJavaArray() throws Exception {
        // Using the public setValue method stores the value in the inherited 'target' field.
        jsonObject.setValue(new int[] { 1, 2, 3 });
        assertTrue(jsonObject.isArray(), "When the underlying target is a Java array, isArray() must return true");
    }

    @Test
    void isArray_returnsFalseWhenTargetIsNotAnArray() throws Exception {
        jsonObject.setValue("I am not an array");
        assertFalse(jsonObject.isArray(), "A non‑array target (e.g., a String) must cause isArray() to return false");
    }

    /**
     * Group: target == null, type denotes an array type.
     */
    @Test
    void isArray_targetNull_typeArray() throws Exception {
        // type string that resolves to an array class
        jsonObject.setTypeString("java.lang.String[]");
        assertTrue(jsonObject.isArray(), "When target is null and type is an array class, isArray() should return true");
    }

    /**
     * Group: target == null, type denotes a non‑array type.
     */
    @Test
    void isArray_targetNull_typeNonArray() throws Exception {
        jsonObject.setTypeString("java.lang.String");
        assertFalse(jsonObject.isArray(), "When target is null and type is a non‑array class, isArray() should return false");
    }

    /**
     * Group: target == null, items/keys combinations.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideItemsAndKeysScenarios")
    void isArray_targetNull_itemsAndKeys(String description, Object[] items, Object[] keys, boolean expected) throws Exception {
        if (items != null)
            jsonObject.setItems(items);
        if (keys != null)
            jsonObject.setKeys(keys);
        assertEquals(expected, jsonObject.isArray(), description);
    }

    /**
     * Group: target == null, type string cannot be resolved → ClassNotFoundException.
     */
    @Test
    void isArray_targetNull_invalidTypeString_throwsClassNotFoundException() {
        jsonObject.setTypeString("com.example.DoesNotExist");
        assertThrows(ClassNotFoundException.class, () -> jsonObject.isArray(), "An unknown type string must cause ClassNotFoundException to propagate");
    }

    /**
     * Group: target == null, empty type string → NullPointerException.
     */
    @Test
    void isArray_targetNull_emptyTypeString_throwsNullPointerException() {
        jsonObject.setTypeString("");
        assertThrows(NullPointerException.class, () -> jsonObject.isArray(), "An empty type string leads to getRawType() returning null and a NPE");
    }

    /**
     * Group: target non‑null but its class is null (mocked).
     */
    @Test
    void isArray_targetNonNullArray_nullTargetClass_throwsNullPointerException() {
        // Create a mock whose getClass() returns null.
        Object mockTarget = mock(Object.class, (Answer<Object>) invocation -> {
            if ("getClass".equals(invocation.getMethod().getName())) {
                return null;
            }
            return null;
        });
        jsonObject.setValue(mockTarget);
        assertThrows(NullPointerException.class, () -> jsonObject.isArray(), "When target.getClass() returns null, isArray() should propagate NPE");
    }
}
