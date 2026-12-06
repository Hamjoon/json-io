package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.Arrays;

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
        // Arrange – create a Resolver spy and stub its helpers
        // ------------------------------------------------------------
        Resolver resolver = Mockito.spy(new Resolver());

        // stub isConvertable to return true for int and int[]
        Mockito.doReturn(true).when(resolver).isConvertable(int.class);
        Mockito.doReturn(true).when(resolver).isConvertable(int[].class);

        // create a mock converter that simply returns the supplied value (or casts for primitives)
        Object mockConverter = Mockito.mock(Class.forName("com.cedarsoftware.io.Converter"));
        // the convert method signature is: Object convert(Object source, Class<?> targetType)
        Mockito.when(
                ((com.cedarsoftware.io.Converter) mockConverter).convert(Mockito.any(), Mockito.any())
        ).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            Class<?> tgt = invocation.getArgument(1);
            // for primitive int conversion, just return the Integer value (auto‑unboxing works later)
            return src;
        });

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
        assertTrue("Target should be an int[]", target.getClass().isArray() && target.getClass().getComponentType() == int.class);

        // compare the contents
        int[] expected = new int[]{1, 2, 3};
        int[] actual = (int[]) target;
        assertArrayEquals("The converted array should match the source values", expected, actual);
    }
}
