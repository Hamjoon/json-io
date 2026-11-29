package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;

public class MetaUtils_matchArgumentsToParameters_5_SBDTest {

    // Dummy class used only for obtaining reflective Parameter objects
    private static class Dummy {
        // method with a primitive int and an object String parameter
        public void method(int i, String s) {
            // no implementation needed
        }
    }

    @Test
    public void testMatchArgumentsToParameters() throws Exception {
        // Arrange ------------------------------------------------------------
        // Obtain the Parameter[] for Dummy.method(int, String)
        Method method = Dummy.class.getMethod("method", int.class, String.class);
        Parameter[] parameters = method.getParameters();

        // Provide a collection that only contains a String value.
        // The int primitive has no matching value in the collection.
        Collection<Object> values = Arrays.asList("hello");

        // Mock a Converter. When asked to convert a null to an int primitive,
        // it should return a sentinel value (e.g., 42). All other interactions
        // are irrelevant for this test.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.isNull(), Mockito.eq(int.class))).thenReturn(42);

        // Act ----------------------------------------------------------------
        // useNull = true forces the method to use the converter for missing
        // primitive arguments.
        List<Object> result = MetaUtils.matchArgumentsToParameters(converter, values, parameters, true);

        // Assert -------------------------------------------------------------
        // The result list must have the same length as the parameter list (2).
        assertEquals("Result size should match number of parameters", parameters.length, result.size());

        // The first element corresponds to the primitive int parameter.
        // Because there was no int value in the input collection, the converter
        // should have been used, returning the stubbed value 42.
        assertEquals("First argument (int) should be the converted null value", 42, result.get(0));

        // The second element corresponds to the String parameter.
        // The only supplied value ("hello") should be matched to this slot.
        assertEquals("Second argument (String) should be the supplied value", "hello", result.get(1));
    }
}
