package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.lang.reflect.ParameterizedType;
import java.util.List;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandle;

public class Accessor_getGenericType_8_SBTest {

    // Helper class containing a generic field to be inspected
    private static class Sample {
        List<String> stringList;
    }

    @Test
    public void testGetGenericType() throws Exception {
        // Obtain the Field object for the generic field
        Field field = Sample.class.getDeclaredField("stringList");

        // Build a MethodHandle for the field getter (required by Accessor constructor)
        MethodHandle getterHandle = MethodHandles.lookup().unreflectGetter(field);

        // Create the Accessor wrapping that field.
        // The Accessor constructor expects: Field, MethodHandle, String name,
        // String declaringClassName, boolean isGetter, boolean isSetter.
        Accessor accessor = new Accessor(
                field,
                getterHandle,
                field.getName(),
                field.getDeclaringClass().getName(),
                true,   // isGetter
                false   // isSetter
        );

        // Invoke the method under test
        Type genericType = accessor.getGenericType();

        // Verify that the returned type is a ParameterizedType
        assertTrue("Returned type should be a ParameterizedType", genericType instanceof ParameterizedType);
        ParameterizedType pType = (ParameterizedType) genericType;

        // Verify the raw type is List
        assertEquals("Raw type should be java.util.List", List.class, pType.getRawType());

        // Verify the actual type argument is String
        Type[] typeArgs = pType.getActualTypeArguments();
        assertEquals("There should be exactly one type argument", 1, typeArgs.length);
        assertEquals("Type argument should be java.lang.String", String.class, typeArgs[0]);
    }
}
