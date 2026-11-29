package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.lang.reflect.ParameterizedType;
import java.util.List;

/**
 * Tests for {@link Accessor#getGenericType()}.
 */
public class Accessor_getGenericType_8_SBTest {

    // A simple class containing a generic field to be inspected.
    private static class Sample {
        List<String> stringList;
    }

    @Test
    public void testGetGenericType() throws Exception {
        // Obtain the Field object for the generic field.
        Field field = Sample.class.getDeclaredField("stringList");
        // Ensure the field is accessible for the Accessor.
        field.setAccessible(true);

        // Create an Accessor for the field.
        Accessor accessor = new Accessor(field);

        // Retrieve the generic type via the Accessor.
        Type genericType = accessor.getGenericType();

        // Verify that the returned type is a ParameterizedType.
        assertTrue("Generic type should be a ParameterizedType", genericType instanceof ParameterizedType);

        // Cast to ParameterizedType to inspect its components.
        ParameterizedType paramType = (ParameterizedType) genericType;

        // The raw type should be java.util.List.
        assertEquals("Raw type should be List", List.class, paramType.getRawType());

        // The actual type argument should be java.lang.String.
        Type[] typeArgs = paramType.getActualTypeArguments();
        assertEquals("There should be exactly one type argument", 1, typeArgs.length);
        assertEquals("Type argument should be String", String.class, typeArgs[0]);
    }
}
