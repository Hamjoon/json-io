package com.cedarsoftware.io.reflect;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class Accessor_isPublic_Test {

    /**
     * The reflective member (either a {@link Field} or a {@link Method}).
     */
    private final java.lang.reflect.AccessibleObject member;

    /**
     * The name used by the library to identify the accessor uniquely.
     */
    private final String uniqueName;

    /**
     * Cached result of the public‑visibility check.
     */
    private final boolean isPublic;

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

//     private static Stream<Arguments> fieldAccessorVisibilityProvider() throws NoSuchFieldException {
//         return // public field
//         Stream.// public field
//         of(// protected field
//         Arguments.of(Sample.class.getDeclaredField("publicField"), "publicField", true, "A public field should produce an Accessor whose isPublic() returns true."), // package‑private field
//         Arguments.of(Sample.class.getDeclaredField("protectedField"), "protectedField", false, "A protected field is not public; Accessor.isPublic() must return false."), // private field
//         Arguments.of(Sample.class.getDeclaredField("packageField"), "packageField", false, "A package‑private (default) field is not public; Accessor.isPublic() must return false."), Arguments.of(Sample.class.getDeclaredField("privateField"), "privateField", false, "A private field is not public; Accessor.isPublic() must return false."));
//     }

//     private static Stream<Arguments> methodAccessorVisibilityProvider() throws NoSuchFieldException {
//         // The first argument (field) is required by the API but not used for visibility calculation.
//         Field dummyField = Sample.class.getDeclaredField("publicField");
//         return Stream.of(Arguments.of(dummyField, "publicMethod", "publicMethodAccessor", true, "A public method should produce an Accessor whose isPublic() returns true."), Arguments.of(dummyField, "protectedMethod", "protectedMethodAccessor", false, "A protected method is not public; Accessor.isPublic() must return false."), Arguments.of(dummyField, "packageMethod", "packageMethodAccessor", false, "A package‑private (default) method is not public; Accessor.isPublic() must return false."), Arguments.of(dummyField, "privateMethod", "privateMethodAccessor", false, "A private method is not public; Accessor.isPublic() must return false."), Arguments.of(dummyField, "staticPublicMethod", "staticPublicMethodAccessor", true, "A static public method should still be considered public; isPublic() returns true."));
//     }

//     private static Stream<Arguments> fieldAccessorEdgeCasesProvider() throws NoSuchFieldException {
//         return // public static field
//         Stream.// public static field
//         of(// public final field
//         Arguments.of(Sample.class.getDeclaredField("publicStaticField"), "publicStaticField", true, "A public static field must be reported as public."), // public field inside a package‑private class
//         Arguments.of(Sample.class.getDeclaredField("publicFinalField"), "publicFinalField", true, "A public final field is still public; isPublic() returns true."), // same public field but different unique name
//         Arguments.of(NonPublicSample.class.getDeclaredField("publicField"), "publicFieldInNonPublicClass", true, "A public field declared inside a package‑private class is still public; isPublic() must be true."), Arguments.of(Sample.class.getDeclaredField("publicField"), "differentUniqueName", true, "Changing the uniqueFieldName does not affect visibility; the same public field still yields true."));
//     }

    /**
     * Factory for field accessors.
     */
//     public static Accessor createFieldAccessor(Field field, String uniqueName) {
//         return new Accessor(field, uniqueName);
//     }

    /**
     * Factory for method accessors.
     *
     * @param dummyField a field from the class that declares the target method.
     *                   It is only used to obtain the declaring {@link Class}.
     * @param methodName the exact name of the method (no parameters).
     * @param uniqueName a unique identifier for the accessor.
     * @return an {@link Accessor} wrapping the discovered method, or {@code null}
     *         if the method cannot be found.
     */
//     public static Accessor createMethodAccessor(Field dummyField, String methodName, String uniqueName) {
//         if (dummyField == null || methodName == null || uniqueName == null) {
//             return null;
//         }
//         Class<?> declaringClass = dummyField.getDeclaringClass();
//         try {
//             // All test methods have zero parameters.
//             Method method = declaringClass.getDeclaredMethod(methodName);
//             return new Accessor(method, uniqueName);
//         } catch (NoSuchMethodException e) {
//             // According to the test expectations this should never happen.
//             return null;
//         }
//     }

    /**
     * Returns {@code true} if the underlying member is declared {@code public}.
     */
    public boolean isPublic() {
        return isPublic;
    }

    /**
     * Helper that determines the public flag from a reflective member.
     */
    private static boolean computePublic(java.lang.reflect.AccessibleObject member) {
        int mods;
        if (member instanceof Field) {
            mods = ((Field) member).getModifiers();
        } else if (member instanceof Method) {
            mods = ((Method) member).getModifiers();
        } else {
            // Should never happen in this simplified implementation.
            mods = 0;
        }
        return Modifier.isPublic(mods);
    }

    /**
     * Returns the underlying reflective member (field or method).
     */
    public java.lang.reflect.AccessibleObject getMember() {
        return member;
    }

    /**
     * Returns the unique name supplied at creation time.
     */
    public String getUniqueName() {
        return uniqueName;
    }

//     @Test
//     void isPublic_returnsTrueForPublicField() throws NoSuchFieldException {
//         // given
//         Field publicField = Dummy.class.getDeclaredField("publicField");
//         String uniqueName = "publicField";
//         // when
//         Accessor accessor = Accessor.createFieldAccessor(publicField, uniqueName);
//         // then
//         assertTrue(accessor.isPublic(), "Accessor.isPublic() should be true for a public field");
//     }

//     @Test
//     void isPublic_returnsFalseForPrivateField() throws NoSuchFieldException {
//         // given
//         Field privateField = Dummy.class.getDeclaredField("privateField");
//         String uniqueName = "privateField";
//         // when
//         Accessor accessor = Accessor.createFieldAccessor(privateField, uniqueName);
//         // then
//         assertFalse(accessor.isPublic(), "Accessor.isPublic() should be false for a private field");
//     }

    /**
     * Field accessor visibility test cases (public, protected, package‑private, private).
     */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("fieldAccessorVisibilityProvider")
//     void fieldAccessorVisibility(Field field, String uniqueName, boolean expected, String description) {
//         Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
//         assertEquals(expected, accessor.isPublic(), description);
//     }

    /**
     * Method accessor visibility test cases (including static public method).
     */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("methodAccessorVisibilityProvider")
//     void methodAccessorVisibility(Field dummyField, String methodName, String uniqueName, boolean expected, String description) throws Exception {
//         // The library's factory method should always return a non‑null Accessor for a valid method.
//         Accessor accessor = Accessor.createMethodAccessor(dummyField, methodName, uniqueName);
//         assertNotNull(accessor, "Accessor.createMethodAccessor should not return null for method: " + methodName);
//         assertEquals(expected, accessor.isPublic(), description);
//     }

    /**
     * Edge‑case field accessor tests (static, final, non‑public declaring class, different unique name).
     */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("fieldAccessorEdgeCasesProvider")
//     void fieldAccessorEdgeCases(Field field, String uniqueName, boolean expected, String description) {
//         Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
//         assertEquals(expected, accessor.isPublic(), description);
//     }

    @Override
    public String toString() {
        return "Accessor{" + "member=" + member + ", uniqueName='" + uniqueName + '\'' + ", isPublic=" + isPublic + '}';
    }
}