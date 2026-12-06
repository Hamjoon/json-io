package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

public class Accessor_getFieldType_6_SBTest {

    // Simple class with a variety of field types to exercise Accessor#getFieldType()
    private static class Sample {
        private int primitiveInt;
        private String objectString;
        private List<String> genericList;
        private Map<String, Integer> genericMap;
        private int[] intArray;
    }

    @Test
    public void testGetFieldType() throws Exception {
        // Define the expected mapping from field name to its runtime Class
        java.util.Map<String, Class<?>> expected = new java.util.HashMap<>();
        expected.put("primitiveInt", int.class);
        expected.put("objectString", String.class);
        expected.put("genericList", List.class);          // generic type erased to List
        expected.put("genericMap", Map.class);            // generic type erased to Map
        expected.put("intArray", int[].class);

        // Iterate over each declared field, create an Accessor and verify the type
        for (Field field : Sample.class.getDeclaredFields()) {
            // Ensure the field is accessible for the Accessor constructor (if it checks accessibility)
            field.setAccessible(true);
            Accessor accessor = new Accessor(field);
            Class<?> actualType = accessor.getFieldType();
            Class<?> expectedType = expected.get(field.getName());

            assertNotNull("Expected type mapping missing for field: " + field.getName(), expectedType);
            assertThat("Field '" + field.getName() + "' type mismatch",
                    actualType, Matchers.is(expectedType));
        }
    }
}
