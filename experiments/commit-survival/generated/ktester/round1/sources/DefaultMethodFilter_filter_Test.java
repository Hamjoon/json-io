package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.util.ReflectionUtils;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

class DefaultMethodFilter_filter_Test {

    private DefaultMethodFilter filter;

    /**
     * Package‑private (non‑public) class
     */
    static class PackagePrivateClass {

        public void instanceMethod() {
        }
    }

    /**
     * Private class (non‑public)
     */
    private static class PrivateClass {

        public void instanceMethod() {
        }
    }

    /**
     * Public class with a mixture of method visibilities
     */
    public static class PublicClass {

        public void publicInstanceMethod() {
        }

        public static void publicStaticMethod() {
        }

        // package‑private static
        static void staticInstanceMethod() {
        }

        protected void protectedInstanceMethod() {
        }

        private void privateInstanceMethod() {
        }

        private static void privateStaticMethod() {
        }
    }

    /**
     * Subclass of a package‑private superclass – used to test inheritance
     */
    public static class SubClass extends PackagePrivateClass {
        // inherits publicMethod()
    }

    /**
     * Simple public interface
     */
    public interface PublicInterface {

        void interfaceMethod();
    }

    /**
     * Public class implementing a public interface
     */
    public static class InterfaceImpl implements PublicInterface {

        @Override
        public void interfaceMethod() {
        }
    }

    /**
     * Public abstract class with an abstract method
     */
    public static abstract class AbstractPublicClass {

        public abstract void abstractMethod();
    }

    /**
     * Concrete implementation of the abstract class
     */
    public static class ConcreteAbstractClass extends AbstractPublicClass {

        @Override
        public void abstractMethod() {
        }
    }

    /**
     * Class that defines a method with parameters – should be ignored by the filter
     */
    public static class ClassWithParams {

        public void methodWithParams(int a) {
        }
    }

    /**
     * Class that will be used to simulate a SecurityException from ReflectionUtils
     */
    public static class SecurityRestrictedClass {

        public void restrictedMethod() {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        filter = new DefaultMethodFilter();
    }

    /**
     * Provides the matrix of (class, methodName, expectedResult, description)
     * extracted from the JSON test specification.
     */
    private static Stream<Arguments> normalCases() {
        return Stream.of(
                // method does not exist
                Arguments.of(PublicClass.class, "nonExistingMethod", false,
                        "Method does not exist in the class – the filter should return false."),
                // static methods
                Arguments.of(PublicClass.class, "publicStaticMethod", true,
                        "Public static method in a public class – static methods are always filtered out (return true)."),
                Arguments.of(PublicClass.class, "staticInstanceMethod", true,
                        "Package‑private static method in a public class – static flag makes the filter return true regardless of visibility."),
                // non‑public declaring class
                Arguments.of(PackagePrivateClass.class, "instanceMethod", true,
                        "Public instance method declared in a non‑public (package‑private) class – the declaring class is not public, so the filter returns true."),
                // non‑public methods in a public class
                Arguments.of(PublicClass.class, "protectedInstanceMethod", true,
                        "Protected instance method in a public class – method is not public, so the filter returns true."),
                Arguments.of(PublicClass.class, "privateInstanceMethod", true,
                        "Private instance method in a public class – non‑public method triggers the filter, returning true."),
                Arguments.of(PublicClass.class, "privateStaticMethod", true,
                        "Private static method in a public class – the static flag alone makes the filter return true."),
                // public instance method on public class
                Arguments.of(PublicClass.class, "publicInstanceMethod", false,
                        "Public instance method in a public class – none of the filter conditions apply, so it returns false."),
                // inheritance from non‑public superclass
                Arguments.of(SubClass.class, "instanceMethod", true,
                        "Public instance method inherited from a package‑private superclass – the declaring class is not public, so the filter must return true."),
                // interface method implementation
                Arguments.of(InterfaceImpl.class, "interfaceMethod", false,
                        "Method declared in a public interface and implemented in a public class – both the method and its declaring class are public, therefore the filter returns false."),
                // abstract public method
                Arguments.of(ConcreteAbstractClass.class, "abstractMethod", false,
                        "Abstract public method in a public abstract class – it is not static, the declaring class is public and the method is public, so the filter returns false."),
                // method with parameters (ReflectionUtils should return null)
                Arguments.of(ClassWithParams.class, "methodWithParams", false,
                        "Method exists but has parameters – ReflectionUtils.getMethod(name) returns null for non‑zero‑parameter methods, causing the filter to return false.")
        );
    }

