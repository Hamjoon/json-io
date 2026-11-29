package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

/**
 * Tests for {@link Injector#getGenericType()}.
 */
public class Injector_getGenericType_6_STest {

    // A simple class containing a generic field that we can reflect on.
    public static class Sample {
        public List<String> stringList;
    }

    @Test
    public void testGetGenericType() throws JsonIoException, NoSuchFieldException, SecurityException {
        // Obtain the reflective Field object for the generic field.
        Field field = Sample.class.getField("stringList");

        // Create the Injector for that field.
        Injector injector = new Injector(field);

        // Retrieve the generic type via the method under test.
        Type genericType = injector.getGenericType();

        // Verify that a generic type is indeed returned.
        assertNotNull("Generic type should not be null", genericType);
        assertTrue("Generic type should be a ParameterizedType", genericType instanceof ParameterizedType);

        // Cast to ParameterizedType to inspect its components.
        ParameterizedType pType = (ParameterizedType) genericType;

        // The raw type should be java.util.List.
        assertEquals("Raw type should be List", List.class, pType.getRawType());

        // The actual type argument should be java.lang.String.
        Type[] typeArgs = pType.getActualTypeArguments();
        assertEquals("There should be exactly one type argument", 1, typeArgs.length);
        assertEquals("Type argument should be String", String.class, typeArgs[0]);
    }
}
