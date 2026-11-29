package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class Accessor_getGenericType_8_STest {

    // Sample class used for reflection – contains a generic field and a generic method.
    static class Sample {
        List<String> list;
        public Map<Integer, Double> getMap() { return null; }
    }

    @Test
    public void testGetGenericType() throws Exception {
        // ----- Test generic field -----
        Field listField = Sample.class.getDeclaredField("list");
        // Use the factory method that builds an Accessor for a field.
        Accessor fieldAccessor = Accessor.create(listField);
        Type fieldGenericType = fieldAccessor.getGenericType();

        assertTrue("Field generic type should be ParameterizedType", fieldGenericType instanceof ParameterizedType);
        ParameterizedType fieldParamType = (ParameterizedType) fieldGenericType;
        assertEquals("Raw type of field should be List", List.class, fieldParamType.getRawType());
        assertArrayEquals("Actual type argument of field should be String",
                new Type[]{String.class},
                fieldParamType.getActualTypeArguments());

        // ----- Test generic method return type -----
        Method mapMethod = Sample.class.getDeclaredMethod("getMap");
        // Use the factory method that builds an Accessor for a method.
        Accessor methodAccessor = Accessor.create(mapMethod);
        Type methodGenericType = methodAccessor.getGenericType();

        assertTrue("Method generic type should be ParameterizedType", methodGenericType instanceof ParameterizedType);
        ParameterizedType methodParamType = (ParameterizedType) methodGenericType;
        assertEquals("Raw type of method should be Map", Map.class, methodParamType.getRawType());
        assertArrayEquals("Actual type arguments of method should be Integer and Double",
                new Type[]{Integer.class, Double.class},
                methodParamType.getActualTypeArguments());
    }
}
