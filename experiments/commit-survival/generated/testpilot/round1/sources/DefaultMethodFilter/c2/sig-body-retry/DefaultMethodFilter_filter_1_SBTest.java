package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultMethodFilter_filter_1_SBTest {

    // Fixture classes
    public static class PublicClass {
        public static void staticMethod() {}
        public void instanceMethod() {}
        protected void protectedMethod() {}
        void packageMethod() {}
    }

    // Package‑private (default) visibility class
    static class PackagePrivateClass {
        public void publicMethod() {}
    }

    @Test
    public void testFilter() {
        DefaultMethodFilter filter = new DefaultMethodFilter();

        // static method → not allowed (filtered) → false
        assertFalse(filter.filter(PublicClass.class, "staticMethod"));

        // public instance method → allowed (not filtered) → true
        assertTrue(filter.filter(PublicClass.class, "instanceMethod"));

        // protected method → not allowed (filtered) → false
        assertFalse(filter.filter(PublicClass.class, "protectedMethod"));

        // package‑private method → not allowed (filtered) → false
        assertFalse(filter.filter(PublicClass.class, "packageMethod"));

        // method declared in a non‑public class → not allowed (filtered) → false
        assertFalse(filter.filter(PackagePrivateClass.class, "publicMethod"));

        // method does not exist → not allowed (filtered) → false
        assertFalse(filter.filter(PublicClass.class, "nonExistingMethod"));
    }
}
