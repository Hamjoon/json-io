package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Injector_getGenericType_6_STest {

    // A simple class containing a generic field to be used for reflection.
    private static class Sample {
        Map<String, Integer> genericMap;
    }

    @Test
    public void testGetGenericType() throws Exception {
        // Obtain the Field object for the genericMap field.
        Field field = Sample.class.getDeclaredField("genericMap");

        // Create an Injector for that field.
        // The Injector class does not have a public constructor that takes only a Field,
        // so we use the most permissive constructor (Field, Object, String, String)
        // supplying nulls for the additional parameters.
        Injector injector = new Injector(field, null, null, null);

        // Retrieve the generic type via the method under test.
        Type genericType = injector.getGenericType();

        // Verify that the returned type is a ParameterizedType.
        assertThat(genericType, instanceOf(ParameterizedType.class));

        ParameterizedType pType = (ParameterizedType) genericType;

        // The raw type should be java.util.Map.
        assertEquals(Map.class, pType.getRawType());

        // The actual type arguments should be String and Integer, in that order.
        Type[] typeArgs = pType.getActualTypeArguments();
        assertThat(typeArgs, arrayWithSize(2));
        assertEquals(String.class, typeArgs[0]);
        assertEquals(Integer.class, typeArgs[1]);
    }
}
