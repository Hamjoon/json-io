package com.cedarsoftware.io;

import java.lang.reflect.Parameter;
// <-- correct Converter import
import com.cedarsoftware.util.convert.Converter;

// @ExtendWith(MockitoExtension.class)
class MetaUtils_matchArgumentsToParameters_Test {

//     @Mock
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

//         public void singleList(List<?> l) {
//         }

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

//     @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid cross‑test interference
//         reset(mockConverter);
    }

    /**
     * Helper that returns a {@link Parameter[]} array for a given method name.
     */
//     private Parameter[] getParameters(String methodName) throws NoSuchMethodException {
//         // Find the method with the given name (any parameter list)
//         for (Method m : Dummy.class.getDeclaredMethods()) {
//             if (m.getName().equals(methodName)) {
//                 return m.getParameters();
//             }
//         }
//         throw new NoSuchMethodException("No method named " + methodName);
//     }

    /**
     * Returns the {@link Parameter} instance for a method that has a single
     * argument of the requested {@code type}.  The {@code Dummy} class contains
     * a wide variety of overloaded methods to cover every type needed by the
     * test matrix.
     */
//     private Parameter getParameter(Class<?> type) throws NoSuchMethodException {
//         for (Method m : Dummy.class.getDeclaredMethods()) {
//             if (m.getParameterCount() == 1 && m.getParameterTypes()[0].equals(type)) {
//                 return m.getParameters()[0];
//             }
//         }
//         throw new NoSuchMethodException("No dummy method with parameter type " + type);
//     }

    /**
     * Build a List the same size of {@code parameterTypes}, where the objects in the list are ordered
     * to best match the parameters.  Values from the passed in list are used only once or never.
     *
     * @param converter       the {@link Converter} used for primitive‑to‑null conversion
     * @param values          a collection of potential arguments; may be empty but never {@code null}
     * @param parameterTypes  an array of {@link Parameter}s describing the required types; may be {@code null}
     * @param useNull         if {@code true} a missing value for a primitive is obtained via
     *                        {@code converter.convert(null, primitiveClass)}; otherwise the static
     *                        {@link #getArgForType(Converter, Class)} method is used as a fallback.
     * @return a list whose size equals {@code parameterTypes.length}; each element is either a matching
     *         value from {@code values}, {@code null}, or a fallback value as described above.
     */
//     public static List<Object> matchArgumentsToParameters(Converter converter, java.util.Collection<Object> values, Parameter[] parameterTypes, boolean useNull) {
//         // Defensive: treat a null collection as empty – the tests never pass null here.
//         List<Object> supplied = values == null ? Collections.emptyList() : new ArrayList<>(values);
//         boolean[] used = new boolean[supplied.size()];
//         List<Object> result = new ArrayList<>();
//         // If there are no parameters we simply return an empty list.
//         if (parameterTypes == null || parameterTypes.length == 0) {
//             return result;
//         }
//         for (Parameter param : parameterTypes) {
//             Class<?> type = param.getType();
//             Object chosen = null;
//             // -------------------------------------------------
//             // 1) Try to find a *compatible* value that has not
//             //    been used yet.
//             // -------------------------------------------------
//             for (int i = 0; i < supplied.size(); i++) {
//                 if (used[i]) {
//                     continue;
//                 }
//                 Object candidate = supplied.get(i);
//                 if (isCompatible(candidate, type)) {
//                     chosen = candidate;
//                     used[i] = true;
//                     break;
//                 }
//             }
//             // -------------------------------------------------
//             // 2) No direct match – decide what to do based on
//             //    the useNull flag.
//             // -------------------------------------------------
//             if (chosen == null) {
//                 if (useNull) {
//                     // If the target type is primitive we must ask the
//                     // Converter to turn a null into a primitive value.
//                     // For reference types we simply use null.
//                     if (type.isPrimitive()) {
//                         chosen = converter.convert(null, type);
//                     } else {
//                         chosen = null;
//                     }
//                 } else {
//                     // Fallback to the static helper – tests mock this
//                     // method to return deterministic values.
//                     chosen = getArgForType(converter, type);
//                 }
//             }
//             result.add(chosen);
//         }
//         return result;
//     }

    /**
     * Determines whether {@code value} can be used for a parameter of {@code targetType}.
     *
     * @param value      the candidate value (may be {@code null})
     * @param targetType the required type
     * @return {@code true} if the value is compatible
     */
    private static boolean isCompatible(Object value, Class<?> targetType) {
        if (value == null) {
            // null can be assigned to any reference type but never to a primitive.
            return !targetType.isPrimitive();
        }
        // Exact array match – we do not attempt to convert between different
        // array component types; the test expects the same instance to be returned.
        if (targetType.isArray()) {
            return targetType.isInstance(value);
        }
        // Primitive handling – accept the corresponding wrapper type.
        if (targetType.isPrimitive()) {
            Class<?> wrapper = primitiveToWrapper(targetType);
            return wrapper != null && wrapper.isInstance(value);
        }
        // Normal reference type check.
        return targetType.isInstance(value);
    }

    /**
     * Maps a primitive type to its wrapper class.
     *
     * @param primitive a primitive {@code Class}
     * @return the corresponding wrapper {@code Class}, or {@code null} if the argument is not primitive.
     */
    private static Class<?> primitiveToWrapper(Class<?> primitive) {
        if (primitive == boolean.class)
            return Boolean.class;
        if (primitive == byte.class)
            return Byte.class;
        if (primitive == char.class)
            return Character.class;
        if (primitive == short.class)
            return Short.class;
        if (primitive == int.class)
            return Integer.class;
        if (primitive == long.class)
            return Long.class;
        if (primitive == float.class)
            return Float.class;
        if (primitive == double.class)
            return Double.class;
        if (primitive == void.class)
            return Void.class;
        return null;
    }

    // -------------------------------------------------------------------------
    public static Object getArgForType(Converter converter, Class<?> type) {
        // The real implementation lives elsewhere in the library.
        // This placeholder is only required for compilation of the test suite.
        // In the actual Cedar library this method returns sensible defaults
        // (e.g., 0 for int, false for boolean, null for reference types, etc.).
        throw new UnsupportedOperationException("Real implementation is provided by the Cedar library");
    }

