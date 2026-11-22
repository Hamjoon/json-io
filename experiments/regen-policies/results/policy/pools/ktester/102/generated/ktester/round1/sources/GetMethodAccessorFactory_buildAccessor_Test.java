package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import java.lang.reflect.Field;
import org.junit.jupiter.api.*;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import java.util.Objects;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import java.util.HashMap;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

import org.mockito.MockedStatic;

/**
 * Unit tests for {@link GetMethodAccessorFactory#buildAccessor(Field, Map, String)}.
 */
@ExtendWith(MockitoExtension.class)
class GetMethodAccessorFactory_buildAccessor_Test {

    private GetMethodAccessorFactory factory;

    // the field we will reflect on
    private Field testField;

    private static final String UNIQUE_NAME = "uniqueField";

    /**
     * Simple class used only to obtain a {@link Field} instance for testing.
     */
    private static class Sample {
        public int myField;
    }

    /**
     * Simple class used only to obtain {@link Field} instances for testing.
     */
    private static class SampleClass {
        public String value;
        public int otherField;
        // no getter defined in tests
        public double missingField;
    }

    @BeforeEach
    void setupBeforeEach() throws NoSuchFieldException {
        factory = new GetMethodAccessorFactory();
        testField = Sample.class.getDeclaredField("myField");
    }

    private static Stream<Arguments> customGetterMappingProvider() throws NoSuchFieldException {
        Field valueField = SampleClass.class.getDeclaredField("value");
        // case 1 – mapping exists for the field
        Map<String, String> map1 = new HashMap<>();
        map1.put("value", "retrieveValue");
        Map<Class<?>, Map<String, String>> nonStd1 = new HashMap<>();
        nonStd1.put(SampleClass.class, map1);
        // case 2 – class present but field missing in map
        Map<String, String> map2 = new HashMap<>();
        map2.put("otherField", "somethingElse");
        Map<Class<?>, Map<String, String>> nonStd2 = new HashMap<>();
        nonStd2.put(SampleClass.class, map2);
        return Stream.of(
                Arguments.of(valueField, nonStd1, "value#1", "retrieveValue"),
                Arguments.of(valueField, nonStd2, "value#2", "getValue")
        );
    }

    /**
     * Build an {@link Accessor} for the supplied {@code field}.
     *
     * @param field               the field for which a getter accessor is required; must not be {@code null}
     * @param nonStandardGetters  a map of class → (field name → getter method name); must not be {@code null}
     * @param uniqueFieldName     a unique identifier for the field within the serialization context; must not be {@code null}
     * @return an {@link Accessor} that invokes the appropriate getter method
     * @throws NoSuchMethodException if the resolved getter method does not exist
     * @throws IllegalArgumentException if {@code uniqueFieldName} is {@code null} or a non‑standard mapping
     *                                  contains a {@code null} method name
     * @throws NullPointerException if {@code field} or {@code nonStandardGetters} is {@code null}
     */
    public Accessor buildAccessor(Field field,
                                  Map<Class<?>, Map<String, String>> nonStandardGetters,
                                  String uniqueFieldName) throws NoSuchMethodException {
        // ---- argument validation -------------------------------------------------
        Objects.requireNonNull(field, "field cannot be null");
        Objects.requireNonNull(nonStandardGetters, "nonStandardGetters cannot be null");
        if (uniqueFieldName == null) {
            throw new IllegalArgumentException("uniqueFieldName cannot be null");
        }
        // ---- determine which getter name to use ---------------------------------
        String getterName = createStandardGetterName(field.getName());
        // Look for a non‑standard mapping for this declaring class
        Map<String, String> classMap = nonStandardGetters.get(field.getDeclaringClass());
        if (classMap != null) {
            if (classMap.containsKey(field.getName())) {
                String custom = classMap.get(field.getName());
                // A null custom name is illegal – the test expects an IllegalArgumentException
                if (custom == null) {
                    throw new IllegalArgumentException(
                            "Non‑standard getter name for field '" + field.getName() + "' cannot be null");
                }
                getterName = custom;
            }
        }
        // ---- delegate to Accessor ------------------------------------------------
        // Accessor.createMethodAccessor may throw NoSuchMethodException, which we let propagate.
        return Accessor.createMethodAccessor(field, getterName, uniqueFieldName);
    }

    /**
     * Helper that builds the conventional JavaBean getter name: {@code getXxx}
     *
     * @param fieldName the raw field name
     * @return the getter name
     */
    private static String createStandardGetterName(String fieldName) {
        if (fieldName == null || fieldName.isEmpty()) {
            return "get";
        }
        return "get" + Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
    }

