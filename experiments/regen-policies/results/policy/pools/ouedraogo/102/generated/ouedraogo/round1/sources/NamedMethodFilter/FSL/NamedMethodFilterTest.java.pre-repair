package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedMethodFilterTest {

    // Helper classes for testing class equality
    private static class DummyClassA {}
    private static class DummyClassB {}

    @Test
    public void filter_MatchesExactClassAndMethodName_ReturnsTrue() {
        NamedMethodFilter filter = new NamedMethodFilter(DummyClassA.class, "process");
        assertTrue("Filter should return true when both class and method name match exactly",
                filter.filter(DummyClassA.class, "process"));
    }

    @Test
    public void filter_DifferentClassSameMethodName_ReturnsFalse() {
        NamedMethodFilter filter = new NamedMethodFilter(DummyClassA.class, "process");
        assertFalse("Filter should return false when class differs even if method name matches",
                filter.filter(DummyClassB.class, "process"));
    }

    @Test
    public void filter_SameClassDifferentMethodName_ReturnsFalse() {
        NamedMethodFilter filter = new NamedMethodFilter(DummyClassA.class, "process");
        assertFalse("Filter should return false when method name differs even if class matches",
                filter.filter(DummyClassA.class, "execute"));
    }

    @Test
    public void filter_BothClassAndMethodNameDiffer_ReturnsFalse() {
        NamedMethodFilter filter = new NamedMethodFilter(DummyClassA.class, "process");
        assertFalse("Filter should return false when both class and method name differ",
                filter.filter(DummyClassB.class, "execute"));
    }

    @Test
    public void filter_NullClassArgument_ReturnsFalse() {
        NamedMethodFilter filter = new NamedMethodFilter(DummyClassA.class, "process");
        // According to the implementation, this.clazz.equals(null) will be false, not NPE
        assertFalse("Filter should return false when the class argument is null",
                filter.filter(null, "process"));
    }

    @Test
    public void filter_NullMethodNameArgument_ReturnsFalse() {
        NamedMethodFilter filter = new NamedMethodFilter(DummyClassA.class, "process");
        // this.methodName.equals(null) will be false
        assertFalse("Filter should return false when the method name argument is null",
                filter.filter(DummyClassA.class, null));
    }

    @Test
    public void filter_NullClassAndMethodNameArguments_ReturnsFalse() {
        NamedMethodFilter filter = new NamedMethodFilter(DummyClassA.class, "process");
        assertFalse("Filter should return false when both arguments are null",
                filter.filter(null, null));
    }

    @Test(expected = NullPointerException.class)
    public void constructor_NullClass_ThrowsNPEOnFilter() {
        // Constructing with a null class is allowed (no explicit check), but calling filter will NPE
        NamedMethodFilter filter = new NamedMethodFilter(null, "anyMethod");
        // This call should throw NPE because filter attempts this.clazz.equals(clazz)
        filter.filter(DummyClassA.class, "anyMethod");
    }

    @Test(expected = NullPointerException.class)
    public void constructor_NullMethodName_ThrowsNPEOnFilter() {
        // Constructing with a null method name is allowed, but filter will NPE on this.methodName.equals(...)
        NamedMethodFilter filter = new NamedMethodFilter(DummyClassA.class, null);
        filter.filter(DummyClassA.class, "anyMethod");
    }

    @Test
    public void filter_ImplementsMethodFilterInterface() {
        NamedMethodFilter filter = new NamedMethodFilter(DummyClassA.class, "process");
        assertTrue("NamedMethodFilter should be assignable to MethodFilter",
                filter instanceof MethodFilter);
    }

    @Test
    public void filter_SameInstanceMultipleCalls_ConsistentResult() {
        NamedMethodFilter filter = new NamedMethodFilter(DummyClassA.class, "process");
        // First call
        assertTrue(filter.filter(DummyClassA.class, "process"));
        // Second call with same arguments
        assertTrue(filter.filter(DummyClassA.class, "process"));
        // Third call with different arguments
        assertFalse(filter.filter(DummyClassB.class, "process"));
    }

    @Test
    public void filter_MethodNameCaseSensitivity() {
        NamedMethodFilter filter = new NamedMethodFilter(DummyClassA.class, "Process");
        // Exact case match
        assertTrue(filter.filter(DummyClassA.class, "Process"));
        // Different case should not match
        assertFalse(filter.filter(DummyClassA.class, "process"));
    }

    @Test
    public void filter_ClassEqualityUsingDifferentClassLoaders_NotApplicable() {
        // This test documents that equality is based on Class object identity.
        // Since we cannot create another class loader easily here, we simply assert that
        // two different Class objects (even if they represent the same name) are not equal.
        Class<?> classFromReflection = DummyClassA.class;
        Class<?> anotherReference = Class.forName(DummyClassA.class.getName());
        assertSame("Both references should point to the same Class object in the same loader",
                classFromReflection, anotherReference);

        NamedMethodFilter filter = new NamedMethodFilter(classFromReflection, "process");
        assertTrue(filter.filter(anotherReference, "process"));
    }
}