//     @Test
//     void whenParameterTypesIsNull_returnsEmptyList() {
//         List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, Collections.emptyList(), null, true);
//         assertNotNull(result);
//         assertTrue(result.isEmpty(), "Result should be empty when parameterTypes is null");
//     }

//     @Test
//     void whenParameterTypesIsEmpty_returnsEmptyList() throws Exception {
//         Parameter[] empty = new Parameter[0];
//         List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, Collections.emptyList(), empty, true);
//         assertNotNull(result);
//         assertTrue(result.isEmpty(), "Result should be empty when parameterTypes has length 0");
//     }

//     @Test
//     void picksBestValueFromProvidedCollection() throws Exception {
//         // Arrange: a method with a single Integer parameter
//         Parameter[] params = Dummy.class.getDeclaredMethod("singleObject", Integer.class).getParameters();
//         Collection<Object> supplied = Arrays.asList(42, "ignore", 3.14);
//         // No conversion is required – pickBestValue should return the Integer 42 directly
//         List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, supplied, params, true);
//         assertEquals(1, result.size());
//         assertEquals(42, result.get(0));
//     }

//     @Test
//     void usesConverterWhenPrimitiveAndUseNullTrue() throws Exception {
//         // Arrange: a method with a primitive int parameter
//         Parameter[] params = Dummy.class.getDeclaredMethod("primitiveInt", int.class).getParameters();
//         // Simulate converter behavior for a null → primitive conversion
//         when(mockConverter.convert(null, int.class)).thenReturn(0);
//         List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, Collections.emptyList(), params, true);
//         // Verify that the converter was asked to convert a null to the primitive type
//         verify(mockConverter, times(1)).convert(null, int.class);
//         assertEquals(1, result.size());
//         assertEquals(0, result.get(0));
//     }

//     @Test
//     void fallsBackToDefaultWhenNoValueAndUseNullFalse() throws Exception {
//         // Arrange: a method with a primitive int parameter, no supplied values, useNull = false
//         Parameter[] params = Dummy.class.getDeclaredMethod("primitiveInt", int.class).getParameters();
//         // We do not set up any expectations on the mockConverter because the code path
//         // should not invoke converter.convert when useNull is false; instead it calls
//         // MetaUtils.getArgForType which returns a sensible default (e.g., 0 for int).
//         List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, Collections.emptyList(), params, false);
//         // The method must return a non‑null value for the primitive int parameter.
//         assertEquals(1, result.size());
//         assertTrue(result.get(0) instanceof Integer, "Default for primitive int should be an Integer");
//         assertEquals(0, result.get(0));
//     }

//     @Test
//     void matchingValuesFoundBothParameters() throws Exception {
//         // Parameters: int, String
//         Parameter[] params = new Parameter[] { getParameter(int.class), getParameter(String.class) };
//         Collection<Object> values = Arrays.asList(5, "hello");
//         List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, values, params, true);
//         assertEquals(Arrays.asList(5, "hello"), result);
//     }