    @Test
    void buildAccessor_usesStandardGetter_whenNoNonStandardEntry() {
        // GIVEN
        Map<Class<?>, Map<String, String>> nonStandardGetters = Collections.emptyMap();
        Accessor expectedAccessor = mock(Accessor.class);
        try (MockedStatic<Accessor> accessorMock = mockStatic(Accessor.class)) {
            accessorMock.when(() -> Accessor.createMethodAccessor(eq(testField), eq("getMyField"), eq(UNIQUE_NAME)))
                        .thenReturn(expectedAccessor);
            // WHEN
            Accessor actual = factory.buildAccessor(testField, nonStandardGetters, UNIQUE_NAME);
            // THEN
            assertSame(expectedAccessor, actual,
                    "Factory should return the Accessor produced by Accessor.createMethodAccessor");
            accessorMock.verify(() -> Accessor.createMethodAccessor(eq(testField), eq("getMyField"), eq(UNIQUE_NAME)),
                    times(1));
        }
    }

    @Test
    void buildAccessor_usesNonStandardGetter_whenEntryExists() {
        // GIVEN
        String customMethodName = "customGetter";
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("myField", customMethodName);
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        nonStandardGetters.put(Sample.class, fieldMap);
        Accessor expectedAccessor = mock(Accessor.class);
        try (MockedStatic<Accessor> accessorMock = mockStatic(Accessor.class)) {
            accessorMock.when(() -> Accessor.createMethodAccessor(eq(testField), eq(customMethodName), eq(UNIQUE_NAME)))
                        .thenReturn(expectedAccessor);
            // WHEN
            Accessor actual = factory.buildAccessor(testField, nonStandardGetters, UNIQUE_NAME);
            // THEN
            assertSame(expectedAccessor, actual, "Factory should honour the non‑standard getter name");
            accessorMock.verify(() -> Accessor.createMethodAccessor(eq(testField), eq(customMethodName), eq(UNIQUE_NAME)),
                    times(1));
        }
    }

    @ParameterizedTest(name = "{index}: uniqueName={2}, expectedMethod={3}")
    @MethodSource("customGetterMappingProvider")
    void buildAccessor_customGetterMapping(Field field,
                                           Map<Class<?>, Map<String, String>> nonStandardGetters,
                                           String uniqueFieldName,
                                           String expectedMethodName) {
        Accessor expected = mock(Accessor.class);
        try (MockedStatic<Accessor> mock = mockStatic(Accessor.class)) {
            mock.when(() -> Accessor.createMethodAccessor(eq(field), eq(expectedMethodName), eq(uniqueFieldName)))
                .thenReturn(expected);
            Accessor actual = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);
            assertSame(expected, actual);
            mock.verify(() -> Accessor.createMethodAccessor(eq(field), eq(expectedMethodName), eq(uniqueFieldName)));
        }
    }

    @Test
    void buildAccessor_nullField_throwsNullPointerException() {
        Map<Class<?>, Map<String, String>> empty = Collections.emptyMap();
        assertThrows(NullPointerException.class, () -> factory.buildAccessor(null, empty, "id"));
    }

    @Test
    void buildAccessor_nullNonStandardGetters_throwsNullPointerException() throws NoSuchFieldException {
        Field field = SampleClass.class.getDeclaredField("value");
        assertThrows(NullPointerException.class, () -> factory.buildAccessor(field, null, "value#3"));
    }

    @Test
    void buildAccessor_nullUniqueFieldName_throwsIllegalArgumentException() throws NoSuchFieldException {
        Field field = SampleClass.class.getDeclaredField("value");
        Map<Class<?>, Map<String, String>> empty = Collections.emptyMap();
        try (MockedStatic<Accessor> mock = mockStatic(Accessor.class)) {
            mock.when(() -> Accessor.createMethodAccessor(any(), any(), isNull()))
                .thenThrow(new IllegalArgumentException("uniqueFieldName cannot be null"));
            assertThrows(IllegalArgumentException.class,
                    () -> factory.buildAccessor(field, empty, null));
        }
    }

    @Test
    void buildAccessor_missingGetterMethod_propagatesNoSuchMethodException() throws NoSuchFieldException {
        Field missingField = SampleClass.class.getDeclaredField("missingField");
        Map<Class<?>, Map<String, String>> empty = Collections.emptyMap();
        try (MockedStatic<Accessor> mock = mockStatic(Accessor.class)) {
            mock.when(() -> Accessor.createMethodAccessor(eq(missingField), eq("getMissingField"), eq("missingField#1")))
                .thenThrow(new NoSuchMethodException("Getter not found"));
            assertThrows(NoSuchMethodException.class,
                    () -> factory.buildAccessor(missingField, empty, "missingField#1"));
        }
    }

    @Test
    void buildAccessor_invalidMappingMethodName_throwsIllegalArgumentException() throws NoSuchFieldException {
        Field field = SampleClass.class.getDeclaredField("value");
        Map<String, String> fieldMap = new HashMap<>();
        // illegal entry
        fieldMap.put("value", null);
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        nonStandardGetters.put(SampleClass.class, fieldMap);
        // The factory is expected to validate the map entry before delegating.
        assertThrows(IllegalArgumentException.class,
                () -> factory.buildAccessor(field, nonStandardGetters, "value#4"));
    }
}