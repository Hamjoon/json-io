package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Resolver_valueToTarget_13_SBTest {

    @Test
    public void testValueToTarget() throws Exception {
        // ----- arrange --------------------------------------------------------
        // Create a real JsonObject and then spy it so we can verify setFinishedTarget()
        JsonObject realJson = new JsonObject();
        JsonObject json = Mockito.spy(realJson);

        // Set the javaType to an int[] (array of a convertable type)
        Field javaTypeField = JsonObject.class.getDeclaredField("javaType");
        javaTypeField.setAccessible(true);
        javaTypeField.set(json, int[].class);

        // Provide a JSON array of three numbers (as plain Integer objects)
        Object[] jsonArray = new Object[]{1, 2, 3};

        // JsonObject stores its JSON array in a field called "jsonArray"
        // (the actual name in the library is "jsonArray"; we set it via reflection)
        Field jsonArrayField = JsonObject.class.getDeclaredField("jsonArray");
        jsonArrayField.setAccessible(true);
        jsonArrayField.set(json, jsonArray);

        // Mock the Converter used by Resolver so that it simply returns the source value
        Converter mockConverter = mock(Converter.class);
        // The Resolver will call converter.convert(element, componentType) for each array element.
        // We make it return the element unchanged.
        when(mockConverter.convert(any(), any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Create a Resolver instance and inject the mock Converter via reflection
        Resolver resolver = new Resolver();
        Field converterField = Resolver.class.getDeclaredField("converter");
        converterField.setAccessible(true);
        converterField.set(resolver, mockConverter);

        // ----- act ------------------------------------------------------------
        boolean result = resolver.valueToTarget(json);

        // ----- assert ---------------------------------------------------------
        // The method should have returned true (conversion succeeded)
        assertTrue("valueToTarget should return true for a convertible array", result);

        // Verify that the converter was called exactly three times (once per element)
        verify(mockConverter, times(3)).convert(any(), eq(int.class));

        // Capture the argument passed to setFinishedTarget on the JsonObject spy
        // The first argument should be an int[] with the same values as jsonArray
        // The second argument should be true (finished flag)
        verify(json, times(1)).setFinishedTarget(argThat(target -> {
            // target must be an int[] of length 3 with values 1,2,3
            if (!target.getClass().isArray()) return false;
            if (Array.getLength(target) != 3) return false;
            return Array.getInt(target, 0) == 1 &&
                   Array.getInt(target, 1) == 2 &&
                   Array.getInt(target, 2) == 3;
        }), eq(true));
    }
}
