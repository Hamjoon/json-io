package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link MetaUtils#matchArgumentsToParameters(Converter, Collection, Parameter[], boolean)}.
 */
public class MetaUtils_matchArgumentsToParameters_5_SDTest {

    // Dummy class used only to obtain a Parameter[] via reflection.
    private static class Dummy {
        // The order of parameters is important for the test.
        public void targetMethod(String s, Integer i, Object o) { }
    }

    @Test
    public void testMatchArgumentsToParameters() throws Exception {
        // Arrange ------------------------------------------------------------
        // Obtain the Parameter[] for the method we want to match against.
        Method method = Dummy.class.getDeclaredMethod("targetMethod", String.class, Integer.class, Object.class);
        Parameter[] parameters = method.getParameters();

        // Create a collection of values in a different order than the parameters.
        Object third = new Object();                     // will match the Object parameter
        Collection<Object> values = Arrays.asList(
                42,                                        // Integer
                "hello",                                   // String
                third                                      // Object
        );

        // Act ----------------------------------------------------------------
        // The Converter argument is not used by the matching logic, so we pass null.
        List<Object> matched = MetaUtils.matchArgumentsToParameters(null, values, parameters, true);

        // Assert -------------------------------------------------------------
        // The result should be reordered to align with the method's parameter types.
        assertEquals("Result list should have the same size as the parameter array", parameters.length, matched.size());

        // Expected order: String, Integer, Object
        assertThat(matched, Matchers.contains(
                "hello",                // matches String parameter
                42,                     // matches Integer parameter
                third                   // matches Object parameter (same instance)
        ));
    }
}
