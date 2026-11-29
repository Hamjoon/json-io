package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.List;

/**
 * Tests the {@link Injector#getGenericType()} method.
 */
public class Injector_getGenericType_6_STest {

    /**
     * A simple class containing a generic field that we can reflect upon.
     */
    public static class GenericHolder {
        public List<String> strings;
    }

    @Test
    public void testGetGenericType() throws Exception {
        // Obtain the reflective Field object for the generic field.
        Field field = GenericHolder.class.getField("strings");

        // Construct an Injector for that field.  The Injector class in json‑io
        // provides a constructor that accepts a java.lang.reflect.Field.
        Injector injector = new Injector(field);

        // The method under test should return the concrete generic type argument
        // of the field – in this case, java.lang.String.
        Type genericType = injector.getGenericType();

        // Verify that the returned type is exactly String.class.
        assertEquals("Injector should resolve the generic element type to String.class",
                     String.class, genericType);
    }
}
