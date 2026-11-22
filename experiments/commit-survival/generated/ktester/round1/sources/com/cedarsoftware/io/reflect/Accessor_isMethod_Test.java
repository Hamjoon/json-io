package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Accessor_isMethod_Test {

    /**
     * The class object for {@link Sample}. Initialized once for the whole test suite.
     */
    private static Class<Sample> sampleClass;

    /**
     * Simple class used for reflection in the tests.
     */
    private static class Sample {

        public String publicField;

        private int privateField;

        public String publicMethod() {
            return "method";
        }

        private void privateMethod() {
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise the class reference once – no external resources required.
        sampleClass = Sample.class;
    }

    /**
     * Provides data for field‑accessor tests.
     *
     * @return a stream of arguments: {@code Field} to use, unique name, expected flag.
     */
    private static Stream<Arguments> fieldAccessorProvider() throws NoSuchFieldException {
        // public field
        Field publicField = sampleClass.getField("publicField");
        // private field (made accessible)
        Field privateField = sampleClass.getDeclaredField("privateField");
        privateField.setAccessible(true);
        return Stream.of(Arguments.of(publicField, "uniquePublicField", false, "Public field accessor should report isMethod() == false"), Arguments.of(privateField, "uniquePrivateField", false, "Private field accessor should report isMethod() == false"));
    }

    /**
     * Provides data for method‑accessor tests.
     *
     * @return a stream of arguments: {@code Field} (required by factory), method name,
     *         unique name, expected flag.
     */
    private static Stream<Arguments> methodAccessorProvider() throws NoSuchFieldException {
        // Any field works for the factory – reuse the public field.
        Field dummyField = sampleClass.getField("publicField");
        return Stream.of(Arguments.of(dummyField, "publicMethod", "uniquePublicMethod", true, "Public method accessor should report isMethod() == true"), Arguments.of(dummyField, "privateMethod", "uniquePrivateMethod", true, "Private method accessor should report isMethod() == true"));
    }

    @Test
    void isMethod_returnsFalse_forFieldAccessor() throws NoSuchFieldException {
        // given: a public field of Sample
        Field field = sampleClass.getField("publicField");
        // when: creating a field accessor
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePublicField");
        // then: isMethod() must be false
        assertFalse(accessor.isMethod(), "Accessor created for a field should report isMethod() == false");
    }

//     @Test
//     void isMethod_returnsTrue_forMethodAccessor() throws NoSuchFieldException {
//         // given: a public method of Sample
//         Method method = sampleClass.getMethod("publicMethod");
//         // a dummy field required by the factory method
//         Field dummyField = sampleClass.getField("publicField");
//         // when: creating a method accessor
//         Accessor accessor = Accessor.createMethodAccessor(dummyField, method.getName(), "uniquePublicMethod");
//         // then: isMethod() must be true
//         assertTrue(accessor.isMethod(), "Accessor created for a method should report isMethod() == true");
//     }

    @Test
    void isMethod_returnsFalse_forPrivateFieldAccessor() throws NoSuchFieldException {
        // given: a private field (accessed via reflection)
        Field field = sampleClass.getDeclaredField("privateField");
        field.setAccessible(true);
        // when: creating a field accessor
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePrivateField");
        // then: isMethod() must still be false
        assertFalse(accessor.isMethod(), "Accessor created for a private field should report isMethod() == false");
    }

//     @Test
//     void isMethod_returnsTrue_forPrivateMethodAccessor() throws NoSuchFieldException {
//         // given: a private method of Sample
//         Method method = sampleClass.getDeclaredMethod("privateMethod");
//         method.setAccessible(true);
//         // a dummy field required by the factory method
//         Field dummyField = sampleClass.getField("publicField");
//         // when: creating a method accessor for a private method
//         Accessor accessor = Accessor.createMethodAccessor(dummyField, method.getName(), "uniquePrivateMethod");
//         // then: isMethod() must be true even for private methods
//         assertTrue(accessor.isMethod(), "Accessor created for a private method should report isMethod() == true");
//     }

    @Test
    void isMethod_returnsFalse_forFieldAccessor_explicit() throws NoSuchFieldException {
        // given: a public field of Sample
        Field field = sampleClass.getField("publicField");
        // when: creating a field accessor
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePublicField");
        // then: isMethod() must be false
        assertFalse(accessor.isMethod(), "Accessor created for a field should report isMethod() == false");
    }

//     @Test
//     void isMethod_returnsTrue_forMethodAccessor_explicit() throws NoSuchFieldException {
//         // given: a public method of Sample
//         Method method = sampleClass.getMethod("publicMethod");
//         // a dummy field required by the factory method
//         Field dummyField = sampleClass.getField("publicField");
//         // when: creating a method accessor
//         Accessor accessor = Accessor.createMethodAccessor(dummyField, method.getName(), "uniquePublicMethod");
//         // then: isMethod() must be true
//         assertTrue(accessor.isMethod(), "Accessor created for a method should report isMethod() == true");
//     }
}