package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

import static org.junit.Assert.*;

public class Injector_getGenericType_6_SBTest {

    // Simple class with a generic field to be used in the test
    public static class Sample {
        public List<String> list;
    }

    @Test
    public void testGetGenericType() throws Exception {
        // Obtain the reflective Field object for the generic field
        Field field = Sample.class.getField("list");

        // The Injector constructor expects: Field, MethodHandle, String name, String type.
        // For this test we only need the Field; the other arguments can be null/empty
        // because getGenericType() only inspects the Field.
        Injector injector = new Injector(field, (MethodHandle) null, null, null);

        // Invoke the method under test
        Type genericType = injector.getGenericType();

        // Verify that the returned type is a ParameterizedType representing List<String>
        assertTrue("Returned type should be a ParameterizedType", genericType instanceof ParameterizedType);
        ParameterizedType pType = (ParameterizedType) genericType;

        // Raw type must be java.util.List
        assertEquals("Raw type should be List", List.class, pType.getRawType());

        // There must be exactly one actual type argument and it must be String.class
        Type[] actualArgs = pType.getActualTypeArguments();
        assertEquals("List should have exactly one type argument", 1, actualArgs.length);
        assertEquals("Type argument should be String", String.class, actualArgs[0]);
    }
}
