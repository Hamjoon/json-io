package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultMethodFilter_filter_1_SBTest {

    // A public class with various methods
    public static class PublicClass {
        public void publicInstance() {}
        static void staticMethod() {}
        private void privateMethod() {}
    }

    // A non‑public (package‑private) class with a public method
    static class NonPublicClass {
        public void publicMethod() {}
    }

    @Test
    public void testFilter() {
        DefaultMethodFilter filter = new DefaultMethodFilter();

        // 1. Public instance method on a public class → should NOT be filtered (false)
        assertFalse("Public instance method should not be filtered",
                filter.filter(PublicClass.class, "publicInstance"));

        // 2. Static method on a public class → should be filtered (true)
        assertTrue("Static method should be filtered",
                filter.filter(PublicClass.class, "staticMethod"));

        // 3. Private (non‑public) method on a public class → should be filtered (true)
        assertTrue("Non‑public method should be filtered",
                filter.filter(PublicClass.class, "privateMethod"));

        // 4. Public method on a non‑public class → should be filtered (true)
        assertTrue("Method on non‑public class should be filtered",
                filter.filter(NonPublicClass.class, "publicMethod"));

        // 5. Non‑existent method → should not be filtered (false)
        assertFalse("Non‑existent method should not be filtered",
                filter.filter(PublicClass.class, "doesNotExist"));
    }
}
