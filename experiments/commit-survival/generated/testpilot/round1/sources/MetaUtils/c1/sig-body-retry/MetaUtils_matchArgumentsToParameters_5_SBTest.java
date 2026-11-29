package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class MetaUtils_matchArgumentsToParameters_5_SBTest {

    // Dummy class used only to obtain reflective Parameter objects
    private static class Dummy {
        // method with a primitive, an object, and a generic collection parameter
        public void foo(int a, String b, List<String> c) { }
    }

    @Test
    public void testMatchArgumentsToParameters() throws Exception {
        // ------------------------------------------------------------
        // Arrange – obtain Parameter[] for the method we will test against
        // ------------------------------------------------------------
        Method method = Dummy.class.getDeclaredMethod("foo", int.class, String.class, List.class);
        Parameter[] parameters = method.getParameters();

        // ------------------------------------------------------------
        // Arrange – mock Converter
        // ------------------------------------------------------------
        Converter converter = mock(Converter.class);
        // When a null is converted to a primitive int, return 0 (default int value)
        when(converter.convert(isNull(), eq(int.class))).thenReturn(0);

        // ------------------------------------------------------------
        // Act & Assert – case 1: values that exactly match the parameter types
        // ------------------------------------------------------------
        Collection<Object> matchingValues = Arrays.asList(42, "hello", Arrays.asList("x"));
        List<Object> matched = MetaUtils.matchArgumentsToParameters(converter, matchingValues, parameters, false);

        assertEquals("Should have three matched arguments", 3, matched.size());
        assertEquals("First argument should be the supplied int", 42, matched.get(0));
        assertEquals("Second argument should be the supplied String", "hello", matched.get(1));
        assertEquals("Third argument should be the supplied List", Arrays.asList("x"), matched.get(2));

        // ------------------------------------------------------------
        // Act & Assert – case 2: no supplied values, useNull = true
        // ------------------------------------------------------------
        Collection<Object> emptyValues = Collections.emptyList();
        List<Object> defaults = MetaUtils.matchArgumentsToParameters(converter, emptyValues, parameters, true);

        assertEquals("Should have three default arguments", 3, defaults.size());
        // Primitive int gets a non‑null default via the mocked converter
        assertEquals("Primitive int should be converted from null to 0", 0, defaults.get(0));
        // Non‑primitive parameters receive null when useNull is true
        assertNull("String parameter should be null", defaults.get(1));
        assertNull("List parameter should be null", defaults.get(2));
    }
}
