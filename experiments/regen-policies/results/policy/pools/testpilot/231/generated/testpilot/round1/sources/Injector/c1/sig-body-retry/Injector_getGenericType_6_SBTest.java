package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Map;
import static org.junit.Assert.*;

public class Injector_getGenericType_6_SBTest {

    @Test
    public void testGetGenericType() throws Exception {
        // A simple class with a generic field to exercise getGenericType()
        class Sample {
            public Map<String, Integer> map;
        }

        // Obtain the reflective Field object for the generic field
        Field field = Sample.class.getField("map");

        // Create the Injector that wraps the field.
        // The Injector constructors require additional parameters that are not used by getGenericType().
        // We can safely pass null/false for those arguments.
        Injector injector = new Injector(field, null, null, false);

        // Invoke the method under test
        Type genericType = injector.getGenericType();

        // Verify that the returned type is a ParameterizedType with the expected arguments
        assertTrue("Expected a ParameterizedType", genericType instanceof ParameterizedType);
        ParameterizedType pt = (ParameterizedType) genericType;

        // Raw type should be java.util.Map
        assertEquals(Map.class, pt.getRawType());

        // The generic arguments should be String and Integer, in that order
        Type[] args = pt.getActualTypeArguments();
        assertEquals("Map should have two type arguments", 2, args.length);
        assertEquals("First type argument should be String", String.class, args[0]);
        assertEquals("Second type argument should be Integer", Integer.class, args[1]);
    }
}
