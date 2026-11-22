package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class IsMethodAccessorFactoryTest {

    /* --------------------------------------------------------------------
     * Helper class used to obtain reflective Field objects for the tests.
     * -------------------------------------------------------------------- */
    public static class Sample {
        private boolean active;
        private Boolean enabled;
        private int count;

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }

        public Boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(Boolean enabled) {
            this.enabled = enabled;
        }

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }
    }

    private final AccessorFactory factory = new IsMethodAccessorFactory();
    private final Map<Class<?>, Map<String, String>> emptyMap = Collections.emptyMap();

    /* --------------------------------------------------------------------
     * Tests for the static utility method createIsName(...)
     * -------------------------------------------------------------------- */
    @Test
    public void testCreateIsName_NormalField() {
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("active"));
        assertEquals("isEnabled", IsMethodAccessorFactory.createIsName("enabled"));
        assertEquals("isX", IsMethodAccessorFactory.createIsName("x"));
    }

    @Test
    public void testCreateIsName_AlreadyCapitalized() {
        // First character is already upper‑case – the method still prefixes "is" and keeps the case.
        assertEquals("isIs", IsMethodAccessorFactory.createIsName("Is"));
        assertEquals("isURL", IsMethodAccessorFactory.createIsName("URL"));
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testCreateIsName_EmptyString() {
        // charAt(0) on an empty string throws StringIndexOutOfBoundsException
        IsMethodAccessorFactory.createIsName("");
    }

    @Test(expected = NullPointerException.class)
    public void testCreateIsName_Null() {
        // Passing null should result in a NullPointerException when the method tries to call charAt
        IsMethodAccessorFactory.createIsName(null);
    }

    /* --------------------------------------------------------------------
     * Tests for buildAccessor(...)
     * -------------------------------------------------------------------- */
    @Test
    public void testBuildAccessor_PrimitiveBoolean() throws Exception {
        Field field = Sample.class.getDeclaredField("active");
        Accessor accessor = factory.buildAccessor(field, emptyMap, "active");

        assertNotNull("Accessor should be created for primitive boolean field", accessor);
        assertTrue("Accessor should represent a method", accessor.isMethod());

        // Verify that the generated method name matches the expected "isActive"
        assertEquals("Method name should be 'isActive'",
                "isActive", accessor.getFieldOrMethodName());

        // Verify that the accessor can read the value via the generated method
        Sample sample = new Sample();
        sample.setActive(true);
        Object retrieved = accessor.retrieve(sample);
        assertEquals("Accessor should retrieve true", Boolean.TRUE, retrieved);
    }

    @Test
    public void testBuildAccessor_WrapperBoolean() throws Exception {
        Field field = Sample.class.getDeclaredField("enabled");
        Accessor accessor = factory.buildAccessor(field, emptyMap, "enabled");

        assertNotNull("Accessor should be created for Boolean wrapper field", accessor);
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name should be 'isEnabled'",
                "isEnabled", accessor.getFieldOrMethodName());

        Sample sample = new Sample();
        sample.setEnabled(Boolean.FALSE);
        Object retrieved = accessor.retrieve(sample);
        assertEquals("Accessor should retrieve Boolean.FALSE", Boolean.FALSE, retrieved);
    }

    @Test
    public void testBuildAccessor_NonBooleanFieldReturnsNull() throws Exception {
        Field intField = Sample.class.getDeclaredField("count");
        Accessor accessor = factory.buildAccessor(intField, emptyMap, "count");
        assertNull("Accessor should be null for non‑boolean field", accessor);
    }

    @Test
    public void testBuildAccessor_NullFieldThrowsException() {
        try {
            factory.buildAccessor(null, emptyMap, "any");
            fail("Expected NullPointerException when field argument is null");
        } catch (NullPointerException e) {
            // Expected path
        }
    }

    @Test
    public void testBuildAccessor_UniqueFieldNamePreserved() throws Exception {
        Field field = Sample.class.getDeclaredField("active");
        String uniqueName = "myUniqueActive";
        Accessor accessor = factory.buildAccessor(field, emptyMap, uniqueName);
        assertNotNull(accessor);
        assertEquals("Unique field name should be stored unchanged",
                uniqueName, accessor.getUniqueFieldName());
    }
}
