package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.*;
import java.util.*;

public class Accessor_getGenericType_8_STest {

    // Sample class with various field types to exercise Accessor#getGenericType()
    private static class Sample {
        List<String> stringList;
        Map<String, Integer> stringIntegerMap;
        int primitiveInt;
        String simpleString;
    }

    /**
     * Helper method to create an {@link Accessor} instance using the constructor
     * that requires a {@link MethodHandle} and a few additional parameters.
     * The extra parameters are not needed for the purpose of these tests,
     * so we pass {@code null} / {@code false} values.
     */
    private static Accessor createAccessor(Field field) {
        // The Accessor constructor signature is:
        // Accessor(Field field, MethodHandle methodHandle,
        //          String name, String type, boolean isGetter, boolean isSetter)
        // For field‑only access we can safely supply nulls and false.
        return new Accessor(field, (MethodHandle) null, null, null, false, false);
    }

    @Test
    public void testGetGenericType() throws Exception {
        // ----- List<String> field -----
        Field listField = Sample.class.getDeclaredField("stringList");
        Accessor listAccessor = createAccessor(listField);
        Type listGeneric = listAccessor.getGenericType();

        assertTrue("List field should yield a ParameterizedType", listGeneric instanceof ParameterizedType);
        ParameterizedType listParam = (ParameterizedType) listGeneric;
        assertEquals("Raw type of List<String> should be List",
                List.class, listParam.getRawType());
        Type[] listArgs = listParam.getActualTypeArguments();
        assertEquals("List should have exactly one type argument", 1, listArgs.length);
        assertEquals("Type argument of List<String> should be String",
                String.class, listArgs[0]);

        // ----- Map<String,Integer> field -----
        Field mapField = Sample.class.getDeclaredField("stringIntegerMap");
        Accessor mapAccessor = createAccessor(mapField);
        Type mapGeneric = mapAccessor.getGenericType();

        assertTrue("Map field should yield a ParameterizedType", mapGeneric instanceof ParameterizedType);
        ParameterizedType mapParam = (ParameterizedType) mapGeneric;
        assertEquals("Raw type of Map<String,Integer> should be Map",
                Map.class, mapParam.getRawType());
        Type[] mapArgs = mapParam.getActualTypeArguments();
        assertEquals("Map should have exactly two type arguments", 2, mapArgs.length);
        assertEquals("First type argument of Map should be String",
                String.class, mapArgs[0]);
        assertEquals("Second type argument of Map should be Integer",
                Integer.class, mapArgs[1]);

        // ----- Primitive int field -----
        Field intField = Sample.class.getDeclaredField("primitiveInt");
        Accessor intAccessor = createAccessor(intField);
        Type intGeneric = intAccessor.getGenericType();

        assertTrue("Primitive int field should yield a Class", intGeneric instanceof Class);
        assertEquals("Generic type of primitive int field should be int.class",
                int.class, intGeneric);

        // ----- Simple String field (non‑parameterized) -----
        Field stringField = Sample.class.getDeclaredField("simpleString");
        Accessor stringAccessor = createAccessor(stringField);
        Type stringGeneric = stringAccessor.getGenericType();

        assertTrue("Simple String field should yield a Class", stringGeneric instanceof Class);
        assertEquals("Generic type of simple String field should be String.class",
                String.class, stringGeneric);
    }
}
