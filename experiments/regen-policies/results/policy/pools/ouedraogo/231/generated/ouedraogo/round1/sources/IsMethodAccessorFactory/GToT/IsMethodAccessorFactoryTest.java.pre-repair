package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link IsMethodAccessorFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal behaviour of {@code createIsName}</li>
 *   <li>Edge cases for {@code createIsName} (empty / null strings, single‑character names)</li>
 *   <li>Correct handling of primitive {@code boolean} fields</li>
 *   <li>Correct handling of wrapper {@code Boolean} fields</li>
 *   <li>Returning {@code null} for non‑boolean field types</li>
 *   <li>Verification that the produced {@link Accessor} really references the generated “is” method</li>
 * </ul>
 *
 * No mocking frameworks are used – the tests rely on the real {@link Accessor}
 * implementation and on reflective field access.
 */
public class IsMethodAccessorFactoryTest {

    private final IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

    /* -------------------------------------------------------------
     *  Tests for the static helper createIsName(String)
     * ------------------------------------------------------------- */

    @Test
    public void testCreateIsNameStandard() {
        String result = IsMethodAccessorFactory.createIsName("active");
        assertEquals("isActive", result);
    }

    @Test
    public void testCreateIsNameSingleCharacter() {
        // field name "x" → method name "isX"
        String result = IsMethodAccessorFactory.createIsName("x");
        assertEquals("isX", result);
    }

    @Test
    public void testCreateIsNameAlreadyUpperCase() {
        // field name "Enabled" → method name "isEnabled" (first char stays upper‑case)
        String result = IsMethodAccessorFactory.createIsName("Enabled");
        assertEquals("isEnabled", result);
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testCreateIsNameEmptyString() {
        // charAt(0) on an empty string throws StringIndexOutOfBoundsException
        IsMethodAccessorFactory.createIsName("");
    }

    @Test(expected = NullPointerException.class)
    public void testCreateIsNameNull() {
        // Passing null should cause a NullPointerException at charAt()
        IsMethodAccessorFactory.createIsName(null);
    }

    /* -------------------------------------------------------------
     *  Tests for buildAccessor(Field, Map, String)
     * ------------------------------------------------------------- */

    @Test
    public void testBuildAccessorWithPrimitiveBoolean() throws Exception {
        // Arrange
        PrimitiveBean bean = new PrimitiveBean();
        bean.setActive(true);                                   // set the value via setter
        Field field = PrimitiveBean.class.getDeclaredField("active");
        Map<Class<?>, Map<String, String>> emptyMap = Collections.emptyMap();
        String uniqueName = "uniquePrimitive";

        // Act
        Accessor accessor = factory.buildAccessor(field, emptyMap, uniqueName);

        // Assert
        assertNotNull("Accessor should be created for primitive boolean field", accessor);
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name must follow is‑pattern", "isActive", accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be preserved", uniqueName, accessor.getUniqueFieldName());

        // The accessor should retrieve the current value via the isActive() method
        Object retrieved = accessor.retrieve(bean);
        assertTrue("Retrieved value must match the bean's boolean state", (Boolean) retrieved);
    }

    @Test
    public void testBuildAccessorWithWrapperBoolean() throws Exception {
        // Arrange
        WrapperBean bean = new WrapperBean();
        bean.setEnabled(Boolean.FALSE);
        Field field = WrapperBean.class.getDeclaredField("enabled");
        Map<Class<?>, Map<String, String>> emptyMap = Collections.emptyMap();
        String uniqueName = "uniqueWrapper";

        // Act
        Accessor accessor = factory.buildAccessor(field, emptyMap, uniqueName);

        // Assert
        assertNotNull("Accessor should be created for Boolean wrapper field", accessor);
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name must follow is‑pattern", "isEnabled", accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be preserved", uniqueName, accessor.getUniqueFieldName());

        // Retrieve the value – should be Boolean.FALSE
        Object retrieved = accessor.retrieve(bean);
        assertEquals("Retrieved value must be Boolean.FALSE", Boolean.FALSE, retrieved);
    }

    @Test
    public void testBuildAccessorWithNonBooleanField() throws Exception {
        // Arrange
        NonBooleanBean bean = new NonBooleanBean();
        Field field = NonBooleanBean.class.getDeclaredField("count");
        Map<Class<?>, Map<String, String>> emptyMap = Collections.emptyMap();

        // Act
        Accessor accessor = factory.buildAccessor(field, emptyMap, "anyName");

        // Assert
        assertNull("Accessor must be null for non‑boolean field types", accessor);
    }

    /* -------------------------------------------------------------
     *  Helper bean classes used by the tests
     * ------------------------------------------------------------- */

    /**
     * Simple bean with a primitive {@code boolean} field and a conventional
     * {@code isX()} accessor.
     */
    public static class PrimitiveBean {
        private boolean active;

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }
    }

    /**
     * Simple bean with a {@link Boolean} wrapper field and a conventional
     * {@code isX()} accessor.
     */
    public static class WrapperBean {
        private Boolean enabled;

        public Boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(Boolean enabled) {
            this.enabled = enabled;
        }
    }

    /**
     * Bean that does NOT contain a boolean field – used to verify that the
     * factory returns {@code null}.
     */
    public static class NonBooleanBean {
        private int count;

        public int getCount() {
            return count;
        }
    }
}
