package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

public class Injector_getGenericType_6_STest {

    // Helper class containing fields with and without generic type information
    private static class TestClass {
        List<String> stringList;
        int primitiveField;
    }

    @Test
    public void testGetGenericType() throws NoSuchFieldException, JsonIoException {
        // ----- Test generic field -----
        Field genericField = TestClass.class.getDeclaredField("stringList");
        // Use the (Field, Object, String, String) constructor – the extra arguments are not needed for this test
        Injector genericInjector = new Injector(genericField, null, "", "");
        Type genericType = genericInjector.getGenericType();

        // Verify that the returned type is a ParameterizedType representing List<String>
        assertTrue("Expected a ParameterizedType for a generic field", genericType instanceof ParameterizedType);
        ParameterizedType paramType = (ParameterizedType) genericType;
        assertEquals("Raw type should be List", List.class, paramType.getRawType());
        Type[] actualArgs = paramType.getActualTypeArguments();
        assertEquals("There should be exactly one type argument", 1, actualArgs.length);
        assertEquals("Type argument should be String", String.class, actualArgs[0]);

        // ----- Test non‑generic (primitive) field -----
        Field primitiveField = TestClass.class.getDeclaredField("primitiveField");
        Injector primitiveInjector = new Injector(primitiveField, null, "", "");
        Type primitiveType = primitiveInjector.getGenericType();

        // For a non‑generic field the type should be the raw class (int.class)
        assertEquals("Non‑generic field should return its raw type", int.class, primitiveType);
    }
}
