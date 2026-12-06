package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

public class Injector_getGenericType_6_STest {

    // Helper class containing fields with generic and non‑generic types
    static class Sample {
        List<String> stringList;
        Map<String, Integer> stringIntegerMap;
        int primitiveInt;
    }

    @Test
    public void testGetGenericType() throws Exception {
        // ----- Test generic List<String> field -----
        Field listField = Sample.class.getDeclaredField("stringList");
        // Use the constructor that matches (Field, String, String, boolean)
        Injector listInjector = new Injector(listField, "", "", false);
        Type listGenericType = listInjector.getGenericType();

        assertTrue("List field should yield a ParameterizedType", listGenericType instanceof ParameterizedType);
        ParameterizedType listParamType = (ParameterizedType) listGenericType;
        assertEquals("Raw type of List field should be List.class", List.class, listParamType.getRawType());
        Type[] listArgs = listParamType.getActualTypeArguments();
        assertEquals("List should have exactly one type argument", 1, listArgs.length);
        assertEquals("List's type argument should be String.class", String.class, listArgs[0]);

        // ----- Test generic Map<String,Integer> field -----
        Field mapField = Sample.class.getDeclaredField("stringIntegerMap");
        Injector mapInjector = new Injector(mapField, "", "", false);
        Type mapGenericType = mapInjector.getGenericType();

        assertTrue("Map field should yield a ParameterizedType", mapGenericType instanceof ParameterizedType);
        ParameterizedType mapParamType = (ParameterizedType) mapGenericType;
        assertEquals("Raw type of Map field should be Map.class", Map.class, mapParamType.getRawType());
        Type[] mapArgs = mapParamType.getActualTypeArguments();
        assertEquals("Map should have exactly two type arguments", 2, mapArgs.length);
        assertEquals("Map's first type argument should be String.class", String.class, mapArgs[0]);
        assertEquals("Map's second type argument should be Integer.class", Integer.class, mapArgs[1]);

        // ----- Test non‑generic primitive field -----
        Field intField = Sample.class.getDeclaredField("primitiveInt");
        Injector intInjector = new Injector(intField, "", "", false);
        Type intGenericType = intInjector.getGenericType();

        // For non‑generic fields the generic type is the raw Class itself
        assertEquals("Primitive int field should return int.class as its generic type", int.class, intGenericType);
    }
}
