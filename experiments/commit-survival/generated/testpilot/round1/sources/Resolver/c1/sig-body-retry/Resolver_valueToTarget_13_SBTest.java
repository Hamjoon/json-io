package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Resolver_valueToTarget_13_SBTest {

    @Test
    public void testValueToTarget() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a JsonObject that represents an int[] array
        // ------------------------------------------------------------
        JsonObject jsonObject = new JsonObject();

        // set the java type to int[]
        Field javaTypeField = JsonObject.class.getDeclaredField("javaType");
        javaTypeField.setAccessible(true);
        javaTypeField.set(jsonObject, int[].class);

        // set the underlying JSON array (as Object[])
        Object[] jsonArray = new Object[]{1, 2, 3};
        Field jsonArrayField = JsonObject.class.getDeclaredField("jsonArray");
        jsonArrayField.setAccessible(true);
        jsonArrayField.set(jsonObject, jsonArray);

        // ------------------------------------------------------------
        // Arrange – create a Resolver mock that calls real methods
        // ------------------------------------------------------------
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);

        // stub isConvertable to return true for int and int[]
        Mockito.when(resolver.isConvertable(int.class)).thenReturn(true);
        Mockito.when(resolver.isConvertable(int[].class)).thenReturn(true);

        // create a mock Converter that simply returns the supplied value
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // inject the mock converter into the resolver (field name is "converter")
        Field converterField = Resolver.class.getDeclaredField("converter");
        converterField.setAccessible(true);
        converterField.set(resolver, mockConverter);

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        boolean result = resolver.valueToTarget(jsonObject);

        // ------------------------------------------------------------
        // Assert – verify the method behaved as expected
        // ------------------------------------------------------------
        assertTrue("valueToTarget should return true for a convertible array", result);

        // retrieve the finished target from JsonObject (field name is "target")
        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Object target = targetField.get(jsonObject);

        assertNotNull("Target should have been set", target);
        assertTrue("Target should be an int[]", target.getClass().isArray()
                && target.getClass().getComponentType() == int.class);

        // compare the contents
        int[] expected = new int[]{1, 2, 3};
        int[] actual = (int[]) target;
        assertArrayEquals("The converted array should match the source values", expected, actual);
    }
}
