package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import java.lang.reflect.*;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Injector_getGenericType_6_SBTest {

    // A simple class containing a generic field that we can reflect on.
    private static class Sample {
        List<String> strings;   // generic field
    }

    @Test
    public void testGetGenericType() throws Exception {
        // Obtain the Field object for the generic field.
        Field field = Sample.class.getDeclaredField("strings");

        // Try to locate a suitable constructor of Injector.
        // Json‑io's Injector typically has a constructor that takes a Field
        // (and optionally a target instance). We handle both possibilities.
        Injector injector = null;
        for (Constructor<?> ctor : Injector.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length == 1 && params[0] == Field.class) {
                ctor.setAccessible(true);
                injector = (Injector) ctor.newInstance(field);
                break;
            } else if (params.length == 2 && params[0] == Field.class) {
                // second argument can be null – the target instance is not needed for getGenericType()
                ctor.setAccessible(true);
                injector = (Injector) ctor.newInstance(field, null);
                break;
            }
        }
        assertNotNull("Unable to instantiate Injector with a Field constructor", injector);

        // Invoke the method under test.
        Type genericType = injector.getGenericType();

        // Verify that the returned type is a ParameterizedType representing List<String>.
        assertTrue("Returned type should be a ParameterizedType", genericType instanceof ParameterizedType);
        ParameterizedType pType = (ParameterizedType) genericType;

        // Raw type must be java.util.List
        assertEquals(List.class, pType.getRawType());

        // There must be exactly one actual type argument and it must be java.lang.String
        Type[] args = pType.getActualTypeArguments();
        assertThat("List should have exactly one type argument", args, arrayWithSize(1));
        assertEquals(String.class, args[0]);
    }
}
