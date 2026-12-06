package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.*;

public class MetaUtils_matchArgumentsToParameters_5_SBTest {

    // Dummy class used only to obtain a Method with known parameter types
    private static class Dummy {
        // method with a primitive, a reference type and a generic collection
        @SuppressWarnings("unused")
        public void dummyMethod(int i, String s, List<String> list) { }
    }

    @Test
    public void testMatchArgumentsToParameters() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // 1. Obtain the Parameter[] for the dummy method
        Method method = Dummy.class.getDeclaredMethod("dummyMethod", int.class, String.class, List.class);
        Parameter[] parameters = method.getParameters();

        // 2. Prepare a collection of values that match only the non‑primitive parameters
        List<Object> suppliedValues = new ArrayList<>();
        String expectedString = "hello world";
        List<String> expectedList = Arrays.asList("one", "two");
        suppliedValues.add(expectedString);   // matches String parameter
        suppliedValues.add(expectedList);     // matches List<String> parameter

        // 3. Mock a Converter – we only need its convert(null, int.class) behaviour
        Converter mockConverter = Mockito.mock(Converter.class);
        // When convert is asked to convert a null to the primitive int type, return 0
        Mockito.when(mockConverter.convert(Mockito.isNull(), Mockito.eq(int.class))).thenReturn(0);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        // useNull = true forces the method to use the converter for missing primitive values
        List<Object> result = MetaUtils.matchArgumentsToParameters(
                mockConverter,
                suppliedValues,
                parameters,
                true);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // Verify we got three arguments back, in the same order as the method signature
        assertThat(result, hasSize(3));

        // 1st argument: primitive int – should be the value supplied by the mock converter
        assertThat(result.get(0), is((Object) 0));

        // 2nd argument: String – should be the exact String we supplied
        assertThat(result.get(1), sameInstance(expectedString));

        // 3rd argument: List<String> – should be the exact List we supplied
        assertThat(result.get(2), sameInstance(expectedList));

        // Verify that the converter was invoked exactly once for the primitive int
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(Mockito.isNull(), Mockito.eq(int.class));
        // No other conversions should have been requested
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
