package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedMethodFilterTest {

    /*** 1. Basic positive match ***/
    @Test
    public void filter_ShouldReturnTrue_WhenClassAndMethodMatch() {
        // Arrange
        Class<?> targetClass = String.class;
        String targetMethod = "length";
        NamedMethodFilter filter = new NamedMethodFilter(targetClass, targetMethod);

        // Act
        boolean result = filter.filter(targetClass, targetMethod);

        // Assert
        assertTrue("Filter should return true when both class and method name match exactly", result);
    }

    /*** 2. Class mismatch ***/
    @Test
    public void filter_ShouldReturnFalse_WhenClassDoesNotMatch() {
        // Arrange
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");

        // Act
        boolean result = filter.filter(Integer.class, "length");

        // Assert
        assertFalse("Filter should return false when the class does not match", result);
    }

    /*** 3. Method name mismatch ***/
    @Test
    public void filter_ShouldReturnFalse_WhenMethodNameDoesNotMatch() {
        // Arrange
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");

        // Act
        boolean result = filter.filter(String.class, "substring");

        // Assert
        assertFalse("Filter should return false when the method name does not match", result);
    }

    /*** 4. Both class and method name mismatch ***/
    @Test
    public void filter_ShouldReturnFalse_WhenBothClassAndMethodDoNotMatch() {
        // Arrange
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");

        // Act
        boolean result = filter.filter(Integer.class, "intValue");

        // Assert
        assertFalse("Filter should return false when neither class nor method name match", result);
    }

    /*** 5. Subclass does not match (equals is strict) ***/
    @Test
    public void filter_ShouldReturnFalse_WhenClassIsSubclassOfTarget() {
        // Arrange
        NamedMethodFilter filter = new NamedMethodFilter(Number.class, "intValue");

        // Act
        boolean result = filter.filter(Integer.class, "intValue");

        // Assert
        assertFalse("Filter should use strict Class.equals, therefore subclass should not match", result);
    }

    /*** 6. Null class passed to filter (should return false, not throw) ***/
    @Test
    public void filter_ShouldReturnFalse_WhenProvidedClassIsNull() {
        // Arrange
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");

        // Act
        boolean result = filter.filter(null, "length");

        // Assert
        assertFalse("Filter should return false when the supplied class is null", result);
    }

    /*** 7. Null method name passed to filter (should return false, not throw) ***/
    @Test
    public void filter_ShouldReturnFalse_WhenProvidedMethodNameIsNull() {
        // Arrange
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");

        // Act
        boolean result = filter.filter(String.class, null);

        // Assert
        assertFalse("Filter should return false when the supplied method name is null", result);
    }

    /*** 8. Constructor receives null class – filter call throws NPE ***/
    @Test(expected = NullPointerException.class)
    public void filter_ShouldThrowNPE_WhenFilterConstructedWithNullClass() {
        // Arrange
        NamedMethodFilter filter = new NamedMethodFilter(null, "anyMethod");

        // Act
        filter.filter(String.class, "anyMethod"); // this.clazz is null → NPE on equals()
    }

    /*** 9. Constructor receives null method name – filter call throws NPE ***/
    @Test(expected = NullPointerException.class)
    public void filter_ShouldThrowNPE_WhenFilterConstructedWithNullMethodName() {
        // Arrange
        NamedMethodFilter filter = new NamedMethodFilter(String.class, null);

        // Act
        filter.filter(String.class, "anyMethod"); // this.methodName is null → NPE on equals()
    }

    /*** 10. Verify that filter implements MethodFilter interface ***/
    @Test
    public void filter_ShouldBeInstanceOfMethodFilterInterface() {
        // Arrange
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");

        // Assert
        assertThat(filter, instanceOf(MethodFilter.class));
    }
}
