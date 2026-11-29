package com.cedarsoftware.io;

import com.cedarsoftware.util.io.MetaUtils;
import com.cedarsoftware.util.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link MetaUtils#matchArgumentsToParameters(Converter, Collection, Parameter[], boolean)}.
 */
public class MetaUtils_matchArgumentsToParameters_5_STest {

    // A dummy class whose method signature will be used to obtain Parameter[] objects.
    private static class Dummy {
        // method with three parameters of different types
        public void target(String s, Integer i, List<String> list) { }
    }

    @Test
    public void testMatchArgumentsToParameters() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // 1. Obtain the Parameter[] for the Dummy.target method via reflection.
        Method method = Dummy.class.getDeclaredMethod("target", String.class, Integer.class, List.class);
        Parameter[] parameters = method.getParameters();

        // 2. Prepare a collection of argument values.
        //    - First argument matches the first parameter (String).
        //    - Second argument is a Long that needs to be converted to Integer.
        //    - No third argument is supplied; we expect a null placeholder because useNull = true.
        Collection<Object> values = new ArrayList<>();
        values.add("hello world");
        values.add(Long.valueOf(99L)); // will be converted to Integer by our mock Converter

        // 3. Create a mock Converter that can convert a Number to the requested target type.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
                .thenAnswer(invocation -> {
                    Object src = invocation.getArgument(0);
                    Class<?> target = invocation.getArgument(1);
                    // Simple conversion logic for the purpose of this test
                    if (target == Integer.class && src instanceof Number) {
                        return ((Number) src).intValue(); // convert to Integer
                    }
                    // otherwise return the source unchanged
                    return src;
                });

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        // useNull = true so that missing arguments are filled with null.
        List<Object> matched = MetaUtils.matchArgumentsToParameters(converter, values, parameters, true);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // The result list must have the same length as the parameter array.
        assertThat("Result size must equal number of parameters", matched, Matchers.hasSize(parameters.length));

        // Verify each element is correctly matched / converted.
        assertEquals("First argument should be the original String", "hello world", matched.get(0));
        assertEquals("Second argument should be converted to Integer", Integer.valueOf(99), matched.get(1));
        assertNull("Third argument should be null because it was not supplied", matched.get(2));

        // Verify that the converter was invoked exactly once for the Long → Integer conversion.
        Mockito.verify(converter, Mockito.times(1))
                .convert(Long.valueOf(99L), Integer.class);
        // No conversion should be attempted for the String argument.
        Mockito.verify(converter, Mockito.never())
                .convert(Mockito.eq("hello world"), Mockito.any());
    }
}
