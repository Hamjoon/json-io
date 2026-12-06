package com.cedarsoftware.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import com.cedarsoftware.util.DeepEquals;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonObject_setJsonArray_Test {

    /** Checks whether the internal map of the JsonObject contains the {@code ITEMS} entry. */
    private static boolean containsItemsEntry(JsonObject obj) {
        return obj.entrySet().stream()
                .anyMatch(e -> JsonValue.ITEMS.equals(e.getKey()));
    }

    /** Provides a small set of arrays for the parameterized test. */
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(
                Arguments.of(new Integer[]{1, 2, 3}, "Integer array"),
                Arguments.of(new Object[]{}, "empty array"),
                Arguments.of(null, "null array"),
                Arguments.of(new String[]{"a", "b", "c"}, "String array")
        );
    }

    @Test
    void setJsonArray_populatesArrayAndUpdatesState() {
        JsonObject jsonObject = new JsonObject();
        assertFalse(jsonObject.isArray());
        assertFalse(jsonObject.isCollection());
        assertFalse(jsonObject.isMap());

        Object[] source = new Object[]{"hello", "world", 42};
        jsonObject.setJsonArray(source);

        assertTrue(jsonObject.isArray());
        assertFalse(jsonObject.isCollection());
        assertFalse(jsonObject.isMap());

        assertArrayEquals(source, jsonObject.getJsonArray());
        assertEquals(source.length, jsonObject.size());
        assertTrue(containsItemsEntry(jsonObject));
    }

    @Test
    void setJsonArray_nullResultsInEmptyArrayState() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setJsonArray(null);

        assertFalse(jsonObject.isArray());
        assertNull(jsonObject.getJsonArray());
        assertEquals(0, jsonObject.size());
    }

    @Test
    void twoJsonObjectsWithSameArrayAreDeepEqual() {
        Object[] data = new Object[]{"alpha", "beta", "gamma"};
        JsonObject obj1 = new JsonObject();
        obj1.setJsonArray(data);
        JsonObject obj2 = new JsonObject();
        obj2.setJsonArray(data);

        assertTrue(DeepEquals.deepEquals(obj1, obj2));
    }

    @Test
    void modifyingOriginalArrayAfterSetReflectsInJsonObject() {
        Object[] mutable = new Object[]{"first", "second"};
        JsonObject jsonObject = new JsonObject();
        jsonObject.setJsonArray(mutable);

        mutable[0] = "changed";

        Object[] retrieved = jsonObject.getJsonArray();
        assertEquals("changed", retrieved[0]);
    }

    @ParameterizedTest(name = "basic functionality – {1}")
    @MethodSource("basicFunctionalityProvider")
    void setJsonArray_basicFunctionality(Object[] inputArray, String description) {
        JsonObject jsonObject = new JsonObject();

        assertFalse(jsonObject.isArray());
        jsonObject.setJsonArray(inputArray);

        if (inputArray == null) {
            assertFalse(jsonObject.isArray());
            assertNull(jsonObject.getJsonArray());
            assertEquals(0, jsonObject.size());
        } else {
            assertTrue(jsonObject.isArray());
            assertArrayEquals(inputArray, jsonObject.getJsonArray());
            assertEquals(inputArray.length, jsonObject.size());
        }

        assertTrue(containsItemsEntry(jsonObject));
    }

    @Test
    void setJsonArray_replacementBehavior() {
        JsonObject jsonObject = new JsonObject();

        Integer[] first = {1, 2};
        jsonObject.setJsonArray(first);
        assertArrayEquals(first, jsonObject.getJsonArray());
        assertEquals(first.length, jsonObject.size());

        Integer[] second = {3, 4, 5};
        jsonObject.setJsonArray(second);
        assertArrayEquals(second, jsonObject.getJsonArray());
        assertEquals(second.length, jsonObject.size());
        assertSame(second, jsonObject.getJsonArray());
        assertTrue(containsItemsEntry(jsonObject));
    }

    @Test
    void setJsonArray_arrayWithNullElements() {
        Object[] withNulls = {null, "x", null};
        JsonObject jsonObject = new JsonObject();
        jsonObject.setJsonArray(withNulls);
        assertArrayEquals(withNulls, jsonObject.getJsonArray());
        assertTrue(containsItemsEntry(jsonObject));
    }

    @Test
    void setJsonArray_mixedTypeArray() {
        Object[] mixed = {1, "two", true, 4.5};
        JsonObject jsonObject = new JsonObject();
        jsonObject.setJsonArray(mixed);
        assertArrayEquals(mixed, jsonObject.getJsonArray());
        assertTrue(containsItemsEntry(jsonObject));
    }

    @Test
    void setJsonArray_largeArray() {
        Integer[] large = new Integer[1000];
        for (int i = 0; i < large.length; i++) {
            large[i] = i;
        }
        JsonObject jsonObject = new JsonObject();
        jsonObject.setJsonArray(large);
        assertArrayEquals(large, jsonObject.getJsonArray());
        assertEquals(1000, jsonObject.size());
        assertTrue(containsItemsEntry(jsonObject));
    }

    @Test
    void setJsonArray_selfReferentialArray() {
        Object[] self = new Object[1];
        self[0] = self;
        JsonObject jsonObject = new JsonObject();
        jsonObject.setJsonArray(self);
        Object[] retrieved = jsonObject.getJsonArray();
        assertSame(self, retrieved);
        assertSame(retrieved, retrieved[0]);
        assertTrue(containsItemsEntry(jsonObject));
    }

    @Test
    void setJsonArray_nestedArray() {
        Object[] inner1 = {1, 2};
        Object[] inner2 = {3, 4};
        Object[] outer = {inner1, inner2};

        JsonObject jsonObject = new JsonObject();
        jsonObject.setJsonArray(outer);
        Object[] retrievedOuter = jsonObject.getJsonArray();

        assertSame(outer, retrievedOuter);
        assertArrayEquals(inner1, (Object[]) retrievedOuter[0]);
        assertArrayEquals(inner2, (Object[]) retrievedOuter[1]);
        assertTrue(containsItemsEntry(jsonObject));
    }

    @Test
    void setJsonArray_nullFollowedByNonNull() {
        JsonObject jsonObject = new JsonObject();

        jsonObject.setJsonArray(null);
        assertFalse(jsonObject.isArray());
        assertNull(jsonObject.getJsonArray());
        assertEquals(0, jsonObject.size());
        assertTrue(containsItemsEntry(jsonObject));

        String[] nonNull = {"a"};
        jsonObject.setJsonArray(nonNull);
        assertTrue(jsonObject.isArray());
        assertArrayEquals(nonNull, jsonObject.getJsonArray());
        assertEquals(1, jsonObject.size());
        assertTrue(containsItemsEntry(jsonObject));
    }

    @Test
    void setJsonArray_twoObjectsWithSameArrayAreDeepEqual() {
        Object[] data = {"alpha", "beta", "gamma"};
        JsonObject obj1 = new JsonObject();
        JsonObject obj2 = new JsonObject();
        obj1.setJsonArray(data);
        obj2.setJsonArray(data);
        assertTrue(DeepEquals.deepEquals(obj1, obj2));
    }

    @Test
    void setJsonArray_modifyingOriginalArrayReflectsInJsonObject() {
        Object[] mutable = {"first", "second"};
        JsonObject jsonObject = new JsonObject();
        jsonObject.setJsonArray(mutable);
        mutable[0] = "changed";
        Object[] retrieved = jsonObject.getJsonArray();
        assertEquals("changed", retrieved[0]);
    }
}