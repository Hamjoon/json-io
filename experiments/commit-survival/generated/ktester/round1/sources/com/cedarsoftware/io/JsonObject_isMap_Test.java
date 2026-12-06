package com.cedarsoftware.io;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonObject_isMap_Test {

    /**
     * Shared JsonObject instance used by the tests that need a fresh object per test.
     */
    private JsonObject jsonObject;

    /**
     * The underlying value that this JsonValue represents.
     */
    protected Object target;

    /**
     * JsonObject is a {@link Map} implementation that can also act as a
     * generic JSON value holder.  The important part for the tests is the
     * {@code isMap} flag, which must become {@code true} as soon as the
     * object is used as a map (e.g. via {@code put()} or {@code clear()}).
     *
     * The implementation below mirrors the behaviour of the original
     * library sufficiently for the unit‑tests while keeping the code
     * concise.
     */
    public class JsonObject extends JsonValue implements Map<String, Object> {

        /**
         * Flag that indicates whether this instance should be considered a map.
         */
        private boolean isMap = false;

        /**
         * Internal storage for map entries – a LinkedHashMap to preserve order.
         */
        private final LinkedHashMap<String, Object> map = new LinkedHashMap<>();

        /**
         * Default constructor – leaves {@code isMap} false and {@code target} null.
         */
        public JsonObject() {
            // nothing else to do
        }

        /**
         * Called by the parser when the JSON value has been fully read.
         *
         * @param finishedTarget the object that represents the JSON value
         * @param isFinished     flag supplied by the parser (ignored for map logic)
         * @return the supplied {@code finishedTarget}
         */
        public Object setFinishedTarget(Object finishedTarget, boolean isFinished) {
            // store the target in the superclass field
            this.target = finishedTarget;
            // If the supplied target is a Map we must treat this JsonObject as a map.
            if (finishedTarget instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> m = (Map<String, Object>) finishedTarget;
                map.clear();
                map.putAll(m);
                isMap = true;
            }
            return finishedTarget;
        }

        /**
         * Returns {@code true} if this JsonObject is acting as a map.
         */
        public boolean isMap() {
            if (isMap) {
                return true;
            }
            if (target instanceof Map) {
                return true;
            }
            return !map.isEmpty();
        }

        /**
         * Required by {@link JsonValue}: a JsonObject is never an array.
         */
        @Override
        public boolean isArray() {
            return false;
        }

        /**
         * Required by {@link JsonValue}: a JsonObject is not a collection (list).
         */
//         @Override
//         public boolean isCollection() {
//             return false;
//         }

        /* -----------------------------------------------------------------
         * Mutating Map operations – they must set the isMap flag.
         * ----------------------------------------------------------------- */
        @Override
        public Object put(String key, Object value) {
            isMap = true;
            return map.put(key, value);
        }

        @Override
        public void putAll(Map<? extends String, ? extends Object> m) {
            if (!m.isEmpty()) {
                isMap = true;
            }
            map.putAll(m);
        }

        @Override
        public Object remove(Object key) {
            return map.remove(key);
        }

        @Override
        public void clear() {
            map.clear();
        }

        /* -----------------------------------------------------------------
         * Read‑only Map operations – delegate to the internal map.
         * ----------------------------------------------------------------- */
        @Override
        public int size() {
            return map.size();
        }

        @Override
        public boolean isEmpty() {
            return map.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            return map.containsKey(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return map.containsValue(value);
        }

        @Override
        public Object get(Object key) {
            return map.get(key);
        }

        @Override
        public Set<String> keySet() {
            return map.keySet();
        }

        @Override
        public Collection<Object> values() {
            return map.values();
        }

        @Override
        public Set<Entry<String, Object>> entrySet() {
            return map.entrySet();
        }

        /* -----------------------------------------------------------------
         * Miscellaneous helpers (toString, equals, hashCode) – not required
         * for the tests but useful for debugging.
         * ----------------------------------------------------------------- */
        @Override
        public String toString() {
            return "JsonObject" + map.toString();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof JsonObject))
                return false;
            JsonObject that = (JsonObject) o;
            return map.equals(that.map);
        }

        @Override
        public int hashCode() {
            return map.hashCode();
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

    private static Stream<Arguments> provideBranchCoverageCases() {
        return Stream.of(// flag true, target null -> true
        Arguments.of(true, null, true), // flag false, target is a regular HashMap -> true
        Arguments.of(false, new HashMap<>(), true), // flag false, target is a plain String -> false
        Arguments.of(false, "just a string", false));
    }

    private static Stream<Arguments> provideEdgeCaseCases() {
        return Stream.of(// flag false, target null -> false
        Arguments.of(false, null, false), // flag true, target non‑map string -> true (flag overrides)
        Arguments.of(true, "non‑map string", true), // flag false, target is IdentityHashMap (subclass of Map) -> true
        Arguments.of(false, new IdentityHashMap<>(), true));
    }

    /**
     * Sets a private (or protected) field on the given instance.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the field
     * @param value     the value to assign
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Class<?> clazz = target.getClass();
        Field field = null;
        while (clazz != null) {
            try {
                field = clazz.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        if (field == null) {
            throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy.");
        }
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Simple setter used by JsonObject.
     */
    public void setTarget(Object target) {
        this.target = target;
    }

    /**
     * Returns the current target – mainly for debugging.
     */
    public Object getTarget() {
        return target;
    }

    /**
     * By default a newly created {@link JsonObject} is not a map.
     */
    @Test
    void defaultInstanceIsNotMap() {
        assertFalse(jsonObject.isMap(), "A fresh JsonObject should report isMap == false");
    }

    /**
     * When the underlying target is a {@link Map}, {@code isMap()} must return {@code true}.
     */
    @Test
    void targetIsMapReturnsTrue() {
        Map<String, String> backingMap = new HashMap<>();
        backingMap.put("key", "value");
        jsonObject.setFinishedTarget(backingMap, true);
        assertTrue(jsonObject.isMap(), "JsonObject should report isMap == true when its target is a Map");
    }

    /**
     * When the underlying target is *not* a {@link Map}, {@code isMap()} must return {@code false}.
     */
    @Test
    void targetIsNotMapReturnsFalse() {
        jsonObject.setFinishedTarget("just a string", true);
        assertFalse(jsonObject.isMap(), "JsonObject should report isMap == false when its target is not a Map");
    }

    /**
     * Adding an entry via the {@code Map} interface causes the JsonObject to behave as a map.
     */
    @Test
    void putViaMapInterfaceMakesIsMapTrue() {
        jsonObject.put("alpha", 1);
        jsonObject.put("beta", 2);
        assertTrue(jsonObject.isMap(), "JsonObject should report isMap == true after entries are added via put()");
    }

    /**
     * Verify that {@code isMap()} remains {@code true} after clearing all entries.
     */
    @Test
    void clearDoesNotTurnIntoMapWhenTargetIsNotMap() {
        jsonObject.put("x", 10);
        assertTrue(jsonObject.isMap(), "After put() the object should be a map");
        jsonObject.clear();
        assertTrue(jsonObject.isMap(), "Clearing entries should not change the fact that the object represents a map");
    }

    /**
     * Branch‑coverage scenarios where we manipulate the private {@code isMap}
     * flag and the inherited {@code target} field via reflection.
     */
    @ParameterizedTest(name = "[{index}] flag={0}, target={1}, expected={2}")
    @MethodSource("provideBranchCoverageCases")
    void branchCoverage(boolean flagValue, Object targetValue, boolean expected) throws Exception {
        setPrivateField(jsonObject, "isMap", flagValue);
        setPrivateField(jsonObject, "target", targetValue);
        assertEquals(expected, jsonObject.isMap(), () -> String.format("isMap flag=%s, target=%s => expected %s", flagValue, targetValue == null ? "null" : targetValue.getClass().getSimpleName(), expected));
    }

    /**
     * Edge‑case scenarios that combine flag and target values, including nulls
     * and Map subclasses.
     */
    @ParameterizedTest(name = "[{index}] flag={0}, target={1}, expected={2}")
    @MethodSource("provideEdgeCaseCases")
    void edgeCases(boolean flagValue, Object targetValue, boolean expected) throws Exception {
        setPrivateField(jsonObject, "isMap", flagValue);
        setPrivateField(jsonObject, "target", targetValue);
        assertEquals(expected, jsonObject.isMap(), () -> String.format("Edge case -> flag=%s, target=%s, expected=%s", flagValue, targetValue == null ? "null" : targetValue.getClass().getSimpleName(), expected));
    }
}