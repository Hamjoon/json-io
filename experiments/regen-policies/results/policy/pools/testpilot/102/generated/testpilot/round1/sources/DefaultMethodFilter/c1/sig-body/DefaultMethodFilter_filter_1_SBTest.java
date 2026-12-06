package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class DefaultMethodFilter_filter_1_SBTest {

    // ----- Helper classes for the test scenarios -----
    public static class PublicClass {
        public static void staticMethod() {}
        public void instanceMethod() {}
        protected void protectedMethod() {}
    }

    // package‑private (non‑public) class
    static class PackagePrivateClass {
        public void publicMethod() {}
    }

    @Test
    public void testFilter() {
        DefaultMethodFilter filter = new DefaultMethodFilter();

        // 1. Static method on a public class → should be filtered (true)
        assertThat(filter.filter(PublicClass.class, "staticMethod"), is(true));

        // 2. Public instance method on a public class → should NOT be filtered (false)
        assertThat(filter.filter(PublicClass.class, "instanceMethod"), is(false));

        // 3. Non‑public (protected) method on a public class → should be filtered (true)
        assertThat(filter.filter(PublicClass.class, "protectedMethod"), is(true));

        // 4. Public method on a non‑public (package‑private) class → should be filtered (true)
        assertThat(filter.filter(PackagePrivateClass.class, "publicMethod"), is(true));

        // 5. Method name that does not exist → should return false (method not found)
        assertThat(filter.filter(PublicClass.class, "nonExistentMethod"), is(false));
    }
}