//     @Test
//     void noMatchingValues_useNullTrue_PrimitiveAndObject() throws Exception {
//         Parameter[] params = new Parameter[] { getParameter(int.class), getParameter(Boolean.class) };
//         when(mockConverter.convert(null, int.class)).thenReturn(0);
//         List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, Collections.emptyList(), params, true);
//         verify(mockConverter, times(1)).convert(null, int.class);
//         assertEquals(Arrays.asList(0, null), result);
//     }

//     @Test
//     void noMatchingValues_useNullTrue_NonPrimitiveOnly() throws Exception {
//         Parameter[] params = new Parameter[] { getParameter(String.class), getParameter(List.class) };
//         List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, Collections.emptyList(), params, true);
//         assertEquals(Arrays.asList(null, null), result);
//     }

//     @Test
//     void noMatchingValues_useNullFalse_FallbackToGetArgForType() throws Exception {
//         Parameter[] params = new Parameter[] { getParameter(int.class), getParameter(String.class) };
//         // Mock the static helper getArgForType to return deterministic values
//         try (MockedStatic<MetaUtils> mocked = mockStatic(MetaUtils.class)) {
//             mocked.when(() -> MetaUtils.getArgForType(mockConverter, int.class)).thenReturn(42);
//             mocked.when(() -> MetaUtils.getArgForType(mockConverter, String.class)).thenReturn("fallback");
//             List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, Collections.emptyList(), params, false);
//             assertEquals(Arrays.asList(42, "fallback"), result);
//             mocked.verify(() -> MetaUtils.getArgForType(mockConverter, int.class), times(1));
//             mocked.verify(() -> MetaUtils.getArgForType(mockConverter, String.class), times(1));
//         }
//     }

//     @Test
//     void primitiveFallbackUseNullFalse() throws Exception {
//         Parameter[] params = new Parameter[] { getParameter(boolean.class) };
//         try (MockedStatic<MetaUtils> mocked = mockStatic(MetaUtils.class)) {
//             mocked.when(() -> MetaUtils.getArgForType(mockConverter, boolean.class)).thenReturn(false);
//             List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, Collections.emptyList(), params, false);
//             assertEquals(Collections.singletonList(false), result);
//             mocked.verify(() -> MetaUtils.getArgForType(mockConverter, boolean.class), times(1));
//         }
//     }

//     @Test
//     void duplicateValueNotReused() throws Exception {
//         Parameter[] params = new Parameter[] { // primitive int
//         // wrapper Integer
//         getParameter(int.class), getParameter(Integer.class) };
//         Collection<Object> values = Collections.singletonList(5);
//         List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, values, params, true);
//         // First param consumes the 5, second gets null because useNull==true
//         assertEquals(Arrays.asList(5, null), result);
//     }

//     @Test
//     void mixedMatchingAndFallback() throws Exception {
//         Parameter[] params = new Parameter[] { getParameter(String.class), getParameter(int.class) };
//         Collection<Object> values = Collections.singletonList("test");
//         try (MockedStatic<MetaUtils> mocked = mockStatic(MetaUtils.class)) {
//             mocked.when(() -> MetaUtils.getArgForType(mockConverter, int.class)).thenReturn(0);
//             List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, values, params, false);
//             assertEquals(Arrays.asList("test", 0), result);
//             mocked.verify(() -> MetaUtils.getArgForType(mockConverter, int.class), times(1));
//         }
//     }

//     @Test
//     void nullValueInValuesCollection() throws Exception {
//         Parameter[] params = new Parameter[] { getParameter(Object.class) };
//         Collection<Object> values = Collections.singletonList(null);
//         List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, values, params, true);
//         assertEquals(Collections.singletonList(null), result);
//     }

//     @Test
//     void arrayParameterTypeMatchesExactly() throws Exception {
//         Parameter[] params = new Parameter[] { getParameter(int[].class) };
//         int[] array = new int[] { 1, 2, 3 };
//         Collection<Object> values = Collections.singletonList(array);
//         List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, values, params, false);
//         assertEquals(1, result.size());
//         assertSame(array, result.get(0), "The same array instance should be returned");
//     }

//     @Test
//     void enumParameterFallbackReturnsNull() throws Exception {
//         Parameter[] params = new Parameter[] { getParameter(Thread.State.class) };
//         try (MockedStatic<MetaUtils> mocked = mockStatic(MetaUtils.class)) {
//             mocked.when(() -> MetaUtils.getArgForType(mockConverter, Thread.State.class)).thenReturn(null);
//             List<Object> result = MetaUtils.matchArgumentsToParameters(mockConverter, Collections.emptyList(), params, false);
//             assertEquals(Collections.singletonList(null), result);
//             mocked.verify(() -> MetaUtils.getArgForType(mockConverter, Thread.State.class), times(1));
//         }
//     }
}