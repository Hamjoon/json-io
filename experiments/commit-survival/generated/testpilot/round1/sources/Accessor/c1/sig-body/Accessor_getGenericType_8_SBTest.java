package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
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

        // Create an Accessor instance wrapping the field.
        Accessor accessor = new Accessor(field);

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
