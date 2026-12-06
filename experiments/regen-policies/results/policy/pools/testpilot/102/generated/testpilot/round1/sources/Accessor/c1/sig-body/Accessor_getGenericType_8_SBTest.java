package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

public class Accessor_getGenericType_8_SBTest {

    // Sample class with a generic field to be inspected
    private static class Sample {
        List<String> list;
    }

    @Test
    public void testGetGenericType() throws Exception {
        // Obtain the Field object for the generic field
        Field field = Sample.class.getDeclaredField("list");
        // Ensure the field is accessible (in case it's not public)
        field.setAccessible(true);

        // Create an Accessor instance wrapping the field
        Accessor accessor = new Accessor(field);

        // Invoke the method under test
        Type genericType = accessor.getGenericType();

        // Verify that the returned type is a ParameterizedType
        assertTrue("Returned type should be a ParameterizedType", genericType instanceof ParameterizedType);
        ParameterizedType paramType = (ParameterizedType) genericType;

        // Verify the raw type is java.util.List
        assertEquals("Raw type should be List", List.class, paramType.getRawType());

        // Verify the actual type argument is java.lang.String
        Type[] typeArgs = paramType.getActualTypeArguments();
        assertEquals("There should be exactly one type argument", 1, typeArgs.length);
        assertEquals("Type argument should be String", String.class, typeArgs[0]);
    }
}
