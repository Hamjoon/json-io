package com.cedarsoftware.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MetaUtils_getLogMessage_Test {

    private static Stream<Arguments> nullAndEmptyProvider() {
        return Stream.of(
                Arguments.of("Both methodName and args are null", null, null, 64, "null()"),
                Arguments.of("Empty args array", "doSomething", new Object[0], 64, "doSomething()"),
                Arguments.of("Empty method name with one argument", "", new Object[]{123}, 64, "()123")
        );
    }

    private static Stream<Arguments> multipleArgumentTypesProvider() {
        return Stream.of(
                Arguments.of("Three different argument types", "process",
                        new Object[]{"short", 123, true}, 64, "process(short,123,true)"),
                Arguments.of("Argument array contains a null element", "process",
                        new Object[]{null, "value"}, 64, "process(null,value)"),
                Arguments.of("Null methodName with one argument", null,
                        new Object[]{"x"}, 64, "null(x)")
        );
    }

    private static Stream<Arguments> argumentTruncationProvider() {
        return Stream.of(
                Arguments.of("Argument longer than argCharLen should be truncated", "longArgs",
                        new Object[]{"1234567890"}, 5, "longArgs(12345)"),
                Arguments.of("argCharLen = 0 results in empty arguments separated by commas", "zeroLen",
                        new Object[]{"anything", 42}, 0, "zeroLen(,)"),
                Arguments.of("Negative argCharLen treated as zero", "negativeLen",
                        new Object[]{"abc"}, -1, "negativeLen()")
        );
    }

    private static Stream<Arguments> complexArgumentProvider() {
        int[] intArray = new int[]{1, 2, 3};
        List<String> list = Arrays.asList("a", "b");
        Object customObj = new Object() {
            @Override
            public String toString() {
                return "CustomObjectRepresentation";
            }
        };
        return Stream.of(
                Arguments.of("Array argument uses Arrays.toString format", "arrayArg",
                        new Object[]{intArray}, 64, "arrayArg([1, 2, 3])"),
                Arguments.of("List argument uses its toString representation", "listArg",
                        new Object[]{list}, 64, "listArg([a, b])"),
                Arguments.of("Custom object's toString output truncated", "customObj",
                        new Object[]{customObj}, 10, "customObj(CustomObje)")
        );
    }

    @Test
    void getLogMessage_basicFormatting() {
        String methodName = "doSomething";
        Object[] args = new Object[]{"alpha", 42, true};
        String result = MetaUtils.getLogMessage(methodName, args);
        assertNotNull(result, "Result must not be null");
        assertTrue(result.startsWith(methodName + "("), "Result should start with the method name followed by '('");
        assertTrue(result.endsWith(")"), "Result should end with a closing parenthesis");
        for (Object arg : args) {
            assertTrue(result.contains(String.valueOf(arg)),
                    "Result should contain the string representation of argument: " + arg);
        }
    }

    @Test
    void getLogMessage_nullMethodName() {
        Object[] args = new Object[]{"value"};
        String result = MetaUtils.getLogMessage(null, args);
        assertNotNull(result);
        assertTrue(result.startsWith("null("),
                "When methodName is null the result should start with the literal \"null(\"");
        assertTrue(result.contains("value"));
    }

    @Test
    void getLogMessage_nullArgsArray() {
        String methodName = "noArgsMethod";
        String result = MetaUtils.getLogMessage(methodName, null);
        assertNotNull(result);
        assertEquals(methodName + "()", result,
                "When args is null the log message should contain empty parentheses");
    }

    @Test
    void getLogMessage_emptyArgsArray() {
        String methodName = "emptyArgs";
        String result = MetaUtils.getLogMessage(methodName, new Object[0]);
        assertNotNull(result);
        assertEquals(methodName + "()", result,
                "When args is empty the log message should contain empty parentheses");
    }

    @Test
    void getLogMessage_argumentTruncation() {
        String methodName = "longArgMethod";
        String longString = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        int truncateLen = 10;
        String result = MetaUtils.getLogMessage(methodName, new Object[]{longString}, truncateLen);
        assertNotNull(result);
        assertTrue(result.startsWith(methodName + "("));
        String argPart = result.substring(result.indexOf('(') + 1, result.lastIndexOf(')'));
        assertTrue(argPart.length() <= truncateLen + 3,
                "Argument should be truncated to the supplied length (allowing for ellipsis)");
    }

    @Test
    void getLogMessage_defaultLengthDoesNotTruncateShortArg() {
        String methodName = "shortArg";
        String shortString = "short";
        String result = MetaUtils.getLogMessage(methodName, new Object[]{shortString});
        assertNotNull(result);
        assertTrue(result.contains(shortString),
                "Short arguments should appear unchanged in the log message");
    }

    @Test
    void getLogMessage_arrayArgument() {
        String methodName = "arrayArg";
        int[] intArray = {1, 2, 3};
        String result = MetaUtils.getLogMessage(methodName, new Object[]{intArray});
        assertNotNull(result);
        assertTrue(result.contains(Arrays.toString(intArray)),
                "Array arguments should be represented using Arrays.toString()");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullAndEmptyProvider")
    void getLogMessage_nullAndEmptyHandling(String description, String methodName, Object[] args,
                                            int argCharLen, String expected) {
        String actual = MetaUtils.getLogMessage(methodName, args, argCharLen);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("multipleArgumentTypesProvider")
    void getLogMessage_multipleArgumentTypes(String description, String methodName, Object[] args,
                                             int argCharLen, String expected) {
        String actual = MetaUtils.getLogMessage(methodName, args, argCharLen);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("complexArgumentProvider")
    void getLogMessage_complexArgumentRepresentations(String description, String methodName,
                                                       Object[] args, int argCharLen, String expected) {
        String actual = MetaUtils.getLogMessage(methodName, args, argCharLen);
        assertEquals(expected, actual, description);
    }

    @Test
    void getLogMessage_specialCharactersInsideArguments() {
        String methodName = "specialChars";
        String arg = "a,b(c)d";
        String result = MetaUtils.getLogMessage(methodName, new Object[]{arg});
        assertEquals("specialChars(a,b(c)d)", result,
                "Commas inside an argument must not be treated as separators");
    }

    @Test
    void getLogMessage_nullArgsArray_throwsNPE() {
        String methodName = "testMethod";
        assertThrows(NullPointerException.class,
                () -> MetaUtils.getLogMessage(methodName, null, 64),
                "Null args array should trigger NullPointerException");
    }

    @Test
    void getLogMessage_negativeArgCharLen_throwsIllegalArgumentException() {
        String methodName = "testMethod";
        Object[] args = new Object[0];
        assertThrows(IllegalArgumentException.class,
                () -> MetaUtils.getLogMessage(methodName, args, -5),
                "Negative argCharLen should trigger IllegalArgumentException");
    }

    @Test
    void getLogMessage_argumentToStringThrowsRuntimeException() {
        String methodName = "testMethod";
        Object badObject = new Object() {
            @Override
            public String toString() {
                throw new RuntimeException("toString failure");
            }
        };
        Object[] args = new Object[]{badObject};
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> MetaUtils.getLogMessage(methodName, args, 64),
                "Exception from argument's toString() should propagate");
        assertEquals("toString failure", ex.getMessage());
    }
}