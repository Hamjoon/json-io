import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class DefaultMethodFilter_filter_Test {

    private DefaultMethodFilter filter;

    /* --------------------------------------------------------------------- */
    public static class PublicClass {

        public void instanceMethod() {
        }

        public static void staticMethod() {
        }

        private void privateMethod() {
        }
    }

    /**
     * Empty class – used for the “method not found” scenario.
     */
    static class NonExistentClass {
    }

    /**
     * Public class with a static method.
     */
    public static class PublicClassWithStaticMethod {

        public static void staticMethod() {
        }
    }

    /**
     * Public class with a public instance method.
     */
    public static class PublicClassWithInstanceMethod {

        public void instanceMethod() {
        }
    }

    /**
     * Public class with a protected instance method.
     */
    public static class PublicClassWithProtectedMethod {

        protected void protectedMethod() {
        }
    }

    /**
     * Public class with a method that takes arguments (should be ignored).
     */
    public static class PublicClassWithMethodWithArgs {

        public void methodWithArgs(String arg) {
        }
    }

    /**
     * Simple public base class used for inheritance tests.
     */
    public static class PublicBase {

        public void inheritedPublicMethod() {
        }
    }

    /**
     * Subclass that inherits a public method from a public superclass.
     */
    public static class SubClassExtendsPublicBase extends PublicBase {
    }

    /**
     * Public class with a package‑private (default) instance method.
     */
    public static class PublicClassWithPackagePrivateMethod {

        void packagePrivateMethod() {
        }
    }

    /**
     * Public class with a private static method.
     */
    public static class PublicClassWithPrivateStaticMethod {

        private static void privateStaticMethod() {
        }
    }

    /**
     * Public class with a protected static method.
     */
    public static class PublicClassWithProtectedStaticMethod {

        protected static void protectedStaticMethod() {
        }
    }

    /**
     * Public class with a package‑private static method.
     */
    public static class PublicClassWithDefaultStaticMethod {

        static void defaultStaticMethod() {
        }
    }

    /**
     * Outer class containing a private inner class.
     */
    public static class OuterClassWithPrivateInnerClass {

        private static class PrivateInner {

            public void innerPublicMethod() {
            }
        }
    }

    private static class PrivateInner {

        public void innerPublicMethod() {
        }
    }

//     private static class PrivateInner {

        public void innerPublicMethod() {
        }
    }

    /**
     * Package‑private (non‑public) class (already present in the original framework).
     */
    static class PackagePrivateClass {

        void packageMethod() {
        }
    }

    /**
     * Public class with a protected method (already present in the original framework).
     */
    public static class ClassWithProtected {

        protected void protectedMethod() {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        filter = new DefaultMethodFilter();
    }

    /**
     * Provides all test cases where the filter returns a boolean value.
     */
    private static Stream<Arguments> booleanCases() {
        return Stream.of(Arguments.of(DefaultMethodFilter_filter_Test.NonExistentClass.class, "anyMethod", false), Arguments.of(DefaultMethodFilter_filter_Test.PublicClassWithStaticMethod.class, "staticMethod", true), Arguments.of(DefaultMethodFilter_filter_Test.PublicClassWithInstanceMethod.class, "instanceMethod", false), Arguments.of(DefaultMethodFilter_filter_Test.PublicClassWithProtectedMethod.class, "protectedMethod", true), Arguments.of(DefaultMethodFilter_filter_Test.PackagePrivateClass.class, "packageMethod", true), // duplicate for parity
        Arguments.of(DefaultMethodFilter_filter_Test.PackagePrivateClass.class, "packageMethod", true), Arguments.of(DefaultMethodFilter_filter_Test.PublicClass.class, "privateMethod", true), Arguments.of(DefaultMethodFilter_filter_Test.PublicClassWithMethodWithArgs.class, "methodWithArgs", false), Arguments.of(DefaultMethodFilter_filter_Test.SubClassExtendsPublicBase.class, "inheritedPublicMethod", false), Arguments.of(DefaultMethodFilter_filter_Test.PublicClassWithPackagePrivateMethod.class, "packagePrivateMethod", true), Arguments.of(DefaultMethodFilter_filter_Test.PublicClassWithPrivateStaticMethod.class, "privateStaticMethod", true), Arguments.of(DefaultMethodFilter_filter_Test.PublicClassWithProtectedStaticMethod.class, "protectedStaticMethod", true), Arguments.of(DefaultMethodFilter_filter_Test.PublicClassWithDefaultStaticMethod.class, "defaultStaticMethod", true), Arguments.of(DefaultMethodFilter_filter_Test.OuterClassWithPrivateInnerClass.PrivateInner.class, "innerPublicMethod", true));
    }

    /**
     * Provides all test cases where the filter is expected to throw an exception.
     */
    private static Stream<Arguments> exceptionCases() {
        return Stream.of(Arguments.of(null, "anyMethod", NullPointerException.class), Arguments.of(DefaultMethodFilter_filter_Test.PublicClassWithInstanceMethod.class, null, NullPointerException.class), Arguments.of(DefaultMethodFilter_filter_Test.PublicClassWithInstanceMethod.class, "", IllegalArgumentException.class), Arguments.of(int.class, "toString", IllegalArgumentException.class));
    }

//     @Test
//     void returnsFalseWhenMethodNotFound() {
//         assertFalse(filter.filter(DefaultMethodFilter_filter_Test.PublicClass.class, "nonExistentMethod"), "filter should return false when the method cannot be located");
//     }

//     @Test
//     void filtersStaticMethod() {
//         assertTrue(filter.filter(DefaultMethodFilter_filter_Test.PublicClass.class, "staticMethod"), "static methods must be filtered (return true)");
//     }

//     @Test
//     void filtersMethodOnNonPublicClass() {
//         assertTrue(filter.filter(DefaultMethodFilter_filter_Test.PackagePrivateClass.class, "packageMethod"), "methods declared in a non‑public class must be filtered");
//     }

//     @Test
//     void filtersNonPublicMethodInPublicClass() {
//         assertTrue(filter.filter(DefaultMethodFilter_filter_Test.PublicClass.class, "privateMethod"), "private methods in a public class must be filtered");
//     }

//     @Test
//     void filtersProtectedMethodInPublicClass() {
//         assertTrue(filter.filter(DefaultMethodFilter_filter_Test.ClassWithProtected.class, "protectedMethod"), "protected (non‑public) methods must be filtered");
//     }

//     @Test
//     void doesNotFilterPublicInstanceMethod() {
//         assertFalse(filter.filter(DefaultMethodFilter_filter_Test.PublicClass.class, "instanceMethod"), "public instance methods should not be filtered (return false)");
//     }

//     @ParameterizedTest(name = "[{index}] {0}.{1} → {2}")
//     @MethodSource("booleanCases")
//     void testFilterBooleanOutcomes(Class<?> clazz, String methodName, boolean expected) {
//         assertEquals(expected, filter.filter(clazz, methodName), () -> String.format("filter(%s, \"%s\") expected %s", clazz.getSimpleName(), methodName, expected));
//     }

//     @ParameterizedTest(name = "[{index}] {0}.{1} throws {2}")
//     @MethodSource("exceptionCases")
//     void testFilterExceptionScenarios(Class<?> clazz, String methodName, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> filter.filter(clazz, methodName), () -> String.format("filter(%s, \"%s\") should throw %s", clazz == null ? "null" : clazz.getSimpleName(), methodName, expectedException.getSimpleName()));
//     }
}