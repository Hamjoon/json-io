package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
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

        // Build a MethodHandle for the field's setter (required by the Injector constructor).
        MethodHandle setter = MethodHandles.lookup().unreflectSetter(field);

        // Construct an Injector for that field.  The Injector constructor expects:
        //   - the Field itself,
        //   - a MethodHandle for the setter,
        //   - the field name,
        //   - a string representation of the field's generic type.
        Injector injector = new Injector(field, setter, field.getName(), field.getGenericType().toString());

        // The method under test should return the concrete generic type argument
        // of the field – in this case, java.lang.String.
        Type genericType = injector.getGenericType();

        // Verify that the returned type is exactly String.class.
        assertEquals("Injector should resolve the generic element type to String.class",
                     String.class, genericType);
    }
}
