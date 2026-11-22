package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Accessor_isMethod_Test {

    private static Class<Sample> sampleClass;

    private static Field sampleField;

    // "staticValue" field
    private static Field staticField;

    // "finalValue" field
    private static Field finalField;

    /**
     * Sample class used to obtain fields and methods for the accessor factories.
     */
    private static class Sample {

        // regular instance field
        public String value;

        // static field
        public static String staticValue;

        // final (non‑static) field
        public final String finalValue = "final";

        public String getValue() {
            // public getter
            return value;
        }

        public String publicGetValue() {
            // another public getter
            return value;
        }

        private String privateGetValue() {
            // private getter
            return value;
        }

        public static String staticGetValue() {
            // static getter
            return staticValue;
        }

        public String overloadedGetValue() {
            // overload #1 (no args)
            return value;
        }

        public String overloadedGetValue(int i) {
            // overload #2 (int arg)
            return value + i;
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws NoSuchFieldException {
        // Resolve fields once – cheap and avoids repetition.
        sampleClass = Sample.class;
        sampleField = sampleClass.getDeclaredField("value");
        staticField = sampleClass.getDeclaredField("staticValue");
        finalField = sampleClass.getDeclaredField("finalValue");
    }

    private static Stream<Arguments> fieldAccessorProvider() {
        return Stream.of(// regular instance field
        Arguments.of(sampleField, "fieldAccessor", false), // static field
        Arguments.of(staticField, "staticFieldAccessor", false), // final (non‑static) field
        Arguments.of(finalField, "finalFieldAccessor", false));
    }

    private static Stream<Arguments> methodAccessorProvider() {
        return Stream.of(Arguments.of(sampleField, "publicGetValue", "publicMethodAccessor", true), Arguments.of(sampleField, "privateGetValue", "privateMethodAccessor", true), Arguments.of(sampleField, "staticGetValue", "staticMethodAccessor", true), Arguments.of(sampleField, "overloadedGetValue", "overloadedMethodAccessor", true));
    }

    @Test
    void isMethod_ShouldReturnFalse_ForFieldAccessor() {
        // given: an Accessor created for a field
        Accessor fieldAccessor = Accessor.createFieldAccessor(sampleField, "value_unique");
        // then: isMethod() must be false
        assertFalse(fieldAccessor.isMethod(), "Accessor created from a field should report isMethod() == false");
    }

    @Test
    void isMethod_ShouldReturnTrue_ForMethodAccessor() {
        // given: an Accessor created for a method (getter) using the same field as the property holder
        Accessor methodAccessor = Accessor.createMethodAccessor(sampleField, "getValue", "value_unique_method");
        // then: isMethod() must be true
        assertTrue(methodAccessor.isMethod(), "Accessor created from a method should report isMethod() == true");
    }

    @ParameterizedTest(name = "{index} => uniqueName=''{1}'', expected={2}")
    @MethodSource("fieldAccessorProvider")
    void isMethod_ShouldReturnFalse_ForFieldAccessors(Field field, String uniqueName, boolean expected) {
        // given: an Accessor created for a field (regular, static or final)
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        // then: isMethod() must be false (and stay consistent on multiple calls)
        assertEquals(expected, accessor.isMethod(), "Accessor created from a field should report isMethod() == false");
        // call a second time to ensure idempotence
        assertEquals(expected, accessor.isMethod(), "Repeated calls to isMethod() must return the same result");
    }

    @ParameterizedTest(name = "{index} => method=''{1}'', uniqueName=''{2}'', expected={3}")
    @MethodSource("methodAccessorProvider")
    void isMethod_ShouldReturnTrue_ForMethodAccessors(Field field, String methodName, String uniqueName, boolean expected) {
        // given: an Accessor created for a method (public, private, static, overloaded)
        Accessor accessor = Accessor.createMethodAccessor(field, methodName, uniqueName);
        // then: isMethod() must be true (and stay consistent on multiple calls)
        assertEquals(expected, accessor.isMethod(), "Accessor created from a method should report isMethod() == true");
        // second invocation to verify stability
        assertEquals(expected, accessor.isMethod(), "Repeated calls to isMethod() must return the same result");
    }

    @Test
    void createFieldAccessor_ShouldThrow_WhenFieldIsNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Accessor.createFieldAccessor(null, "nullFieldAccessor"), "Passing a null Field to createFieldAccessor() must throw IllegalArgumentException");
        assertNotNull(ex.getMessage());
    }

    @Test
    void createMethodAccessor_ShouldThrow_WhenMethodNameIsNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Accessor.createMethodAccessor(sampleField, null, "nullMethodAccessor"), "Passing a null methodName to createMethodAccessor() must throw IllegalArgumentException");
        assertNotNull(ex.getMessage());
    }
}
