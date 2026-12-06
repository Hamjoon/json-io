package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link MetaUtils#matchArgumentsToParameters(Converter, Collection, Parameter[], boolean)}.
 * The test verifies that when the supplied {@code values} collection contains fewer elements than
 * the method parameters, the method pads the result with {@code null} entries when {@code useNull}
 * is {@code true}.
 */
public class MetaUtils_matchArgumentsToParameters_5_STest {

    // Dummy class used only to obtain a Method with two parameters.
    private static class Dummy {
        // method with two parameters of different types
        @SuppressWarnings("unused")
        void twoParams(String s, int i) { }
    }

    /**
     * A very small {@link Converter} implementation that simply returns the supplied source
     * value unchanged. This is sufficient for the purpose of this test because we are only
     * interested in the padding behaviour of {@code matchArgumentsToParameters}, not in any
     * actual type conversion.
     */
    private static final Converter DUMMY_CONVERTER = new Converter() {
        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object source, Class<T> target) {
            // No conversion – just return the source (or null) as‑is.
            return (T) source;
        }
    };

    @Test
    public void testMatchArgumentsToParameters() throws Exception {
        // Obtain the Parameter[] for Dummy.twoParams(String, int)
        Method method = Dummy.class.getDeclaredMethod("twoParams", String.class, int.class);
        Parameter[] parameters = method.getParameters();

        // Provide only one argument; the second should be padded with null when useNull == true
        Collection<Object> suppliedValues = Collections.singletonList("onlyOne");

        // Call the method under test using the dummy converter
        List<Object> result = MetaUtils.matchArgumentsToParameters(
                DUMMY_CONVERTER,          // Converter (does nothing)
                suppliedValues,
                parameters,
                true                      // useNull – pad missing arguments with null
        );

        // Verify that the result list has the same length as the parameter array
        assertEquals("Result size must match number of parameters", parameters.length, result.size());

        // Verify the first element is the supplied value
        assertEquals("First argument should be the supplied value", "onlyOne", result.get(0));

        // Verify the second element is null because we asked to pad missing arguments with null
        assertNull("Second argument should be null when useNull is true and no value supplied", result.get(1));
    }
}
