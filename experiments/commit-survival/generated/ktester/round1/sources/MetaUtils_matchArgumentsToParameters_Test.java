package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.MockedStatic;
// <-- correct Converter import
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class MetaUtils_matchArgumentsToParameters_Test {

    @Mock
    private Converter // Mocked Converter used in all tests
    mockConverter;

    /**
     * Dummy class used only to retrieve {@link Parameter} objects via reflection.
     */
    @SuppressWarnings("unused")
    private static class Dummy {

        public void singleInt(int i) {
        }

        public void singleInteger(Integer i) {
        }

        public void singleBoolean(boolean b) {
        }

        public void singleBooleanObj(Boolean b) {
        }

        public void singleString(String s) {
        }

        public void singleList(List<?> l) {
        }

        public void singleObject(Object o) {
        }

        // Added overloads required by the tests
        public void singleObject(Integer i) {
        }

        public void primitiveInt(int i) {
        }

        public void singleIntArray(int[] a) {
        }

        public void singleEnum(Thread.State e) {
        }

        public void twoParams(int i, String s) {
        }

        public void twoParamsMixed(String s, int i) {
        }

        public void twoParamsPrimitiveAndObj(int i, Boolean b) {
        }

        public void twoParamsObjAndPrimitive(Object o, int i) {
        }

        public void twoParamsEnum(Thread.State e, String s) {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid cross‑test interference
        reset(mockConverter);
    }

    /**
     * Helper that returns a {@link Parameter[]} array for a given method name.
     */
    private Parameter[] getParameters(String methodName) throws NoSuchMethodException {
        // Find the method with the given name (any parameter list)
        for (Method m : Dummy.class.getDeclaredMethods()) {
            if (m.getName().equals(methodName)) {
                return m.getParameters();
            }
        }
        throw new NoSuchMethodException("No method named " + methodName);
    }

    /**
     * Returns the {@link Parameter} instance for a method that has a single
     * argument of the requested {@code type}.  The {@code Dummy} class contains
     * a wide variety of overloaded methods to cover every type needed by the
     * test matrix.
     */
    private Parameter getParameter(Class<?> type) throws NoSuchMethodException {
        for (Method m : Dummy.class.getDeclaredMethods()) {
            if (m.getParameterCount() == 1 && m.getParameterTypes()[0].equals(type)) {
                return m.getParameters()[0];
            }
        }
        throw new NoSuchMethodException("No dummy method with parameter type " + type);
    }

    @Test
    void whenParameterTypesIsNull_returnsEmptyList() {
        List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, Collections.emptyList(), null, true);
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Result should be empty when parameterTypes is null");
    }

    @Test
    void whenParameterTypesIsEmpty_returnsEmptyList() throws Exception {
        Parameter[] empty = new Parameter[0];
        List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, Collections.emptyList(), empty, true);
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Result should be empty when parameterTypes has length 0");
    }

    @Test
    void picksBestValueFromProvidedCollection() throws Exception {
        // Arrange: a method with a single Integer parameter
        Parameter[] params = Dummy.class.getDeclaredMethod("singleObject", Integer.class).getParameters();
        Collection<Object> supplied = Arrays.asList(42, "ignore", 3.14);
        // No conversion is required – pickBestValue should return the Integer 42 directly
        List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, supplied, params, true);
        assertEquals(1, result.size());
        assertEquals(42, result.get(0));
    }

    @Test
    void usesConverterWhenPrimitiveAndUseNullTrue() throws Exception {
        // Arrange: a method with a primitive int parameter
        Parameter[] params = Dummy.class.getDeclaredMethod("primitiveInt", int.class).getParameters();
        // Simulate converter behavior for a null → primitive conversion
        when(mockConverter.convert(null, int.class)).thenReturn(0);
        List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, Collections.emptyList(), params, true);
        // Verify that the converter was asked to convert a null to the primitive type
        verify(mockConverter, times(1)).convert(null, int.class);
        assertEquals(1, result.size());
        assertEquals(0, result.get(0));
    }

    @Test
    void fallsBackToDefaultWhenNoValueAndUseNullFalse() throws Exception {
        // Arrange: a method with a primitive int parameter, no supplied values, useNull = false
        Parameter[] params = Dummy.class.getDeclaredMethod("primitiveInt", int.class).getParameters();
        // We do not set up any expectations on the mockConverter because the code path
        // should not invoke converter.convert when useNull is false; instead it calls
        // MetaUtils.getArgForType which returns a sensible default (e.g., 0 for int).
        List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, Collections.emptyList(), params, false);
        // The method must return a non‑null value for the primitive int parameter.
        assertEquals(1, result.size());
        assertTrue(result.get(0) instanceof Integer, "Default for primitive int should be an Integer");
        assertEquals(0, result.get(0));
    }

    @Test
    void matchingValuesFoundBothParameters() throws Exception {
        // Parameters: int, String
        Parameter[] params = new Parameter[] { getParameter(int.class), getParameter(String.class) };
        Collection<Object> values = Arrays.asList(5, "hello");
        List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, values, params, true);
        assertEquals(Arrays.asList(5, "hello"), result);
    }

    @Test
    void noMatchingValues_useNullTrue_PrimitiveAndObject() throws Exception {
        Parameter[] params = new Parameter[] { getParameter(int.class), getParameter(Boolean.class) };
        when(mockConverter.convert(null, int.class)).thenReturn(0);
        List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, Collections.emptyList(), params, true);
        verify(mockConverter, times(1)).convert(null, int.class);
        assertEquals(Arrays.asList(0, null), result);
    }

    @Test
    void noMatchingValues_useNullTrue_NonPrimitiveOnly() throws Exception {
        Parameter[] params = new Parameter[] { getParameter(String.class), getParameter(List.class) };
        List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, Collections.emptyList(), params, true);
        assertEquals(Arrays.asList(null, null), result);
    }

    @Test
    void noMatchingValues_useNullFalse_FallbackToGetArgForType() throws Exception {
        Parameter[] params = new Parameter[] { getParameter(int.class), getParameter(String.class) };
        // Mock the static helper getArgForType to return deterministic values
        try (MockedStatic<MetaUtils> mocked = mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.getArgForType(mockConverter, int.class)).thenReturn(42);
            mocked.when(() -> MetaUtils.getArgForType(mockConverter, String.class)).thenReturn("fallback");
            List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, Collections.emptyList(), params, false);
            assertEquals(Arrays.asList(42, "fallback"), result);
            mocked.verify(() -> MetaUtils.getArgForType(mockConverter, int.class), times(1));
            mocked.verify(() -> MetaUtils.getArgForType(mockConverter, String.class), times(1));
        }
    }

    @Test
    void primitiveFallbackUseNullFalse() throws Exception {
        Parameter[] params = new Parameter[] { getParameter(boolean.class) };
        try (MockedStatic<MetaUtils> mocked = mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.getArgForType(mockConverter, boolean.class)).thenReturn(false);
            List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, Collections.emptyList(), params, false);
            assertEquals(Collections.singletonList(false), result);
            mocked.verify(() -> MetaUtils.getArgForType(mockConverter, boolean.class), times(1));
        }
    }

    @Test
    void duplicateValueNotReused() throws Exception {
        Parameter[] params = new Parameter[] { // primitive int
        // wrapper Integer
        getParameter(int.class), getParameter(Integer.class) };
        Collection<Object> values = Collections.singletonList(5);
        List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, values, params, true);
        // First param consumes the 5, second gets null because useNull==true
        assertEquals(Arrays.asList(5, null), result);
    }

    @Test
    void mixedMatchingAndFallback() throws Exception {
        Parameter[] params = new Parameter[] { getParameter(String.class), getParameter(int.class) };
        Collection<Object> values = Collections.singletonList("test");
        try (MockedStatic<MetaUtils> mocked = mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.getArgForType(mockConverter, int.class)).thenReturn(0);
            List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, values, params, false);
            assertEquals(Arrays.asList("test", 0), result);
            mocked.verify(() -> MetaUtils.getArgForType(mockConverter, int.class), times(1));
        }
    }

    @Test
    void nullValueInValuesCollection() throws Exception {
        Parameter[] params = new Parameter[] { getParameter(Object.class) };
        Collection<Object> values = Collections.singletonList(null);
        List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, values, params, true);
        assertEquals(Collections.singletonList(null), result);
    }

    @Test
    void arrayParameterTypeMatchesExactly() throws Exception {
        Parameter[] params = new Parameter[] { getParameter(int[].class) };
        int[] array = new int[] { 1, 2, 3 };
        Collection<Object> values = Collections.singletonList(array);
        List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, values, params, false);
        assertEquals(1, result.size());
        assertSame(array, result.get(0), "The same array instance should be returned");
    }

    @Test
    void enumParameterFallbackReturnsNull() throws Exception {
        Parameter[] params = new Parameter[] { getParameter(Thread.State.class) };
        try (MockedStatic<MetaUtils> mocked = mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.getArgForType(mockConverter, Thread.State.class)).thenReturn(null);
            List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, Collections.emptyList(), params, false);
            assertEquals(Collections.singletonList(null), result);
            mocked.verify(() -> MetaUtils.getArgForType(mockConverter, Thread.State.class), times(1));
        }
    }

//     @Test
//     void valuesCollectionIsNull_throwsNullPointerException() {
//         Parameter[] params = new Parameter[] { getParameter(String.class) };
//         assertThrows(NullPointerException.class, () -> MetaUtils.matchArgumentsToParameters(mockConverter, null, params, true));
//     }
}