package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Accessor_getGenericType_8_SBTest {

    // Sample class containing a generic field to be inspected.
    static class Sample {
        java.util.List<String> stringList;
    }

    @Test
    public void testGetGenericType() throws Exception {
        // Obtain the reflective Field object for the generic field.
        Field field = Sample.class.getDeclaredField("stringList");

        // The Accessor constructor in the current library version requires several
        // additional arguments (a MethodHandle, getter/setter names and flags).
        // For the purpose of this test we only need the field itself, so we can
        // safely pass null/empty values for the remaining parameters.
        MethodHandle dummyHandle = null;               // not used by getGenericType()
        String dummyGetterName = "";                   // not used
        String dummySetterName = "";                   // not used
        boolean isGetter = false;                      // not used
        boolean isSetter = false;                      // not used

        // Create an Accessor instance wrapping the field.
        Accessor accessor = new Accessor(field, dummyHandle, dummyGetterName,
                                         dummySetterName, isGetter, isSetter);

        // Invoke the method under test.
        Type genericType = accessor.getGenericType();

        // Verify that the returned type is a ParameterizedType.
        assertThat(genericType, instanceOf(ParameterizedType.class));

        // Cast to ParameterizedType to inspect its components.
        ParameterizedType paramType = (ParameterizedType) genericType;

        // The raw type should be java.util.List.
        assertThat(paramType.getRawType(), equalTo(java.util.List.class));

        // The type argument should be java.lang.String.
        Type[] typeArgs = paramType.getActualTypeArguments();
        assertThat(typeArgs, arrayWithSize(1));
        assertThat(typeArgs[0], equalTo(String.class));
    }
}
