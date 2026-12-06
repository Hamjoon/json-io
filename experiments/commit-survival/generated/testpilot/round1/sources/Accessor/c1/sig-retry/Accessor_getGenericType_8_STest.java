package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.List;

public class Accessor_getGenericType_8_STest {

    @Test
    public void testGetGenericType() throws Exception {
        // Sample class with a generic field and a non‑generic field
        class Sample {
            public List<String> strings;
            public int number;
        }

        // ----- Test generic field -----
        Field listField = Sample.class.getField("strings");
        // The Accessor constructor now requires additional parameters.
        // For the purpose of this test we can safely pass nulls / defaults for the
        // MethodHandle and method‑name arguments because getGenericType() only
        // depends on the underlying Field.
        Accessor listAccessor = new Accessor(
                listField,
                (MethodHandle) null,   // getter handle (not needed for this test)
                null,                  // getter name
                null,                  // setter name
                false,                 // isGetter
                false                  // isSetter
        );
        java.lang.reflect.Type listType = listAccessor.getGenericType();

        // The type should be a ParameterizedType representing List<String>
        assertTrue("Expected a ParameterizedType for generic field", listType instanceof ParameterizedType);
        ParameterizedType pType = (ParameterizedType) listType;
        assertEquals("Raw type should be java.util.List", List.class, pType.getRawType());
        assertEquals("Actual type argument should be java.lang.String", String.class, pType.getActualTypeArguments()[0]);

        // ----- Test non‑generic field -----
        Field intField = Sample.class.getField("number");
        Accessor intAccessor = new Accessor(
                intField,
                (MethodHandle) null,
                null,
                null,
                false,
                false
        );
        java.lang.reflect.Type intType = intAccessor.getGenericType();

        // For a primitive field the generic type is the primitive class itself
        assertEquals("Non‑generic field should return its raw class", int.class, intType);
    }
}