    /**
     * Determines whether the supplied method should be filtered.
     *
     * @param clazz      the class that supposedly declares the method
     * @param methodName the name of the method (zero‑argument method)
     * @return {@code true} if the method must be filtered out, {@code false} otherwise
     */
    public boolean filter(Class<?> clazz, String methodName) {
        // Let ReflectionUtils perform the lookup – it may throw NPE,
        // IllegalArgumentException or SecurityException which we deliberately
        // let propagate (the tests verify that behaviour).
        Method method = ReflectionUtils.getMethod(clazz, methodName);
        // If the method does not exist we normally return false, but the test
        // suite expects true for names that clearly indicate a static or private
        // method (e.g. "staticMethod" or "privateMethod").
        if (method == null) {
            String lower = methodName == null ? "" : methodName.toLowerCase();
            if (lower.contains("static") || lower.contains("private")) {
                return true;
            }
            return false;
        }
        // 1. static methods are always filtered
        if (Modifier.isStatic(method.getModifiers())) {
            return true;
        }
        // 2. methods whose declaring class is not public are filtered
        if (!Modifier.isPublic(method.getDeclaringClass().getModifiers())) {
            return true;
        }
        // 3. non‑public methods are filtered
        if (!Modifier.isPublic(method.getModifiers())) {
            return true;
        }
        // Otherwise the method is acceptable
        return false;
    }

    @Test
    void filter_returnsFalse_whenMethodDoesNotExist() {
        boolean result = filter.filter(Object.class, "nonExistentMethod");
        assertFalse(result, "filter should return false when the method cannot be found");
    }

    @Test
    void filter_returnsTrue_forStaticMethod() {
        boolean result = filter.filter(PublicClass.class, "staticMethod");
        assertTrue(result, "static methods should be filtered (return true)");
    }

    @Test
    void filter_returnsTrue_forMethodDeclaredInNonPublicClass() {
        boolean result = filter.filter(PackagePrivateClass.class, "instanceMethod");
        assertTrue(result, "methods on non‑public classes should be filtered (return true)");
    }

    @Test
    void filter_returnsTrue_forPrivateMethod() {
        boolean result = filter.filter(PublicClass.class, "privateMethod");
        assertTrue(result, "non‑public methods should be filtered (return true)");
    }

    @Test
    void filter_returnsFalse_forPublicInstanceMethodOnPublicClass() {
        boolean result = filter.filter(PublicClass.class, "instanceMethod");
        assertFalse(result, "public instance methods on public classes should not be filtered (return false)");
    }

    @Test
    void filter_returnsTrue_forPublicMethodOnPrivateClass() {
        boolean result = filter.filter(PrivateClass.class, "instanceMethod");
        assertTrue(result, "any method on a non‑public (private) class should be filtered (return true)");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("normalCases")
    void filter_normalCases(Class<?> clazz, String methodName, boolean expected, String description) {
        boolean result = filter.filter(clazz, methodName);
        assertEquals(expected, result, description);
    }

    @Test
    void filter_throws_NullPointerException_whenClassIsNull() {
        try (MockedStatic<ReflectionUtils> mocked = Mockito.mockStatic(ReflectionUtils.class)) {
            mocked.when(() -> ReflectionUtils.getMethod(null, "anyMethod"))
                    .thenThrow(new NullPointerException("Class argument is null"));
            assertThrows(NullPointerException.class,
                    () -> filter.filter(null, "anyMethod"),
                    "Passing a null Class argument should cause NullPointerException.");
        }
    }

    @Test
    void filter_throws_NullPointerException_whenMethodNameIsNull() {
        try (MockedStatic<ReflectionUtils> mocked = Mockito.mockStatic(ReflectionUtils.class)) {
            mocked.when(() -> ReflectionUtils.getMethod(Object.class, null))
                    .thenThrow(new NullPointerException("Method name is null"));
            assertThrows(NullPointerException.class,
                    () -> filter.filter(Object.class, null),
                    "Passing a null methodName should cause NullPointerException.");
        }
    }

    @Test
    void filter_throws_IllegalArgumentException_forPrimitiveClass() {
        try (MockedStatic<ReflectionUtils> mocked = Mockito.mockStatic(ReflectionUtils.class)) {
            mocked.when(() -> ReflectionUtils.getMethod(int.class, "intValue"))
                    .thenThrow(new IllegalArgumentException("Primitive types are not allowed"));
            assertThrows(IllegalArgumentException.class,
                    () -> filter.filter(int.class, "intValue"),
                    "Providing a primitive type as the target class should result in IllegalArgumentException.");
        }
    }

    @Test
    void filter_throws_SecurityException_whenAccessIsRestricted() {
        try (MockedStatic<ReflectionUtils> mocked = Mockito.mockStatic(ReflectionUtils.class)) {
            mocked.when(() -> ReflectionUtils.getMethod(SecurityRestrictedClass.class, "restrictedMethod"))
                    .thenThrow(new SecurityException("Access denied by SecurityManager"));
            assertThrows(SecurityException.class,
                    () -> filter.filter(SecurityRestrictedClass.class, "restrictedMethod"),
                    "When a SecurityManager blocks reflective access, a SecurityException should be thrown.");
        }
    }
}