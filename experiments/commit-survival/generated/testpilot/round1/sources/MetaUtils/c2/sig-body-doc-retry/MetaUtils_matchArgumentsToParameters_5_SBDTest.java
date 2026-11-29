package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.util.io.Converter;   // <-- added import for Converter
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;

public class MetaUtils_matchArgumentsToParameters_5_SBDTest {

    // Dummy class used only to obtain a Method with known parameter types.
    private static class Dummy {
        // method signature: (Integer i, String s, int p)
        public void targetMethod(Integer i, String s, int p) { /* no‑op */ }
    }

    @Test
    public void testMatchArgumentsToParameters() {
        // Arrange ------------------------------------------------------------
        // Obtain the Parameter[] for the method we want to test against.
        Method method;
        try {
            method = Dummy.class.getDeclaredMethod("targetMethod", Integer.class, String.class, int.class);
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
        Parameter[] parameters = method.getParameters();

        // Values collection: contains an Integer and a String that match the first two parameters.
        Collection<Object> values = new ArrayList<>(Arrays.asList(5, "hello"));

        // Mock a Converter. We only need to define behaviour for converting null to a primitive int.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(isNull(), eq(int.class))).thenReturn(42);

        // Act ----------------------------------------------------------------
        // useNull = true so that missing values for non‑primitive parameters become null,
        // and missing values for primitive parameters are obtained via the converter.
        List<Object> result = MetaUtils.matchArgumentsToParameters(converter, values, parameters, true);

        // Assert -------------------------------------------------------------
        // The result list must have the same length as the parameter list.
        assertEquals("Result size must match number of parameters", parameters.length, result.size());

        // Expected ordering:
        // 1. Integer parameter gets the Integer value 5.
        // 2. String parameter gets the String value "hello".
        // 3. int primitive parameter has no matching value, so converter.convert(null, int.class) is used → 42.
        assertEquals("First argument should be the Integer 5", 5, result.get(0));
        assertEquals("Second argument should be the String \"hello\"", "hello", result.get(1));
        assertEquals("Third argument should be the primitive int supplied by the converter (42)", 42, result.get(2));
    }
}
