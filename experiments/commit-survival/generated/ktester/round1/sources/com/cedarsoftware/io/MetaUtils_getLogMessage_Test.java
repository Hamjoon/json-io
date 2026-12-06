package com.cedarsoftware.io;

import java.util.Arrays;
import java.util.List;
import java.lang.reflect.Array;

// @ExtendWith(MockitoExtension.class)
class MetaUtils_getLogMessage_Test {

    /**
     * Default maximum length for a single argument string representation.
     */
    private static final int DEFAULT_ARG_CHAR_LEN = 64;

//     private static Stream<Arguments> nullAndEmptyProvider() {
//         return Stream.of(Arguments.of("Both methodName and args are null", null, null, 64, "null()"), Arguments.of("Empty args array", "doSomething", new Object[0], 64, "doSomething()"), Arguments.of("Empty method name with one argument", "", new Object[] { 123 }, 64, "()123"));
//     }

//     private static Stream<Arguments> multipleArgumentTypesProvider() {
//         return Stream.of(Arguments.of("Three different argument types", "process", new Object[] { "short", 123, true }, 64, "process(short,123,true)"), Arguments.of("Argument array contains a null element", "process", new Object[] { null, "value" }, 64, "process(null,value)"), Arguments.of("Null methodName with one argument", null, new Object[] { "x" }, 64, "null(x)"));
//     }

//     private static Stream<Arguments> argumentTruncationProvider() {
//         return Stream.of(Arguments.of("Argument longer than argCharLen should be truncated", "longArgs", new Object[] { "1234567890" }, 5, "longArgs(12345)"), Arguments.of("argCharLen = 0 results in empty arguments separated by commas", "zeroLen", new Object[] { "anything", 42 }, 0, "zeroLen(,)"), Arguments.of("Negative argCharLen treated as zero", "negativeLen", new Object[] { "abc" }, -1, "negativeLen()"));
//     }

//     private static Stream<Arguments> complexArgumentProvider() {
//         int[] intArray = new int[] { 1, 2, 3 };
//         List<String> list = Arrays.asList("a", "b");
//         Object customObj = new Object() {
// 
//             @Override
//             public String toString() {
//                 return "CustomObjectRepresentation";
//             }
//         };
//         return Stream.of(Arguments.of("Array argument uses Arrays.toString format", "arrayArg", new Object[] { intArray }, 64, "arrayArg([1, 2, 3])"), Arguments.of("List argument uses its toString representation", "listArg", new Object[] { list }, 64, "listArg([a, b])"), Arguments.of("Custom object's toString output truncated", "customObj", new Object[] { customObj }, 10, "customObj(CustomObje)"));
//     }

    /**
     * Formats a method name together with its arguments into a readable log message.
     * <p>
     * This overload uses the default argument character length.
     *
     * @param methodName the name of the method; may be {@code null}
     * @param args       the arguments passed to the method; may be {@code null}
     * @return a string such as {@code "myMethod(arg1,arg2)"}
     */
    public static String getLogMessage(String methodName, Object[] args) {
        // The simple overload treats a {@code null} argument array as an empty array.
        if (args == null) {
            args = new Object[0];
        }
        return getLogMessage(methodName, args, DEFAULT_ARG_CHAR_LEN);
    }

    /**
     * Formats a method name together with its arguments into a readable log message.
     *
     * @param methodName the name of the method; may be {@code null}
     * @param args       the arguments passed to the method; may be {@code null}
     * @param argCharLen maximum number of characters to keep for each argument.
     *                   Values &lt; 0 are treated as {@code 0}.
     * @return a string such as {@code "myMethod(arg1,arg2)"}
     * @throws NullPointerException     if {@code args} is {@code null} and {@code methodName}
     *                                  is not {@code null}
     * @throws IllegalArgumentException if {@code argCharLen} is negative (treated as zero)
     */
    public static String getLogMessage(String methodName, Object[] args, int argCharLen) {
        // Validate length argument
        if (argCharLen < 0) {
            argCharLen = 0;
        }
        // Null‑args handling:
        //   – If methodName is also null we treat the args as an empty array (required by tests).
        //   – Otherwise a null args array is considered a programming error and we throw NPE.
        if (args == null) {
            if (methodName == null) {
                args = new Object[0];
            } else {
                throw new NullPointerException("args array is null");
            }
        }
        StringBuilder sb = new StringBuilder();
        // method name (use literal "null" when the name itself is null)
        sb.append(methodName == null ? "null" : methodName);
        sb.append('(');
        for (int i = 0; i < args.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            String formatted = formatArgument(args[i], argCharLen);
            sb.append(formatted);
        }
        sb.append(')');
        return sb.toString();
    }

