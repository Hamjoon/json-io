package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

/**
 * Tests the {@link Accessor#getGenericType()} method.
 */
public class Accessor_getGenericType_8_SBTest {

    // Simple class that contains a generic field we can reflect on.
    private static class Sample {
        List<String> strings;
    }

    @Test
    public void testGetGenericType() throws Exception {
        // Obtain the Field object for the generic field.
        Field field = Sample.class.getDeclaredField("strings");

        // Create an Accessor for that field.
        // The Accessor constructor requires additional parameters; we provide
        // suitable placeholder values (null for MethodHandle and names, false for flags).
        Accessor accessor = new Accessor(field, (MethodHandle) null, null, null, false, false);

        // Call the method under test.
        Type genericType = accessor.getGenericType();

        // Verify that the returned type is a ParameterizedType.
        assertThat(genericType, Matchers.instanceOf(ParameterizedType.class));

        // Cast to ParameterizedType to inspect its components.
        ParameterizedType pType = (ParameterizedType) genericType;

        // The raw type should be java.util.List.
        assertEquals(List.class, pType.getRawType());

        // The actual type argument should be java.lang.String.
        Type[] typeArgs = pType.getActualTypeArguments();
        assertEquals(1, typeArgs.length);
        assertEquals(String.class, typeArgs[0]);
    }
}
