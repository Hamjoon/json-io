package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

public class ConvertableFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        /* -------------------------------------------------
         * Scenario 1 – JsonObject contains a direct value
         * ------------------------------------------------- */
        JsonObject jObjValue = mock(JsonObject.class);
        when(jObjValue.hasValue()).thenReturn(true);
        when(jObjValue.getValue()).thenReturn("42");               // raw value to be converted
        when(jObjValue.setFinishedTarget(any(), eq(true)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // mock the Converter that turns a String into an Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> converter = mock(Converter.class);
        when(converter.convert(eq("42"), eq(Integer.class))).thenReturn(42);

        // mock the Resolver to return the above converter
        Resolver resolver = mock(Resolver.class);
        when(resolver.getConverter()).thenReturn(converter);

        // Create a ConvertableFactory that expects Integer as its target type
        ConvertableFactory<Integer> factoryValue = new ConvertableFactory<Integer>(Integer.class) {
            @Override
            protected void resolveReferences(Resolver resolver, JsonObject jObj) {
                // No‑op for this test
            }
        };

        // Execute newInstance for the first scenario
        Object resultValue = factoryValue.newInstance(Integer.class, jObjValue, resolver);
        assertThat(resultValue, is(42));

        // Verify interactions for scenario 1
        verify(jObjValue).hasValue();
        verify(jObjValue).getValue();
        verify(converter).convert("42", Integer.class);
        verify(jObjValue).setFinishedTarget(42, true);


        /* -------------------------------------------------
         * Scenario 2 – JsonObject does NOT have a direct value
         * ------------------------------------------------- */
        JsonObject jObjNoValue = mock(JsonObject.class);
        when(jObjNoValue.hasValue()).thenReturn(false);
        // getJavaType() returning null forces the factory to fall back to its own type (Integer)
        when(jObjNoValue.getJavaType()).thenReturn(null);
        when(jObjNoValue.setFinishedTarget(any(), eq(true)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // mock conversion of the whole JsonObject into a String (just for test purposes)
        when(converter.convert(eq(jObjNoValue), eq(Integer.class))).thenReturn("converted-from-json");

        // Create another factory instance (same target type)
        ConvertableFactory<Integer> factoryNoValue = new ConvertableFactory<Integer>(Integer.class) {
            @Override
            protected void resolveReferences(Resolver resolver, JsonObject jObj) {
                // No‑op for this test
            }
        };

        // Execute newInstance for the second scenario
        Object resultNoValue = factoryNoValue.newInstance(Integer.class, jObjNoValue, resolver);
        assertThat(resultNoValue, is("converted-from-json"));

        // Verify interactions for scenario 2
        verify(jObjNoValue).hasValue();
        verify(jObjNoValue).getJavaType();
        verify(converter).convert(jObjNoValue, Integer.class);
        verify(jObjNoValue).setFinishedTarget("converted-from-json", true);
    }
}
