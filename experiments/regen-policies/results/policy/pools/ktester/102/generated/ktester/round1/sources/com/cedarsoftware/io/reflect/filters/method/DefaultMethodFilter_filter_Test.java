package com.cedarsoftware.io.reflect.filters.method;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.ReflectionUtils;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.lang.reflect.InaccessibleObjectException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class DefaultMethodFilter_filter_Test {

    private DefaultMethodFilter filter;

    /**
     * Public class with various method visibilities
     */
    public static class PublicClass {

        public void publicInstance() {
        }

        public static void publicStatic() {
        }

        protected void protectedInstance() {
        }

        private void privateInstance() {
        }
    }

    /**
     * Package‑private (non‑public) class
     */
    static class PackagePrivateClass {

        public void publicInstance() {
        }
    }

    /**
     * Public class with a public method that is NOT static
     */
    public static class AnotherPublicClass {

        public void anotherPublicInstance() {
        }
    }

    /**
     * Public class with a variety of method visibilities
     */
    public static class SamplePublicClass {

        public void instancePublicMethod() {
        }

        public static void staticPublicMethod() {
        }

        private static void staticPrivateMethod() {
        }

        private void privateInstanceMethod() {
        }

        protected void protectedInstanceMethod() {
        }

        // package‑private
        void packagePrivateInstanceMethod() {
        }

        // has a parameter
        public void instanceMethodWithParam(String s) {
        }
    }

    /**
     * Package‑private class (non‑public)
     */
    static class SamplePackagePrivateClass {

        public void instancePublicMethod() {
        }

        public static void staticPublicMethod() {
        }
    }

    /**
     * Superclass used for inheritance tests
     */
    public static class SuperClassPublic {

        public void inheritedPublicInstanceMethod() {
        }

        protected void inheritedProtectedMethod() {
        }

        public static void inheritedStaticPublicMethod() {
        }
    }

    /**
     * Subclass that inherits from a public superclass
     */
    public static class SubClassOfPublic extends SuperClassPublic {
        // No additional members
    }

    /**
     * Interface with a default method
     */
    public interface InterfaceWithDefault {

        default void defaultInterfaceMethod() {
        }
    }

    /**
     * Class implementing the interface with default method
     */
    public static class ImplementationOfInterface implements InterfaceWithDefault {
        // No overrides – uses the default method
    }

    /**
     * Class used to simulate a SecurityManager restriction
     */
    public static class RestrictedClass {

        public void restrictedPublicMethod() {
        }
    }

    /**
     * Class used to simulate an inaccessible module (Java 9+)
     */
    public static class NonOpenModuleClass {

        public void publicMethod() {
        }
    }

    private static class ArgumentsHolder {

        final Class<?> clazz;

        final String methodName;

        final boolean expected;

        final String description;

        ArgumentsHolder(Class<?> clazz, String methodName, boolean expected, String description) {
            this.clazz = clazz;
            this.methodName = methodName;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        filter = new DefaultMethodFilter();
    }

//     private static Stream<ArgumentsHolder> methodExistenceProvider() {
//         return argumentsHolderProvider().map(h -> Arguments.of(h.clazz, h.methodName, h.expected, h.description));
//     }

    // Convert the custom holder objects to the Object[] format required by @MethodSource.
//     private static Stream<Object[]> methodExistenceProvider() {
//         return methodExistenceProvider().map(ArgumentsHolder::toArray);
//     }

    /**
     * Provides a stream of {@link ArgumentsHolder} objects that describe the
     * various scenarios we want to test.
     */
    private static Stream<ArgumentsHolder> argumentsHolderProvider() {
        return Stream.of(// Method existence
        new ArgumentsHolder(SamplePublicClass.class, "nonExistentMethod", false, "Method name does not exist in the class; filter should return false."), // Static methods
        new ArgumentsHolder(SamplePublicClass.class, "staticPublicMethod", true, "Public static method; static flag causes filter to return true."), new ArgumentsHolder(SamplePublicClass.class, "staticPrivateMethod", true, "Private static method; static flag overrides visibility, filter returns true."), // Non‑public class
        new ArgumentsHolder(SamplePackagePrivateClass.class, "instancePublicMethod", true, "Instance public method declared in a package‑private class; declaring class is non‑public, filter returns true."), new ArgumentsHolder(SamplePackagePrivateClass.class, "staticPublicMethod", true, "Static public method in a non‑public class; static flag already true, filter returns true."), // Non‑public methods on public class
        new ArgumentsHolder(SamplePublicClass.class, "privateInstanceMethod", true, "Private instance method on a public class; non‑public method causes filter to return true."), new ArgumentsHolder(SamplePublicClass.class, "protectedInstanceMethod", true, "Protected instance method on a public class; not public, filter returns true."), new ArgumentsHolder(SamplePublicClass.class, "packagePrivateInstanceMethod", true, "Package‑private instance method on a public class; filter returns true."), // Public instance method on public class
        new ArgumentsHolder(SamplePublicClass.class, "instancePublicMethod", false, "Public instance method on a public class; none of the filter conditions match, so it returns false."), // Method with parameters (ReflectionUtils returns null for zero‑arg lookup)
        new ArgumentsHolder(SamplePublicClass.class, "instanceMethodWithParam", false, "Method exists but requires a parameter; ReflectionUtils.getMethod returns null for zero‑parameter lookup, so filter should return false."), // Primitive class argument
        new ArgumentsHolder(int.class, "intValue", false, "Primitive types have no methods; getMethod returns null, so filter should return false."), // Inherited public instance method
        new ArgumentsHolder(SubClassOfPublic.class, "inheritedPublicInstanceMethod", false, "Method is public, non‑static, declared in a public superclass; none of the filter conditions match, so false."), // Inherited protected method
        new ArgumentsHolder(SubClassOfPublic.class, "inheritedProtectedMethod", true, "Protected method inherited from a public superclass is non‑public; filter should return true."), // Interface default method
        new ArgumentsHolder(ImplementationOfInterface.class, "defaultInterfaceMethod", false, "Default interface methods are public instance methods; filter should return false."), // Static method inherited from public superclass
        new ArgumentsHolder(SubClassOfPublic.class, "inheritedStaticPublicMethod", true, "Static method (public) inherited from a public superclass; static flag triggers filter to return true."));
    }

    @Test
    @DisplayName("filter returns false when the method cannot be found")
    void testMethodNotFound() {
        boolean result = filter.filter(PublicClass.class, "nonExistentMethod");
        assertFalse(result, "filter should return false when the method does not exist");
    }

    @Test
    @DisplayName("filter returns true for static methods")
    void testStaticMethodIsFiltered() {
        boolean result = filter.filter(PublicClass.class, "publicStatic");
        assertTrue(result, "static methods should be filtered (return true)");
    }

    @Test
    @DisplayName("filter returns true for methods declared in non‑public classes")
    void testMethodInNonPublicClassIsFiltered() {
        boolean result = filter.filter(PackagePrivateClass.class, "publicInstance");
        assertTrue(result, "methods in non‑public classes should be filtered (return true)");
    }

    @Test
    @DisplayName("filter returns true for non‑public instance methods")
    void testNonPublicInstanceMethodIsFiltered() {
        // protected method
        boolean protectedResult = filter.filter(PublicClass.class, "protectedInstance");
        assertTrue(protectedResult, "protected methods should be filtered (return true)");
        // private method
        boolean privateResult = filter.filter(PublicClass.class, "privateInstance");
        assertTrue(privateResult, "private methods should be filtered (return true)");
    }

    @Test
    @DisplayName("filter returns false for public, non‑static methods on public classes")
    void testPublicNonStaticMethodIsNotFiltered() {
        boolean result = filter.filter(PublicClass.class, "publicInstance");
        assertFalse(result, "public, non‑static methods on public classes should not be filtered (return false)");
    }

    @Test
    @DisplayName("filter returns false for another public, non‑static method")
    void testAnotherPublicNonStaticMethodIsNotFiltered() {
        boolean result = filter.filter(AnotherPublicClass.class, "anotherPublicInstance");
        assertFalse(result, "public, non‑static methods on public classes should not be filtered (return false)");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("methodExistenceProvider")
    @DisplayName("Parameterized test covering normal reflection scenarios")
    void testFilterVariousScenarios(Class<?> clazz, String methodName, boolean expected, String description) {
        boolean result = filter.filter(clazz, methodName);
        assertEquals(expected, result, () -> String.format("Filtering %s.%s expected %s but got %s", clazz.getSimpleName(), methodName, expected, result));
    }

    @Test
    @DisplayName("filter throws NullPointerException when class argument is null")
    void testNullClassArgument() {
        assertThrows(NullPointerException.class, () -> filter.filter(null, "anyMethod"), "Passing a null class reference should cause a NullPointerException");
    }

    @Test
    @DisplayName("filter returns false when method name is null (ReflectionUtils returns null)")
    void testNullMethodNameReturnsFalse() {
        // Mock ReflectionUtils to return null when method name is null
        try (MockedStatic<ReflectionUtils> mocked = Mockito.mockStatic(ReflectionUtils.class)) {
            mocked.when(() -> ReflectionUtils.getMethod(SamplePublicClass.class, null)).thenReturn(null);
            boolean result = filter.filter(SamplePublicClass.class, null);
            assertFalse(result, "When method name is null and ReflectionUtils returns null, filter should return false");
        }
    }

    @Test
    @DisplayName("filter throws NullPointerException when method name is null and ReflectionUtils throws")
    void testNullMethodNameThrowsException() {
        // Mock ReflectionUtils to throw NPE for a null method name
        try (MockedStatic<ReflectionUtils> mocked = Mockito.mockStatic(ReflectionUtils.class)) {
            mocked.when(() -> ReflectionUtils.getMethod(SamplePublicClass.class, null)).thenThrow(new NullPointerException("methodName is null"));
            assertThrows(NullPointerException.class, () -> filter.filter(SamplePublicClass.class, null), "Passing a null method name may cause ReflectionUtils.getMethod to throw NullPointerException");
        }
    }

    @Test
    @DisplayName("filter propagates SecurityException from ReflectionUtils")
    void testSecurityExceptionPropagation() {
        try (MockedStatic<ReflectionUtils> mocked = Mockito.mockStatic(ReflectionUtils.class)) {
            mocked.when(() -> ReflectionUtils.getMethod(RestrictedClass.class, "restrictedPublicMethod")).thenThrow(new SecurityException("Access denied"));
            assertThrows(SecurityException.class, () -> filter.filter(RestrictedClass.class, "restrictedPublicMethod"), "When a SecurityManager denies reflective access, filter should propagate SecurityException");
        }
    }

    @Test
    @DisplayName("filter propagates InaccessibleObjectException from ReflectionUtils")
    void testInaccessibleObjectExceptionPropagation() {
        try (MockedStatic<ReflectionUtils> mocked = Mockito.mockStatic(ReflectionUtils.class)) {
            mocked.when(() -> ReflectionUtils.getMethod(NonOpenModuleClass.class, "publicMethod")).thenThrow(new InaccessibleObjectException("Module not open"));
            assertThrows(InaccessibleObjectException.class, () -> filter.filter(NonOpenModuleClass.class, "publicMethod"), "When a module is not open, filter should propagate InaccessibleObjectException");
        }
    }
}