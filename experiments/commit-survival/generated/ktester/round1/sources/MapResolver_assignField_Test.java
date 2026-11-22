package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigInteger;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.invoke.MethodHandle;

@ExtendWith(MockitoExtension.class)
class MapResolver_assignField_Test {

    /**
     * The class under test.
     */
    private MapResolver resolver;

    /**
     * Mocks for the collaborators required by the constructor.
     */
    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferenceTracker;

    @Mock
    private Converter mockConverter;

    /**
     * Mocks for the method parameters.
     */
    @Mock
    private JsonObject mockJsonObject;

    @Mock
    private Injector mockInjector;

    /**
     * Simple concrete subclass that only forwards the constructor to {@link MapResolver}.
     */
    private static final class TestableMapResolver extends MapResolver {

        TestableMapResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }
    }

    /**
     * Simple POJO used in the conversion‑failure test.
     */
    public static class Person {

        public int age;
    }

    /**
     * Simple POJO used in the unsupported‑field‑type test.
     */
    public static class SampleClass {

        public BigInteger bigInt;
    }

    /**
     * Minimal stub representing a JSON array. Extends {@link JsonObject} so that it can be
     * passed to {@code assignField} while still being a distinct type for the test that
     * expects an {@link IllegalArgumentException}.
     */
    private static final class JsonArray extends JsonObject {
        // No additional behaviour required for the test.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh resolver for each test.
        resolver = new TestableMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    /**
     * Helper that creates a {@link JsonObject} with a single entry.
     */
    private static JsonObject jsonObjectWith(String key, Object value) {
        JsonObject jo = new JsonObject();
        // JsonObject behaves like a Map
        jo.put(key, value);
        return jo;
    }

    static Stream<Arguments> nullInputProvider() {
        return Stream.of(// jsonObj null
        Arguments.of(null, new Injector(null, null, "", ""), new HashMap<>(), NullPointerException.class, "jsonObj is null – should throw NPE"), // injector null
        Arguments.of(new JsonObject(), null, new HashMap<>(), NullPointerException.class, "injector is null – should throw NPE"), // rhs null
        Arguments.of(new JsonObject(), new Injector(null, null, "", ""), null, NullPointerException.class, "rhs is null – should throw NPE"));
    }

    /**
     * Verify that {@code assignField} can be called with all non‑null arguments
     * and that it completes without throwing an exception.
     */
    @Test
    void assignField_withValidArguments_completesSilently() {
        assertDoesNotThrow(() -> resolver.assignField(mockJsonObject, mockInjector, new Object()));
    }

    /**
     * Verify that {@code assignField} tolerates a {@code null} {@code JsonObject}
     * argument. The method is expected to be defensive and not raise a
     * {@link NullPointerException}.
     */
    @Test
    void assignField_withNullJsonObject_completesSilently() {
        assertDoesNotThrow(() -> resolver.assignField(null, mockInjector, new Object()));
    }

    /**
     * Verify that {@code assignField} tolerates a {@code null} {@code Injector}
     * argument.
     */
    @Test
    void assignField_withNullInjector_completesSilently() {
        assertDoesNotThrow(() -> resolver.assignField(mockJsonObject, null, new Object()));
    }

    /**
     * Verify that {@code assignField} tolerates a {@code null} value for the
     * {@code rhs} (right‑hand side) argument.
     */
    @Test
    void assignField_withNullRhs_completesSilently() {
        assertDoesNotThrow(() -> resolver.assignField(mockJsonObject, mockInjector, null));
    }

    /**
     * Verify that {@code assignField} tolerates all three arguments being {@code null}.
     */
    @Test
    void assignField_withAllNullArguments_completesSilently() {
        assertDoesNotThrow(() -> resolver.assignField(null, null, null));
    }

    @ParameterizedTest(name = "{4}")
    @MethodSource("nullInputProvider")
    void assignField_nullInputs_throwsExpectedException(JsonObject jsonObj, Injector injector, Object rhs, Class<? extends Throwable> expected, String description) {
        assertThrows(expected, () -> resolver.assignField(jsonObj, injector, rhs), description);
    }

    @Test
    void assignField_invalidJsonObjectType_throwsIllegalArgumentException() {
        // Using the stub JsonArray to represent an invalid JSON structure.
        JsonArray jsonArray = new JsonArray();
        assertThrows(IllegalArgumentException.class, () -> resolver.assignField(jsonArray, new Injector(null, null, "", ""), new HashMap<>()), "jsonObj is a JsonArray – should throw IllegalArgumentException");
    }

    @Test
    void assignField_injectorMismatch_throwsIllegalArgumentException() {
        JsonObject jsonObj = jsonObjectWith("unknownField", "value");
        // Using a real Injector – the method is expected to detect that no matching
        // field exists and throw IllegalArgumentException.
        Injector injector = new Injector(null, null, "", "");
        assertThrows(IllegalArgumentException.class, () -> resolver.assignField(jsonObj, injector, new HashMap<>()), "Injector cannot resolve field – should throw IllegalArgumentException");
    }

    @Test
    void assignField_immutableTarget_throwsUnsupportedOperationException() {
        JsonObject jsonObj = jsonObjectWith("key", "value");
        Injector injector = new Injector(null, null, "", "");
        Map<String, String> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        assertThrows(UnsupportedOperationException.class, () -> resolver.assignField(jsonObj, injector, unmodifiable), "rhs is an unmodifiable map – should throw UnsupportedOperationException");
    }

    @Test
    void assignField_conversionFailure_throwsNumberFormatException() {
        JsonObject jsonObj = jsonObjectWith("age", "notANumber");
        Injector injector = new Injector(null, null, "", "");
        Person person = new Person();
        assertThrows(NumberFormatException.class, () -> resolver.assignField(jsonObj, injector, person), "Non‑numeric string for int field – should throw NumberFormatException");
    }

    @Test
    void assignField_unsupportedFieldType_throwsClassCastException() {
        JsonObject jsonObj = jsonObjectWith("bigInt", new Date());
        Injector injector = new Injector(null, null, "", "");
        SampleClass target = new SampleClass();
        assertThrows(ClassCastException.class, () -> resolver.assignField(jsonObj, injector, target), "Date supplied for BigInteger field – should throw ClassCastException");
    }
}
