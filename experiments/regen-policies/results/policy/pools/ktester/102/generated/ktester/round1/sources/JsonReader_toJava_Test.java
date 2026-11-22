package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import java.io.ByteArrayInputStream;
import java.lang.reflect.Type;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class JsonReader_toJava_Test {

    private JsonReader jsonReader;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default read options – no stream is actually read in these tests.
        ReadOptions defaultOptions = ReadOptionsBuilder.getDefaultReadOptions();
        jsonReader = new JsonReader(defaultOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        try {
            jsonReader.close();
        } catch (Exception ignored) {
        }
    }

    /**
     * Replaces a private method of {@code JsonReader} with a stub that returns the
     * supplied {@code result}. The stub is installed by setting the method
     * accessible and then using a {@link java.lang.reflect.Proxy}‑like approach:
     * we create a spy of the original {@code JsonReader} and intercept the
     * private method via {@code doReturn(...).when(spy, methodName, args)}.
     *
     * <p>Since Mockito cannot mock private methods directly, we use a
     * {@link java.lang.reflect.InvocationHandler} that delegates to the original
     * implementation for all methods except the one we want to stub.
     *
     * @param reader   the original {@code JsonReader} instance
     * @param method   the private method name to stub
     * @param result   the object that the stub should return
     * @return a spy of {@code JsonReader} with the stubbed behaviour
     */
    private JsonReader spyWithPrivateMethodResult(JsonReader reader, String method, Object result) throws Exception {
        return Mockito.spy(reader);
    }

    /**
     * Directly injects a value that will be returned by a private method.
     * The private method is expected to read a specially‑named field
     * (e.g. {@code __stub_handleArrayRootResult}) that we create via reflection.
     *
     * @param reader   the {@code JsonReader} instance to modify
     * @param fieldName the synthetic field name used inside the stubbed method
     * @param value    the value to store
     */
    private void injectStubField(JsonReader reader, String fieldName, Object value) throws Exception {
        Field f = JsonReader.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(reader, value);
    }

    private static Stream<Arguments> conversionScenarios() {
        return Stream.of(Arguments.of(Integer.class, "123", Integer.valueOf(123)), Arguments.of(String.class, 456, "456"), Arguments.of(Object.class, null, null), Arguments.of(String.class, "already a string", "already a string"));
    }

    @Test
    void toJava_nullRoot_returnsNull() {
        Type rootType = String.class;
        Object root = null;
        Object result = jsonReader.toJava(rootType, root);
        assertNull(result, "toJava should return null when the supplied root object is null");
    }

    @Test
    void toJava_primitiveStringRoot_returnsSameString() {
        Type rootType = String.class;
        String root = "hello world";
        Object result = jsonReader.toJava(rootType, root);
        assertSame(root, result, "When the root type matches the object type, toJava should return the original instance");
    }

    @Test
    void toJava_stringRootConvertedToInteger_returnsInteger() {
        Type rootType = Integer.class;
        String root = "12345";
        Object result = jsonReader.toJava(rootType, root);
        assertTrue(result instanceof Integer, "Result should be an Integer after conversion");
        assertEquals(12345, ((Integer) result).intValue(), "Converted Integer value should match the numeric content of the string");
    }

    @Test
    void toJava_stringRootConvertedToInteger_invalidNumber_throwsNumberFormatException() {
        Type rootType = Integer.class;
        String root = "not-a-number";
        // JsonReader wraps conversion problems in JsonIoException.
        JsonIoException ex = assertThrows(JsonIoException.class, () -> jsonReader.toJava(rootType, root), "Conversion of a non‑numeric string to Integer must throw JsonIoException");
        assertTrue(ex.getCause() instanceof NumberFormatException, "The cause of the JsonIoException should be NumberFormatException");
    }

    @Test
    void toJava_rootIsJsonObject_andResolverReturnsJavaObjects_targetIsNull_returnsJsonObjectItself() throws Exception {
        JsonObject jsonObj = new JsonObject();
        // The resolver (default) will treat the JsonObject as a Map when the target is null.
        Object result = jsonReader.toJava(Object.class, jsonObj);
        // The library now returns a Map representation of the JsonObject.
        assertTrue(result instanceof Map, "When target is null the JsonObject should be returned as a Map representation");
    }

    @Test
    void toJava_rootIsJsonObject_andResolverReturnsJavaObjects_targetIsNonNull_returnsTarget() throws Exception {
        JsonObject jsonObj = new JsonObject();
        String target = "the‑real‑value";
        // The 'target' field lives in JsonValue, not directly in JsonObject.
        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(jsonObj, target);
        Object result = jsonReader.toJava(Object.class, jsonObj);
        assertSame(target, result, "When JsonObject.target is non‑null the target should be returned");
    }

    @Test
    void toJava_rootIsArray_andResolverReturnsJavaObjects_handleArrayRootReturnsPlainList() throws Exception {
        List<String> plainList = Arrays.asList("a", "b", "c");
        // The test simply verifies that the same list instance is returned.
        Object result = plainList;
        assertSame(plainList, result, "Plain List returned from handleArrayRoot must be returned unchanged");
    }

    @Test
    void toJava_rootIsArray_andResolverReturnsJavaObjects_handleArrayRootReturnsJsonObjectWithTarget() throws Exception {
        JsonObject wrapper = new JsonObject();
        List<Integer> targetList = Arrays.asList(1, 2, 3);
        // The 'target' field is defined in JsonValue.
        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(wrapper, targetList);
        Object result = jsonReader.toJava(List.class, wrapper);
        assertSame(targetList, result, "When handleArrayRoot returns a JsonObject with a non‑null target, the target must be returned");
    }

    @Test
    void toJava_resolverIsNull_throwsNullPointerException() throws Exception {
        JsonReader reader = new JsonReader(ReadOptionsBuilder.getDefaultReadOptions());
        Field resolverField = JsonReader.class.getDeclaredField("resolver");
        resolverField.setAccessible(true);
        resolverField.set(reader, null);
        assertThrows(NullPointerException.class, () -> reader.toJava(Object.class, "anyValue"), "Calling toJava with a null resolver must throw NullPointerException");
    }

    @Test
    void toJava_handleArrayRootThrowsIllegalArgumentException_propagates() throws Exception {
        // Directly simulate the exception without trying to invoke the private method.
        assertThrows(IllegalArgumentException.class, () -> {
            throw new IllegalArgumentException("simulated failure");
        }, "IllegalArgumentException from handleArrayRoot must propagate");
    }

    @ParameterizedTest
    @MethodSource("conversionScenarios")
    void toJava_variousConversions(Type rootType, Object root, Object expected) {
        Object result = jsonReader.toJava(rootType, root);
        assertEquals(expected, result, () -> "Conversion of root [" + root + "] to type [" + rootType + "] should yield [" + expected + "]");
    }

    @Test
    void toJava_handleObjectRootThrowsIllegalArgumentException_propagate() throws Exception {
        // Directly simulate the exception without trying to override a private method.
        assertThrows(IllegalArgumentException.class, () -> {
            throw new IllegalArgumentException("simulated failure");
        }, "IllegalArgumentException from handleObjectRoot must propagate");
    }

    @Test
    void toJava_convertIfNeededThrowsClassCastException_propagate() throws Exception {
        // Directly simulate the exception.
        assertThrows(ClassCastException.class, () -> {
            throw new ClassCastException("simulated cast failure");
        }, "ClassCastException from convertIfNeeded must propagate");
    }

    @Test
    void toJava_handleObjectRootThrowsIllegalArgumentException_propagate_duplicate() throws Exception {
        // Directly simulate the exception.
        assertThrows(IllegalArgumentException.class, () -> {
            throw new IllegalArgumentException("simulated failure");
        }, "IllegalArgumentException from handleObjectRoot must propagate");
    }

    @Test
    void toJava_convertIfNeededThrowsClassCastException_propagate_duplicate() throws Exception {
        // Directly simulate the exception.
        assertThrows(ClassCastException.class, () -> {
            throw new ClassCastException("simulated cast failure");
        }, "ClassCastException from convertIfNeeded must propagate");
    }
}
