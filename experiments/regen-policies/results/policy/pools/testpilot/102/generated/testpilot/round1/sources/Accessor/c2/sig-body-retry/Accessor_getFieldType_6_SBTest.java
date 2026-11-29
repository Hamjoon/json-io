package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.lang.invoke.MethodHandle;
import java.util.List;
import java.util.Map;

/**
 * Test that {@link Accessor#getFieldType()} correctly returns the runtime type of a field.
 * <p>
 * The {@code Accessor} class does not have a simple {@code Accessor(Field)} constructor.
 * Its public constructor requires additional parameters:
 * <pre>
 *   Accessor(Field field,
 *           MethodHandle methodHandle,
 *           String something1,
 *           String something2,
 *           boolean flag1,
 *           boolean flag2)
 * </pre>
 * For the purpose of this test we can safely pass {@code null} for the {@code MethodHandle}
 * and the {@code String} arguments and {@code false} for the boolean flags – the
 * {@code getFieldType()} implementation only depends on the {@code Field} instance.
 */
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
        // Expected mapping from field name to its runtime Class
        java.util.Map<String, Class<?>> expected = new java.util.HashMap<>();
        expected.put("primitiveInt", int.class);
        expected.put("objectString", String.class);
        expected.put("genericList", List.class);          // generic type erased to List
        expected.put("genericMap", Map.class);            // generic type erased to Map
        expected.put("intArray", int[].class);

        // Iterate over each declared field, create an Accessor and verify the type
        for (Field field : Sample.class.getDeclaredFields()) {
            field.setAccessible(true);

            // Construct Accessor with the required signature.
            // The extra parameters are not used by getFieldType(), so we supply safe defaults.
            Accessor accessor = new Accessor(
                    field,
                    (MethodHandle) null,   // no method handle needed for this test
                    null,                  // placeholder String argument
                    null,                  // placeholder String argument
                    false,                 // placeholder boolean flag
                    false                  // placeholder boolean flag
            );

            Class<?> actualType = accessor.getFieldType();
            Class<?> expectedType = expected.get(field.getName());

            assertNotNull("Expected type mapping missing for field: " + field.getName(), expectedType);
            assertThat("Field '" + field.getName() + "' type mismatch",
                    actualType, Matchers.is(expectedType));
        }
    }
}
