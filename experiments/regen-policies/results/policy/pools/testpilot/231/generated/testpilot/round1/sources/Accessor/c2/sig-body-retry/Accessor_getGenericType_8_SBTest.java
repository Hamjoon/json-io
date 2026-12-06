package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

public class Accessor_getGenericType_8_SBTest {

    // Helper class containing a generic field to be inspected.
    private static class Sample {
        // The generic type we will test: List<String>
        private List<String> stringList;
    }

    @Test
    public void testGetGenericType() throws Exception {
        // Obtain the Field object for the generic field.
        Field field = Sample.class.getDeclaredField("stringList");

        // The Accessor constructor in the current library version requires a
        // MethodHandle and a few additional arguments. For the purpose of this
        // test we only need the field itself, so we can safely pass null/empty
        // values for the remaining parameters.
        Accessor accessor = new Accessor(
                field,               // the field to wrap
                null,                // MethodHandle for getter (not needed here)
                null,                // getter name (unused)
                null,                // setter name (unused)
                false,               // isGetter flag (irrelevant for this test)
                false);              // isSetter flag (irrelevant for this test)

        // Invoke the method under test.
        Type genericType = accessor.getGenericType();

        // Verify that the returned type is a ParameterizedType.
        assertTrue("Returned type should be a ParameterizedType", genericType instanceof ParameterizedType);
        ParameterizedType pType = (ParameterizedType) genericType;

        // Verify the raw type is java.util.List.
        assertEquals("Raw type should be List", List.class, pType.getRawType());

        // Verify the actual type argument is java.lang.String.
        Type[] typeArgs = pType.getActualTypeArguments();
        assertEquals("There should be exactly one type argument", 1, typeArgs.length);
        assertEquals("Type argument should be String", String.class, typeArgs[0]);
    }
}
