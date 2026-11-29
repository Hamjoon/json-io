package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link DefaultMethodFilter#filter(Class, String)}.
 */
public class DefaultMethodFilter_filter_1_SBTest {

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    /** Public class with a public instance method and a public static method. */
    public static class PublicClass {
        public void instanceMethod() { }
        public static void staticMethod() { }
    }

    /** Package‑private class with a public instance method. */
    static class PackagePrivateClass {
        public void instanceMethod() { }
    }

    /** Public class with a private instance method. */
    public static class PublicClassWithPrivateMethod {
        private void privateMethod() { }
    }

    // -------------------------------------------------------------------------
    // Test
    // -------------------------------------------------------------------------

    @Test
    public void testFilter() {
        DefaultMethodFilter filter = new DefaultMethodFilter();

        // 1. Method does not exist → false
        assertThat("Non‑existent method should not be filtered",
                filter.filter(PublicClass.class, "nonExistentMethod"),
                Matchers.is(false));

        // 2. Public static method → true (static methods are filtered)
        assertThat("Static method should be filtered",
                filter.filter(PublicClass.class, "staticMethod"),
                Matchers.is(true));

        // 3. Public instance method on a public class → false (allowed)
        assertThat("Public instance method on public class should not be filtered",
                filter.filter(PublicClass.class, "instanceMethod"),
                Matchers.is(false));

        // 4. Public instance method on a non‑public (package‑private) class → true
        assertThat("Method on non‑public class should be filtered",
                filter.filter(PackagePrivateClass.class, "instanceMethod"),
                Matchers.is(true));

        // 5. Non‑public method (private) on a public class → false
        // The filter only inspects public methods; a private method is not found and thus not filtered.
        assertThat("Private method should not be filtered (method not visible to the filter)",
                filter.filter(PublicClassWithPrivateMethod.class, "privateMethod"),
                Matchers.is(false));
    }
}
