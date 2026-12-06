package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

/**
 * Tests the {@link Accessor#getGenericType()} method.
 */
public class Accessor_getGenericType_8_STest {

    // Simple class with a generic field to be inspected.
    public static class Sample {
        public List<String> strings;
    }

    @Test
    public void testGetGenericType() throws Exception {
        // Obtain the reflective Field for Sample.strings
        Field field = Sample.class.getField("strings");

        // The Accessor constructor in the library requires several arguments.
        // We provide the minimal viable values (nulls and false) for the
        // parameters we are not interested in for this test.
        Accessor accessor = new Accessor(
                field,                     // the field to wrap
                (MethodHandle) null,       // MethodHandle (not used here)
                null,                      // getter name (unused)
                null,                      // setter name (unused)
                false,                     // isStatic (field is not static)
                false);                    // isFinal (field is not final)

        // Retrieve the generic type via the method under test
        Type genericType = accessor.getGenericType();

        // Verify that the returned type is a ParameterizedType (i.e., includes generic information)
        assertTrue("Generic type should be a ParameterizedType", genericType instanceof ParameterizedType);

        // Cast to ParameterizedType to inspect the actual type arguments
        ParameterizedType paramType = (ParameterizedType) genericType;

        // The raw type should be java.util.List
        assertEquals("Raw type should be List", List.class, paramType.getRawType());

        // The single type argument should be java.lang.String
        Type[] typeArgs = paramType.getActualTypeArguments();
        assertEquals("There should be exactly one type argument", 1, typeArgs.length);
        assertEquals("Type argument should be String", String.class, typeArgs[0]);
    }
}
