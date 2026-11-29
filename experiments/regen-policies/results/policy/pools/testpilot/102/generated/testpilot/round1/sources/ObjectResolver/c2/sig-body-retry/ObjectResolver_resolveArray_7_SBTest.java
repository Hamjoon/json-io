package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ObjectResolver#resolveArray(java.lang.reflect.Type, java.util.List)}.
 * The method is protected, so we expose it via a subclass.
 */
public class ObjectResolver_resolveArray_7_SBTest {

    /** Simple subclass that makes the protected method public for testing. */
    private static class TestResolver extends ObjectResolver {
        public TestResolver() {
            super(
                Mockito.mock(ReadOptions.class),
                Mockito.mock(ReferenceTracker.class),
                Mockito.mock(Converter.class)
            );
        }

        public Object resolveArrayPublic(Type suggestedType, List<Object> list) {
            return super.resolveArray(suggestedType, list);
        }
    }

    @Test
    public void testResolveArray() throws Exception {
        TestResolver resolver = new TestResolver();

        // --------------------------------------------------------------------
        // 1. No suggested type (null) – should return a plain Object[] array.
        // --------------------------------------------------------------------
        List<Object> data = new ArrayList<>();
        data.add("alpha");
        data.add("beta");

        Object resultNull = resolver.resolveArrayPublic(null, data);
        assertTrue("Result should be an Object[] when suggested type is null", resultNull instanceof Object[]);
        assertArrayEquals("Array contents must match the original list", data.toArray(), (Object[]) resultNull);

        // --------------------------------------------------------------------
        // 2. Suggested type is Object.class – same behaviour as null.
        // --------------------------------------------------------------------
        Object resultObject = resolver.resolveArrayPublic(Object.class, data);
        assertTrue("Result should be an Object[] when suggested type is Object.class", resultObject instanceof Object[]);
        assertArrayEquals("Array contents must match the original list", data.toArray(), (Object[]) resultObject);

        // --------------------------------------------------------------------
        // 3. Suggested type is a concrete array type (String[]).
        //    Expect a JsonObject whose target is a String[] of the correct length.
        // --------------------------------------------------------------------
        Object resultArray = resolver.resolveArrayPublic(String[].class, data);
        assertTrue("Result should be a JsonObject for array types", resultArray instanceof JsonObject);
        JsonObject jsonArray = (JsonObject) resultArray;

        // Verify the target field is a String[] with the right size and contents.
        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Object target = targetField.get(jsonArray);
        assertTrue("Target should be a String[]", target.getClass().isArray()
                && target.getClass().getComponentType() == String.class);
        assertEquals("Target array length must match list size", data.size(), Array.getLength(target));
        assertArrayEquals("Target array contents must match the original list",
                data.toArray(new String[0]), (Object[]) target);

        // --------------------------------------------------------------------
        // 4. Suggested type is a concrete Collection type (ArrayList).
        //    Expect a JsonObject whose target is an instance of that collection.
        // --------------------------------------------------------------------
        Object resultCollection = resolver.resolveArrayPublic(ArrayList.class, data);
        assertTrue("Result should be a JsonObject for collection types", resultCollection instanceof JsonObject);
        JsonObject jsonColl = (JsonObject) resultCollection;

        // Verify the target field is an ArrayList instance containing the same elements.
        Object collTarget = targetField.get(jsonColl);
        assertTrue("Target should be an ArrayList", collTarget instanceof ArrayList);
        @SuppressWarnings("unchecked")
        ArrayList<Object> listTarget = (ArrayList<Object>) collTarget;
        assertEquals("Target collection size must match list size", data.size(), listTarget.size());
        assertThat("Target collection contents must match original list", listTarget, Matchers.contains(data.toArray()));

        // --------------------------------------------------------------------
        // 5. Verify that the JsonObject stores the original items array correctly.
        // --------------------------------------------------------------------
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Object items = itemsField.get(jsonArray);
        assertTrue("Items field should be an Object[]", items instanceof Object[]);
        assertArrayEquals("Items stored in JsonObject must match the original list",
                data.toArray(), (Object[]) items);
    }
}