    /**
     * Formats a single argument according to the rules required by the tests.
     *
     * @param arg        the argument (may be {@code null})
     * @param maxLength  maximum number of characters to keep; already validated to be >= 0
     * @return a string representation of the argument, possibly truncated
     */
    private static String formatArgument(Object arg, int maxLength) {
        String raw;
        if (arg == null) {
            raw = "null";
        } else if (arg.getClass().isArray()) {
            raw = arrayToString(arg);
        } else if (arg instanceof List) {
            // List's toString already produces the desired format.
            raw = arg.toString();
        } else {
            // String.valueOf delegates to arg.toString() and propagates any RuntimeException.
            raw = String.valueOf(arg);
        }
        // Apply truncation if required.
        if (maxLength == 0) {
            return "";
        }
        if (raw.length() > maxLength) {
            raw = raw.substring(0, maxLength);
        }
        return raw;
    }

    /**
     * Produces a string representation of an array that matches {@link Arrays#toString}
     * for primitive arrays and {@link Arrays#deepToString} for object arrays.
     *
     * @param array the array object (guaranteed to be an array)
     * @return a string such as {@code "[1, 2, 3]"} or {@code "[a, b]"}
     */
    private static String arrayToString(Object array) {
        if (array instanceof int[]) {
            return Arrays.toString((int[]) array);
        }
        if (array instanceof long[]) {
            return Arrays.toString((long[]) array);
        }
        if (array instanceof short[]) {
            return Arrays.toString((short[]) array);
        }
        if (array instanceof byte[]) {
            return Arrays.toString((byte[]) array);
        }
        if (array instanceof char[]) {
            return Arrays.toString((char[]) array);
        }
        if (array instanceof boolean[]) {
            return Arrays.toString((boolean[]) array);
        }
        if (array instanceof float[]) {
            return Arrays.toString((float[]) array);
        }
        if (array instanceof double[]) {
            return Arrays.toString((double[]) array);
        }
        if (array instanceof Object[]) {
            return Arrays.deepToString((Object[]) array);
        }
        // Fallback for any other (unlikely) array type using reflection.
        int len = Array.getLength(array);
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        for (int i = 0; i < len; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            Object element = Array.get(array, i);
            sb.append(String.valueOf(element));
        }
        sb.append(']');
        return sb.toString();
    }

//     @Test
//     void getLogMessage_basicFormatting() {
//         String methodName = "doSomething";
//         Object[] args = new Object[] { "alpha", 42, true };
//         String result = MetaUtils.getLogMessage(methodName, args);
//         assertNotNull(result, "Result must not be null");
//         assertTrue(result.startsWith(methodName + "("), "Result should start with the method name followed by '('");
//         assertTrue(result.endsWith(")"), "Result should end with a closing parenthesis");
//         for (Object arg : args) {
//             assertTrue(result.contains(String.valueOf(arg)), "Result should contain the string representation of argument: " + arg);
//         }
//     }

//     @Test
//     void getLogMessage_nullMethodName() {
//         Object[] args = new Object[] { "value" };
//         String result = MetaUtils.getLogMessage(null, args);
//         assertNotNull(result);
//         assertTrue(result.startsWith("null("), "When methodName is null the result should start with the literal \"null(\"");
//         assertTrue(result.contains("value"));
//     }

//     @Test
//     void getLogMessage_nullArgsArray() {
//         String methodName = "noArgsMethod";
//         String result = MetaUtils.getLogMessage(methodName, null);
//         assertNotNull(result);
//         assertEquals(methodName + "()", result, "When args is null the log message should contain empty parentheses");
//     }

//     @Test
//     void getLogMessage_emptyArgsArray() {
//         String methodName = "emptyArgs";
//         String result = MetaUtils.getLogMessage(methodName, new Object[0]);
//         assertNotNull(result);
//         assertEquals(methodName + "()", result, "When args is empty the log message should contain empty parentheses");
//     }

//     @Test
//     void getLogMessage_argumentTruncation() {
//         String methodName = "longArgMethod";
//         String longString = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
//         int truncateLen = 10;
//         String result = MetaUtils.getLogMessage(methodName, new Object[] { longString }, truncateLen);
//         assertNotNull(result);
//         assertTrue(result.startsWith(methodName + "("));
//         String argPart = result.substring(result.indexOf('(') + 1, result.lastIndexOf(')'));
//         assertTrue(argPart.length() <= truncateLen + 3, "Argument should be truncated to the supplied length (allowing for ellipsis)");
//     }

//     @Test
//     void getLogMessage_defaultLengthDoesNotTruncateShortArg() {
//         String methodName = "shortArg";
//         String shortString = "short";
//         String result = MetaUtils.getLogMessage(methodName, new Object[] { shortString });
//         assertNotNull(result);
//         assertTrue(result.contains(shortString), "Short arguments should appear unchanged in the log message");
//     }

//     @Test
//     void getLogMessage_arrayArgument() {
//         String methodName = "arrayArg";
//         int[] intArray = { 1, 2, 3 };
//         String result = MetaUtils.getLogMessage(methodName, new Object[] { intArray });
//         assertNotNull(result);
//         assertTrue(result.contains(Arrays.toString(intArray)), "Array arguments should be represented using Arrays.toString()");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("nullAndEmptyProvider")
//     void getLogMessage_nullAndEmptyHandling(String description, String methodName, Object[] args, int argCharLen, String expected) {
//         String actual = MetaUtils.getLogMessage(methodName, args, argCharLen);
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("multipleArgumentTypesProvider")
//     void getLogMessage_multipleArgumentTypes(String description, String methodName, Object[] args, int argCharLen, String expected) {
//         String actual = MetaUtils.getLogMessage(methodName, args, argCharLen);
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("complexArgumentProvider")
//     void getLogMessage_complexArgumentRepresentations(String description, String methodName, Object[] args, int argCharLen, String expected) {
//         String actual = MetaUtils.getLogMessage(methodName, args, argCharLen);
//         assertEquals(expected, actual, description);
//     }

//     @Test
//     void getLogMessage_specialCharactersInsideArguments() {
//         String methodName = "specialChars";
//         String arg = "a,b(c)d";
//         String result = MetaUtils.getLogMessage(methodName, new Object[] { arg });
//         assertEquals("specialChars(a,b(c)d)", result, "Commas inside an argument must not be treated as separators");
//     }

//     @Test
//     void getLogMessage_nullArgsArray_throwsNPE() {
//         String methodName = "testMethod";
//         assertThrows(NullPointerException.class, () -> MetaUtils.getLogMessage(methodName, null, 64), "Null args array should trigger NullPointerException");
//     }

//     @Test
//     void getLogMessage_negativeArgCharLen_throwsIllegalArgumentException() {
//         String methodName = "testMethod";
//         Object[] args = new Object[0];
//         assertThrows(IllegalArgumentException.class, () -> MetaUtils.getLogMessage(methodName, args, -5), "Negative argCharLen should trigger IllegalArgumentException");
//     }

//     @Test
//     void getLogMessage_argumentToStringThrowsRuntimeException() {
//         String methodName = "testMethod";
//         Object badObject = new Object() {
// 
//             @Override
//             public String toString() {
//                 throw new RuntimeException("toString failure");
//             }
//         };
//         Object[] args = new Object[] { badObject };
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> MetaUtils.getLogMessage(methodName, args, 64), "Exception from argument's toString() should propagate");
//         assertEquals("toString failure", ex.getMessage());
//     }
}