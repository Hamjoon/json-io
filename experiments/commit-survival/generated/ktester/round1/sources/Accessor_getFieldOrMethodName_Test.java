package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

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
        return Stream.of(// public field, unique name supplied
        Arguments.of("publicField", "pubFieldUnique"), // private field, unique name supplied
        Arguments.of("privateField", "privFieldUnique"), // private field, empty unique name
        Arguments.of("privateField", ""), // private field, whitespace‑only unique name
        Arguments.of("privateField", "   "), // private field, Unicode characters in unique name
        Arguments.of("privateField", "unicode_µß"));
    }

    /**
     * Data for field‑accessor tests that expect a NullPointerException.
     */
    private static Stream<Arguments> fieldAccessorExceptionProvider() {
        return Stream.of(// null unique name – defensive check
        Arguments.of("privateField", null));
    }

    /**
     * Data for method‑accessor tests that expect a normal (non‑exception) result.
     */
    private static Stream<Arguments> methodAccessorNormalProvider() {
        return Stream.of(// normal unique name
        Arguments.of("privateField", "getPrivateField", "methodUniqueName"), // empty unique name
        Arguments.of("privateField", "getPrivateField", ""), // whitespace‑only unique name
        Arguments.of("privateField", "getPrivateField", "   "), // Unicode unique name
        Arguments.of("privateField", "getPrivateField", "unicode_µß"));
    }

    /**
     * Data for method‑accessor tests that expect a NullPointerException.
     */
    private static Stream<Arguments> methodAccessorExceptionProvider() {
        return Stream.of(// null unique name
        Arguments.of("privateField", "getPrivateField", null), // null method name
        Arguments.of("privateField", null, "methodUnique"));
    }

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
        assertEquals("sampleField", accessor.getFieldOrMethodName(), "Field accessor should expose the original field name");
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
        assertEquals(methodName, accessor.getFieldOrMethodName(), "Method accessor should expose the supplied method name");
    }

    @ParameterizedTest(name = "[{index}] field={0}, unique={1}")
    @MethodSource("fieldAccessorNormalProvider")
    void getFieldOrMethodName_returnsUniqueName_forFieldAccessor(String fieldName, String uniqueFieldName) throws Exception {
        // given
        Field field = Sample.class.getDeclaredField(fieldName);
        // when
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueFieldName);
        // then
        assertEquals(uniqueFieldName, accessor.getFieldOrMethodName(), "Field accessor should expose the supplied unique field name");
    }

    @ParameterizedTest(name = "[{index}] field={0}, unique=null")
    @MethodSource("fieldAccessorExceptionProvider")
    void createFieldAccessor_throwsNPE_whenUniqueNameIsNull(String fieldName, String uniqueFieldName) throws Exception {
        // given
        Field field = Sample.class.getDeclaredField(fieldName);
        // when / then
        assertThrows(NullPointerException.class, () -> Accessor.createFieldAccessor(field, uniqueFieldName), "Passing a null uniqueFieldName should result in NPE");
    }

    @ParameterizedTest(name = "[{index}] field={0}, method={1}, unique={2}")
    @MethodSource("methodAccessorNormalProvider")
    void getFieldOrMethodName_returnsUniqueName_forMethodAccessor(String fieldName, String methodName, String uniqueFieldName) throws Exception {
        // given
        Field field = Sample.class.getDeclaredField(fieldName);
        // when
        Accessor accessor = Accessor.createMethodAccessor(field, methodName, uniqueFieldName);
        // then
        assertEquals(uniqueFieldName, accessor.getFieldOrMethodName(), "Method accessor should expose the supplied unique field name");
    }

    @ParameterizedTest(name = "[{index}] field={0}, method={1}, unique={2}")
    @MethodSource("methodAccessorExceptionProvider")
    void createMethodAccessor_throwsNPE_onInvalidArguments(String fieldName, String methodName, String uniqueFieldName) throws Exception {
        // given
        Field field = Sample.class.getDeclaredField(fieldName);
        // when / then
        assertThrows(NullPointerException.class, () -> Accessor.createMethodAccessor(field, methodName, uniqueFieldName), "Invalid (null) arguments should cause NPE");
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
        assertThrows(NullPointerException.class, () -> accessor.getFieldOrMethodName(), "Calling getFieldOrMethodName on a null reference must throw NPE");
    }
}
