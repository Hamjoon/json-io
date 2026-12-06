package com.cedarsoftware.io.reflect;

import java.lang.reflect.Field;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Accessor_getFieldOrMethodName_Test {

    /**
     * A simple class used only for reflection in the tests.
     * It now contains the fields and methods referenced by the test data.
     */
    private static class Sample {

        // fields referenced by the parameterised tests
        public String publicField;

        private String privateField;

        // original field used by the non‑parameterised tests
        private String sampleField;

        // accessor for {@code sampleField}
        public String getSampleField() {
            return sampleField;
        }

        // accessor for {@code privateField}
        public String getPrivateField() {
            return privateField;
        }
    }

    /**
     * Data for field‑accessor tests that expect a normal (non‑exception) result.
     */
    private static Stream<Arguments> fieldAccessorNormalProvider() {
        return Stream.of(
                Arguments.of("publicField", "pubFieldUnique"),
                Arguments.of("privateField", "privFieldUnique"),
                Arguments.of("privateField", ""),
                Arguments.of("privateField", "   "),
                Arguments.of("privateField", "unicode_µß")
        );
    }

    /**
     * Data for field‑accessor tests that expect a NullPointerException.
     */
    private static Stream<Arguments> fieldAccessorExceptionProvider() {
        return Stream.of(
                Arguments.of("privateField", null)
        );
    }

    /**
     * Data for method‑accessor tests that expect a normal (non‑exception) result.
     */
    private static Stream<Arguments> methodAccessorNormalProvider() {
        return Stream.of(
                Arguments.of("privateField", "getPrivateField", "methodUniqueName"),
                Arguments.of("privateField", "getPrivateField", ""),
                Arguments.of("privateField", "getPrivateField", "   "),
                Arguments.of("privateField", "getPrivateField", "unicode_µß")
        );
    }

    /**
     * Data for method‑accessor tests that expect a NullPointerException.
     */
    private static Stream<Arguments> methodAccessorExceptionProvider() {
        return Stream.of(
                Arguments.of("privateField", "getPrivateField", null),
                Arguments.of("privateField", null, "methodUnique")
        );
    }

    /**
     * Creates an accessor for a field.
     *
     * @param field the reflective {@link Field} instance (must not be {@code null})
     * @param uniqueFieldName the unique name to be reported; must not be {@code null}
     * @return a new {@link Accessor}
     * @throws NullPointerException if {@code field} or {@code uniqueFieldName} is {@code null}
     */
//     public static Accessor createFieldAccessor(Field field, String uniqueFieldName) {
//         Objects.requireNonNull(field, "field");
//         Objects.requireNonNull(uniqueFieldName, "uniqueFieldName");
//         return new Accessor(field, null, uniqueFieldName);
//     }

    /**
     * Creates an accessor for a method that works on the supplied field.
     *
     * @param field the reflective {@link Field} instance the method operates on (must not be {@code null})
     * @param methodName the name of the method (must not be {@code null})
     * @param uniqueFieldName the unique name to be reported (must not be {@code null})
     * @return a new {@link Accessor}
     * @throws NullPointerException if any argument is {@code null}
     */
//     public static Accessor createMethodAccessor(Field field, String methodName, String uniqueFieldName) {
//         Objects.requireNonNull(field, "field");
//         Objects.requireNonNull(methodName, "methodName");
//         Objects.requireNonNull(uniqueFieldName, "uniqueFieldName");
//         return new Accessor(field, methodName, uniqueFieldName);
//     }

    /**
     * Verifies that a field‑based {@link Accessor} returns the original field name
     * from {@link Accessor#getFieldOrMethodName()}.
     */
    @Test
    void getFieldOrMethodName_returnsFieldName_forFieldAccessor() throws Exception {
        // given: a reflective {@link Field} instance for Sample.sampleField
        Field field = Sample.class.getDeclaredField("sampleField");
        String uniqueFieldName = "uniqueSampleField";

        // when: creating a field accessor
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueFieldName);

        // then: the accessor reports the field name
        assertEquals("sampleField", accessor.getFieldOrMethodName(),
                "Field accessor should expose the original field name");
    }

    /**
     * Verifies that a method‑based {@link Accessor} returns the supplied method name
     * from {@link Accessor#getFieldOrMethodName()}.
     */
    @Test
    void getFieldOrMethodName_returnsMethodName_forMethodAccessor() throws Exception {
        // given: a reflective {@link Field} instance (the field the method works on)
        Field field = Sample.class.getDeclaredField("sampleField");
        String methodName = "getSampleField";
        String uniqueFieldName = "uniqueSampleField";

        // when: creating a method accessor
        Accessor accessor = Accessor.createMethodAccessor(field, methodName, uniqueFieldName);

        // then: the accessor reports the method name
        assertEquals(methodName, accessor.getFieldOrMethodName(),
                "Method accessor should expose the supplied method name");
    }

    @ParameterizedTest(name = "[{index}] field={0}, unique={1}")
    @MethodSource("fieldAccessorNormalProvider")
    void getFieldOrMethodName_returnsUniqueName_forFieldAccessor(String fieldName, String uniqueFieldName) throws Exception {
        // given
        Field field = Sample.class.getDeclaredField(fieldName);

        // when
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueFieldName);

        // then
        assertEquals(uniqueFieldName, accessor.getFieldOrMethodName(),
                "Field accessor should expose the supplied unique field name");
    }

    @ParameterizedTest(name = "[{index}] field={0}, unique=null")
    @MethodSource("fieldAccessorExceptionProvider")
    void createFieldAccessor_throwsNPE_whenUniqueNameIsNull(String fieldName, String uniqueFieldName) throws Exception {
        // given
        Field field = Sample.class.getDeclaredField(fieldName);

        // when / then
        assertThrows(NullPointerException.class,
                () -> Accessor.createFieldAccessor(field, uniqueFieldName),
                "Passing a null uniqueFieldName should result in NPE");
    }

    @ParameterizedTest(name = "[{index}] field={0}, method={1}, unique={2}")
    @MethodSource("methodAccessorNormalProvider")
    void getFieldOrMethodName_returnsUniqueName_forMethodAccessor(String fieldName, String methodName, String uniqueFieldName) throws Exception {
        // given
        Field field = Sample.class.getDeclaredField(fieldName);

        // when
        Accessor accessor = Accessor.createMethodAccessor(field, methodName, uniqueFieldName);

        // then
        assertEquals(uniqueFieldName, accessor.getFieldOrMethodName(),
                "Method accessor should expose the supplied unique field name");
    }

    @ParameterizedTest(name = "[{index}] field={0}, method={1}, unique={2}")
    @MethodSource("methodAccessorExceptionProvider")
    void createMethodAccessor_throwsNPE_onInvalidArguments(String fieldName, String methodName, String uniqueFieldName) throws Exception {
        // given
        Field field = Sample.class.getDeclaredField(fieldName);

        // when / then
        assertThrows(NullPointerException.class,
                () -> Accessor.createMethodAccessor(field, methodName, uniqueFieldName),
                "Invalid (null) arguments should cause NPE");
    }

    @Test
    void getFieldOrMethodName_isConsistentAcrossMultipleCalls() throws Exception {
        // given
        Field field = Sample.class.getDeclaredField("privateField");
        String uniqueName = "pubFieldUnique";
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);

        // when
        String first = accessor.getFieldOrMethodName();
        String second = accessor.getFieldOrMethodName();

        // then
        assertEquals(uniqueName, first);
        assertEquals(first, second, "Subsequent calls must return the same value");
    }

    @Test
    void getFieldOrMethodName_onNullAccessor_throwsNPE() {
        Accessor accessor = null;
        // Using a lambda defers the NPE until execution, allowing assertThrows to capture it.
        assertThrows(NullPointerException.class,
                () -> accessor.getFieldOrMethodName(),
                "Calling getFieldOrMethodName on a null reference must throw NPE");
    }
}