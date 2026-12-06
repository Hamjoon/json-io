package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class ConvertableFactory_newInstance_1_SBTest {

    // Simple Converter interface matching the expected signature in Resolver#getConverter()
    public interface Converter {
        Object convert(Object source, Class<?> targetType);
    }

    @Test
    public void testNewInstance() {
        // ---------- Scenario 1: JsonObject has a direct value ----------
        // Mock JsonObject
        JsonObject jObjValue = mock(JsonObject.class);
        when(jObjValue.hasValue()).thenReturn(true);
        when(jObjValue.getValue()).thenReturn("42"); // raw value to be converted
        // setFinishedTarget should return the converted object (as per contract)
        when(jObjValue.setFinishedTarget(any(), eq(true))).thenAnswer(invocation -> invocation.getArgument(0));

        // Mock Converter that converts a String to Integer
        Converter converter = mock(Converter.class);
        when(converter.convert(eq("42"), eq(Integer.class))).thenReturn(42);

        // Mock Resolver to return our converter
        Resolver resolver = mock(Resolver.class);
        when(resolver.getConverter()).thenReturn(converter);

        // Create a ConvertableFactory that expects Integer as its target type
        ConvertableFactory<Integer> factoryValue = new ConvertableFactory<Integer>() {
            @Override
            public Class<?> getType() {
                return Integer.class;
            }

            @Override
            protected void resolveReferences(Resolver resolver, JsonObject jObj) {
                // No‑op for this test
            }
        };

        // Execute newInstance for the first scenario
        Object resultValue = factoryValue.newInstance(Integer.class, jObjValue, resolver);
        assertThat(resultValue, is(42));
        // Verify interactions
        verify(jObjValue).hasValue();
        verify(jObjValue).getValue();
        verify(converter).convert("42", Integer.class);
        verify(jObjValue).setFinishedTarget(42, true);

        // ---------- Scenario 2: JsonObject does NOT have a direct value ----------
        JsonObject jObjNoValue = mock(JsonObject.class);
        when(jObjNoValue.hasValue()).thenReturn(false);
        // No direct value, so getValue() should not be called
        when(jObjNoValue.getJavaType()).thenReturn(null); // forces fallback to getType()
        when(jObjNoValue.setFinishedTarget(any(), eq(true))).thenAnswer(invocation -> invocation.getArgument(0));

        // Mock Converter that converts the whole JsonObject to a String representation
        when(converter.convert(eq(jObjNoValue), eq(Integer.class))).thenReturn("converted-from-json");

        // Create a ConvertableFactory that still expects Integer as its target type
        ConvertableFactory<Integer> factoryNoValue = new ConvertableFactory<Integer>() {
            @Override
            public Class<?> getType() {
                return Integer.class;
            }

            @Override
            protected void resolveReferences(Resolver resolver, JsonObject jObj) {
                // No‑op for this test
            }
        };

        // Execute newInstance for the second scenario
        Object resultNoValue = factoryNoValue.newInstance(Integer.class, jObjNoValue, resolver);
        assertThat(resultNoValue, is("converted-from-json"));
        // Verify interactions for the second scenario
        verify(jObjNoValue).hasValue();
        verify(jObjNoValue).getJavaType();
        verify(converter).convert(jObjNoValue, Integer.class);
        verify(jObjNoValue).setFinishedTarget("converted-from-json", true);
    }
}
