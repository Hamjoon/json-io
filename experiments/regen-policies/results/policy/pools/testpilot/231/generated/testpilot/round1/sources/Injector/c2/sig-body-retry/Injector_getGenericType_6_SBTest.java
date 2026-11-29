package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

import static org.junit.Assert.*;

public class Injector_getGenericType_6_SBTest {

    @Test
    public void testGetGenericType() throws Exception {
        // A simple class with a generic field to exercise getGenericType()
        class Sample {
            List<String> strings;
        }

        // Obtain the reflective Field object for the generic field
        Field field = Sample.class.getDeclaredField("strings");

        // Create the Injector under test.
        // The Injector constructors require additional arguments that are not used by getGenericType().
        // We can safely pass null/false values for those parameters.
        Injector injector = new Injector(field, null, null, false);

        // Invoke the method under test
        Type genericType = injector.getGenericType();

        // Verify that the returned type is a ParameterizedType representing List<String>
        assertTrue("Expected a ParameterizedType", genericType instanceof ParameterizedType);
        ParameterizedType paramType = (ParameterizedType) genericType;

        // Raw type should be java.util.List
        assertEquals("Raw type mismatch", List.class, paramType.getRawType());

        // The single actual type argument should be java.lang.String
        Type[] typeArgs = paramType.getActualTypeArguments();
        assertEquals("Expected exactly one type argument", 1, typeArgs.length);
        assertEquals("Type argument mismatch", String.class, typeArgs[0]);
    }
}
