package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

public class Accessor_getGenericType_8_STest {

    @Test
    public void testGetGenericType() throws Exception {
        // A simple class with a generic field to exercise Accessor#getGenericType()
        class Sample {
            public List<String> strings;
        }

        // Obtain the reflective Field object for the generic field
        Field field = Sample.class.getField("strings");

        // Create an Accessor for that field.
        // The current Accessor constructor requires additional parameters:
        //   Field, MethodHandle, String getterName, String setterName,
        //   boolean isStatic, boolean isFinal.
        // For this test we can safely pass null/false for the extra arguments.
        Accessor accessor = new Accessor(field, (MethodHandle) null, null, null, false, false);

        // Invoke the method under test
        Type genericType = accessor.getGenericType();

        // Verify that the returned type is a ParameterizedType representing List<String>
        assertTrue("Expected a ParameterizedType", genericType instanceof ParameterizedType);
        ParameterizedType pType = (ParameterizedType) genericType;

        // Raw type should be java.util.List
        assertEquals("Raw type mismatch", List.class, pType.getRawType());

        // There should be exactly one actual type argument and it should be String.class
        Type[] typeArgs = pType.getActualTypeArguments();
        assertEquals("Unexpected number of type arguments", 1, typeArgs.length);
        assertEquals("Type argument mismatch", String.class, typeArgs[0]);
    }
}
