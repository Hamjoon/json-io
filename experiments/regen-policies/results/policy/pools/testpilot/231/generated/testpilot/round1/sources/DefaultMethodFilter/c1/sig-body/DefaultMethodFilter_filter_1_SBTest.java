package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultMethodFilter_filter_1_SBTest {

    // ----- Helper classes for testing -----
    public static class PublicClass {
        public void publicInstance() {}
        private void privateInstance() {}
        public static void publicStatic() {}
    }

    // package‑private (non‑public) class
    static class PackageClass {
        public void publicInstance() {}
    }

    @Test
    public void testFilter() {
        DefaultMethodFilter filter = new DefaultMethodFilter();

        // 1. Public instance method on a public class → NOT filtered (false)
        assertFalse("Public instance method should not be filtered",
                filter.filter(PublicClass.class, "publicInstance"));

        // 2. Private instance method on a public class → filtered (true)
        assertTrue("Private instance method should be filtered",
                filter.filter(PublicClass.class, "privateInstance"));

        // 3. Static method (any visibility) → filtered (true)
        assertTrue("Static method should be filtered",
                filter.filter(PublicClass.class, "publicStatic"));

        // 4. Public method on a non‑public (package‑private) class → filtered (true)
        assertTrue("Method on non‑public class should be filtered",
                filter.filter(PackageClass.class, "publicInstance"));
    }
}
