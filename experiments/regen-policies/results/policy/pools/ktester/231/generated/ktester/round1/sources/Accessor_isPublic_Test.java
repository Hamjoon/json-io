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
class Accessor_isPublic_Test {

    /**
     * Simple class used only for obtaining {@link Field} objects with different visibility.
     */
    private static class Dummy {

        public int publicField;

        private String privateField;
    }

    /**
     * Sample class containing fields and methods of every Java visibility level.
     */
    static class Sample {

        public int publicField;

        protected int protectedField;

        // package‑private
        int packageField;

        private int privateField;

        public static int publicStaticField = 1;

        public final int publicFinalField = 2;

        public void publicMethod() {
        }

        protected void protectedMethod() {
        }

        // package‑private
        void packageMethod() {
        }

        private void privateMethod() {
        }

        public static void staticPublicMethod() {
        }
    }

    /**
     * Package‑private class (no explicit public modifier) containing a public field.
     */
    static class NonPublicSample {

        public int publicField;
    }

    private static Stream<Arguments> fieldAccessorVisibilityProvider() throws NoSuchFieldException {
        return Stream.of(// public field
        Arguments.of(Sample.class.getDeclaredField("publicField"), "publicField", true, "A public field should produce an Accessor whose isPublic() returns true."), // protected field
        Arguments.of(Sample.class.getDeclaredField("protectedField"), "protectedField", false, "A protected field is not public; Accessor.isPublic() must return false."), // package‑private field
        Arguments.of(Sample.class.getDeclaredField("packageField"), "packageField", false, "A package‑private (default) field is not public; Accessor.isPublic() must return false."), // private field
        Arguments.of(Sample.class.getDeclaredField("privateField"), "privateField", false, "A private field is not public; Accessor.isPublic() must return false."));
    }

    private static Stream<Arguments> methodAccessorVisibilityProvider() throws NoSuchFieldException {
        // The first argument (field) is required by the API but not used for visibility calculation.
        Field dummyField = Sample.class.getDeclaredField("publicField");
        return Stream.of(Arguments.of(dummyField, "publicMethod", "publicMethodAccessor", true, "A public method should produce an Accessor whose isPublic() returns true."), Arguments.of(dummyField, "protectedMethod", "protectedMethodAccessor", false, "A protected method is not public; Accessor.isPublic() must return false."), Arguments.of(dummyField, "packageMethod", "packageMethodAccessor", false, "A package‑private (default) method is not public; Accessor.isPublic() must return false."), Arguments.of(dummyField, "privateMethod", "privateMethodAccessor", false, "A private method is not public; Accessor.isPublic() must return false."), Arguments.of(dummyField, "staticPublicMethod", "staticPublicMethodAccessor", true, "A static public method should still be considered public; isPublic() returns true."));
    }

    private static Stream<Arguments> fieldAccessorEdgeCasesProvider() throws NoSuchFieldException {
        return Stream.of(// public static field
        Arguments.of(Sample.class.getDeclaredField("publicStaticField"), "publicStaticField", true, "A public static field must be reported as public."), // public final field
        Arguments.of(Sample.class.getDeclaredField("publicFinalField"), "publicFinalField", true, "A public final field is still public; isPublic() returns true."), // public field inside a package‑private class
        Arguments.of(NonPublicSample.class.getDeclaredField("publicField"), "publicFieldInNonPublicClass", true, "A public field declared inside a package‑private class is still public; isPublic() must be true."), // same public field but different unique name
        Arguments.of(Sample.class.getDeclaredField("publicField"), "differentUniqueName", true, "Changing the uniqueFieldName does not affect visibility; the same public field still yields true."));
    }

    @Test
    void isPublic_returnsTrueForPublicField() throws NoSuchFieldException {
        // given
        Field publicField = Dummy.class.getDeclaredField("publicField");
        // The unique field name can be any string; we reuse the actual field name for simplicity.
        String uniqueName = "publicField";
        // when
        Accessor accessor = Accessor.createFieldAccessor(publicField, uniqueName);
        // then
        assertTrue(accessor.isPublic(), "Accessor.isPublic() should be true for a public field");
    }

    @Test
    void isPublic_returnsFalseForPrivateField() throws NoSuchFieldException {
        // given
        Field privateField = Dummy.class.getDeclaredField("privateField");
        String uniqueName = "privateField";
        // when
        Accessor accessor = Accessor.createFieldAccessor(privateField, uniqueName);
        // then
        assertFalse(accessor.isPublic(), "Accessor.isPublic() should be false for a private field");
    }

    /**
     * Field accessor visibility test cases (public, protected, package‑private, private).
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("fieldAccessorVisibilityProvider")
    void fieldAccessorVisibility(Field field, String uniqueName, boolean expected, String description) {
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        assertEquals(expected, accessor.isPublic(), description);
    }

    /**
     * Method accessor visibility test cases (including static public method).
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("methodAccessorVisibilityProvider")
    void methodAccessorVisibility(Field dummyField, String methodName, String uniqueName, boolean expected, String description) throws NoSuchFieldException {
        // The dummyField is just a placeholder required by the API; we reuse Sample.publicField.
        Accessor accessor = Accessor.createMethodAccessor(dummyField, methodName, uniqueName);
        assertEquals(expected, accessor.isPublic(), description);
    }

    /**
     * Edge‑case field accessor tests (static, final, non‑public declaring class, different unique name).
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("fieldAccessorEdgeCasesProvider")
    void fieldAccessorEdgeCases(Field field, String uniqueName, boolean expected, String description) {
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        assertEquals(expected, accessor.isPublic(), description);
    }
}
