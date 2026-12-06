package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultMethodFilter_filter_1_SBTest {

    // Public class with various method visibilities
    public static class PublicClass {
        public void publicInstance() {}
        public static void publicStatic() {}
        private void privateInstance() {}
        protected void protectedInstance() {}
    }

    // Package‑private (non‑public) class
    static class NonPublicClass {
        public void anyMethod() {}
    }

    @Test
    public void testFilter() {
        DefaultMethodFilter filter = new DefaultMethodFilter();

        // static method → should be filtered (true)
        assertTrue(filter.filter(PublicClass.class, "publicStatic"));

        // private method → should be filtered (true)
        assertTrue(filter.filter(PublicClass.class, "privateInstance"));

        // protected method → should be filtered (true)
        assertTrue(filter.filter(PublicClass.class, "protectedInstance"));

        // method declared in a non‑public class → should be filtered (true)
        assertTrue(filter.filter(NonPublicClass.class, "anyMethod"));

        // public instance method in a public class → should NOT be filtered (false)
        assertFalse(filter.filter(PublicClass.class, "publicInstance"));

        // non‑existent method name → should return false
        assertFalse(filter.filter(PublicClass.class, "doesNotExist"));
    }
}
