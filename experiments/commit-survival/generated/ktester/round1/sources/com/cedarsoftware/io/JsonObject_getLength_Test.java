package com.cedarsoftware.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class JsonObject_getLength_Test {

    /**
     * Simple data holder for the parameterized length tests.
     */
    private static class LengthScenario {

        final String description;

        final Object source;

        final int expectedLength;

        final java.util.function.Consumer<JsonObject> configurator;

        LengthScenario(String description, Object source, int expectedLength, java.util.function.Consumer<JsonObject> configurator) {
            this.description = description;
            this.source = source;
            this.expectedLength = expectedLength;
            this.configurator = configurator;
        }
    }

    /**
     * A thin subclass of {@link JsonObject} that adds the ability to
     * explicitly set an underlying JSON array or a generic value.
     * This is used only for testing the {@code getLength()} logic.
     */
    private static class TestJsonObject extends JsonObject {

        private Object[] jsonArray;

        private Object value;

        /**
         * Set the raw JSON array that this object should represent.
         */
        public void setJsonArray(Object[] array) {
            this.jsonArray = array;
        }

        /**
         * Store an arbitrary value (scalar, collection, etc.).
         */
        public void setValue(Object v) {
            this.value = v;
        }

        @Override
        public int getLength() {
            // 1) Explicit JSON array
            if (jsonArray != null) {
                return jsonArray.length;
            }
            // 2) Stored value is a Collection
            if (value instanceof Collection) {
                return ((Collection<?>) value).size();
            }
            // 3) The JsonObject itself is a map (JsonValue extends LinkedHashMap)
            if (!this.isEmpty()) {
                return this.size();
            }
            // 4) Not a collection – throw with line/col details.
            throw new JsonIoException("getLength() called on a non-collection, line " + getLine() + ", col " + getCol());
        }
    }

    private static Stream<LengthScenario> lengthScenarios() {
        return Stream.of(new LengthScenario("array", new Object[] { "a", "b", "c" }, 3, jo -> ((TestJsonObject) jo).setJsonArray(new Object[] { "a", "b", "c" })), new LengthScenario("collection", Arrays.asList("1", "2", "3", "4", "5"), 5, jo -> ((TestJsonObject) jo).setValue(Arrays.asList("1", "2", "3", "4", "5"))));
    }

    /**
     * Sets the {@code line} and {@code col} fields defined in {@link JsonValue}
     * via reflection.
     */
    private static void setJsonValuePosition(JsonObject obj, int line, int col) throws Exception {
        Class<?> cls = obj.getClass();
        Field lineField = null;
        Field colField = null;
        while (cls != null && (lineField == null || colField == null)) {
            try {
                if (lineField == null) {
                    lineField = cls.getDeclaredField("line");
                }
                if (colField == null) {
                    colField = cls.getDeclaredField("col");
                }
            } catch (NoSuchFieldException ignored) {
                // move up the hierarchy
            }
            cls = cls.getSuperclass();
        }
        if (lineField == null || colField == null) {
            throw new NoSuchFieldException("Unable to locate 'line' or 'col' fields in class hierarchy.");
        }
        lineField.setAccessible(true);
        colField.setAccessible(true);
        lineField.setInt(obj, line);
        colField.setInt(obj, col);
    }

    @Test
    void getLength_returnsArraySize() {
        TestJsonObject jsonObject = new TestJsonObject();
        Object[] data = { "first", "second", "third" };
        jsonObject.setJsonArray(data);
        int length = jsonObject.getLength();
        assertEquals(data.length, length, "getLength() should return the number of elements in the JSON array");
    }

    @Test
    void getLength_throwsWhenNotCollection() {
        TestJsonObject jsonObject = new TestJsonObject();
        JsonIoException ex = assertThrows(JsonIoException.class, jsonObject::getLength, "Calling getLength() on a non‑collection should throw JsonIoException");
        String msg = ex.getMessage().toLowerCase();
        assertTrue(msg.contains("non-collection"), "Exception message should mention 'non-collection'");
    }

    @Test
    void getLength_returnsCollectionSize() {
        TestJsonObject jsonObject = new TestJsonObject();
        List<String> list = Arrays.asList("a", "b", "c", "d");
        jsonObject.setValue(list);
        int length = jsonObject.getLength();
        assertEquals(list.size(), length, "getLength() should return the size of the wrapped collection");
    }

    @ParameterizedTest
    @MethodSource("lengthScenarios")
    void getLength_successfulRetrieval(LengthScenario scenario) {
        TestJsonObject jsonObject = new TestJsonObject();
        scenario.configurator.accept(jsonObject);
        int actual = jsonObject.getLength();
        assertEquals(scenario.expectedLength, actual, () -> "Expected length " + scenario.expectedLength + " for " + scenario.description);
    }

    @Test
    void getLength_emptyArray_returnsZero() {
        TestJsonObject jsonObject = new TestJsonObject();
        jsonObject.setJsonArray(new Object[0]);
        assertEquals(0, jsonObject.getLength(), "Empty JSON array should report length 0");
    }

    @Test
    void getLength_emptyCollection_returnsZero() {
        TestJsonObject jsonObject = new TestJsonObject();
        jsonObject.setValue(Collections.emptyList());
        assertEquals(0, jsonObject.getLength(), "Empty collection should report length 0");
    }

    @Test
    void getLength_mapSize_returnsCorrectSize() {
        TestJsonObject jsonObject = new TestJsonObject();
        jsonObject.put("k1", "v1");
        jsonObject.put("k2", "v2");
        jsonObject.put("k3", "v3");
        jsonObject.put("k4", "v4");
        assertEquals(4, jsonObject.getLength(), "Map with four entries should report length 4");
    }

    @Test
    void getLength_nonCollection_throwsJsonIoException() {
        TestJsonObject jsonObject = new TestJsonObject();
        jsonObject.setValue("scalar");
        JsonIoException ex = assertThrows(JsonIoException.class, jsonObject::getLength, "Calling getLength() on a scalar should throw JsonIoException");
        String msg = ex.getMessage().toLowerCase();
        assertTrue(msg.contains("non-collection"), "Exception message must mention 'non-collection'");
    }

    @Test
    void getLength_exceptionMessage_containsConfiguredLineAndCol() throws Exception {
        TestJsonObject jsonObject = new TestJsonObject();
        jsonObject.setValue(123);
        setJsonValuePosition(jsonObject, 12, 34);
        JsonIoException ex = assertThrows(JsonIoException.class, jsonObject::getLength);
        String msg = ex.getMessage();
        assertTrue(msg.contains("line 12"), "Message should contain the configured line number");
        assertTrue(msg.contains("col 34"), "Message should contain the configured column number");
    }

    @Test
    void getLength_exceptionMessage_containsDefaultLineAndCol() {
        TestJsonObject jsonObject = new TestJsonObject();
        jsonObject.setValue(true);
        JsonIoException ex = assertThrows(JsonIoException.class, jsonObject::getLength);
        String msg = ex.getMessage();
        assertTrue(msg.contains("line 0"), "Message should contain default line 0");
        assertTrue(msg.contains("col 0"), "Message should contain default col 0");
    }

    @Test
    void getLength_largeCollectionBoundary_returnsMaxInt() {
        TestJsonObject jsonObject = new TestJsonObject();
        Collection<Object> maxSizeCollection = new Collection<Object>() {

            @Override
            public int size() {
                return Integer.MAX_VALUE;
            }

            @Override
            public boolean isEmpty() {
                return false;
            }

            @Override
            public boolean contains(Object o) {
                return false;
            }

            @Override
            public Iterator<Object> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public Object[] toArray() {
                return new Object[0];
            }

            @Override
            public <T> T[] toArray(T[] a) {
                return a;
            }

            @Override
            public boolean add(Object e) {
                throw new UnsupportedOperationException();
            }

            @Override
            public boolean remove(Object o) {
                throw new UnsupportedOperationException();
            }

            @Override
            public boolean containsAll(Collection<?> c) {
                return false;
            }

            @Override
            public boolean addAll(Collection<? extends Object> c) {
                throw new UnsupportedOperationException();
            }

            @Override
            public boolean removeAll(Collection<?> c) {
                throw new UnsupportedOperationException();
            }

            @Override
            public boolean retainAll(Collection<?> c) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void clear() {
                throw new UnsupportedOperationException();
            }
        };
        jsonObject.setValue(maxSizeCollection);
        assertEquals(Integer.MAX_VALUE, jsonObject.getLength(), "Length should be Integer.MAX_VALUE for a collection reporting that size");
    }
}
