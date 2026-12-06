package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.util.io.Converter;   // corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.*;

public class MetaUtils_matchArgumentsToParameters_5_SDTest {

    // A helper class whose method signature we will reflect to obtain Parameter[] objects.
    private static class Dummy {
        // The order of parameters is important for the test expectations.
        @SuppressWarnings("unused")
        private void targetMethod(String s, Integer i, List<String> list) { }
    }

    @Test
    public void testMatchArgumentsToParameters() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // 1. Obtain the Parameter[] for the method we want to test against.
        Method method = Dummy.class.getDeclaredMethod("targetMethod", String.class, Integer.class, List.class);
        Parameter[] parameters = method.getParameters();

        // 2. Prepare a collection of candidate argument values (intentionally out‑of‑order).
        List<Object> candidateValues = new ArrayList<>();
        candidateValues.add(123);                                 // matches Integer i
        candidateValues.add(Arrays.asList("x", "y"));            // matches List<String> list
        candidateValues.add("hello world");                       // matches String s

        // 3. Mock a Converter – MetaUtils does not use it for the matching logic we are testing,
        //    but the method signature requires a non‑null instance.
        Converter mockConverter = Mockito.mock(Converter.class);

        // ------------------------------------------------------------
        // Act – normal matching (useNull = false)
        // ------------------------------------------------------------
        List<Object> matched = MetaUtils.matchArgumentsToParameters(
                mockConverter,
                candidateValues,
                parameters,
                false);

        // ------------------------------------------------------------
        // Assert – the returned list must be ordered to the method's parameters.
        // ------------------------------------------------------------
        assertNotNull(matched);
        assertEquals("Result list size must equal number of parameters", parameters.length, matched.size());

        // Expected order: String, Integer, List
        assertThat(matched, contains("hello world", 123, (List<String>) Arrays.asList("x", "y")));

        // ------------------------------------------------------------
        // Act – matching with useNull = true and a missing List argument.
        // ------------------------------------------------------------
        // Remove the List value from the candidates to force a null placeholder.
        List<Object> incompleteValues = Arrays.asList(123, "only string");
        List<Object> matchedWithNull = MetaUtils.matchArgumentsToParameters(
                mockConverter,
                incompleteValues,
                parameters,
                true);

        // ------------------------------------------------------------
        // Assert – missing argument should be replaced by null.
        // ------------------------------------------------------------
        assertNotNull(matchedWithNull);
        assertEquals(parameters.length, matchedWithNull.size());

        // Expected order now: String, Integer, null (because List is missing)
        assertThat(matchedWithNull, contains("only string", 123, nullValue()));
    }
}
