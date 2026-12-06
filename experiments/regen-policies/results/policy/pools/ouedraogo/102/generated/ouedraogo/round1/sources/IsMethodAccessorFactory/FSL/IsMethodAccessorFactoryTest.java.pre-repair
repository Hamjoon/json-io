package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class IsMethodAccessorFactoryTest {

    // -------------------------------------------------------------------------
    // Helper classes used for reflection in the tests
    // -------------------------------------------------------------------------

    /** Class with a primitive boolean field and a matching “is” accessor method. */
    public static class PrimitiveBool {
        public boolean flag;

        public boolean isFlag() {
            return flag;
        }
    }

    /** Class with a wrapper Boolean field and a matching “is” accessor method. */
    public static class WrapperBool {
        public Boolean enabled;

        public Boolean isEnabled() {
            return enabled;
        }
    }

    /** Class with a non‑boolean field (int) – used to verify that the factory returns null. */
    public static class NonBool {
        public int count;

        public int getCount() {
            return count;
        }
    }

    // -------------------------------------------------------------------------
    // Tests for the static utility method createIsName(...)
    // -------------------------------------------------------------------------

    @Test
    public void testCreateIsNameSimple() {
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("active"));
    }

    @Test
    public void testCreateIsNameSingleCharacter() {
        assertEquals("isX", IsMethodAccessorFactory.createIsName("x"));
    }

    @Test
    public void testCreateIsNameAlreadyStartsWithIs() {
        // The method does not try to be clever – it simply prefixes “is”.
        assertEquals("isIsReady", IsMethodAccessorFactory.createIsName("isReady"));
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testCreateIsNameEmptyStringThrows() {
        // An empty field name triggers charAt(0) which throws an exception.
        IsMethodAccessorFactory.createIsName("");
    }

    // -------------------------------------------------------------------------
    // Tests for buildAccessor(...)
    // -------------------------------------------------------------------------

    /**
     * Verify that a primitive boolean field yields a method based Accessor whose
     * method name matches the generated “is” name and that the Accessor can retrieve
     * the field value via the accessor method.
     */
    @Test
    public void testBuildAccessorWithPrimitiveBoolean() throws Exception {
        Field field = PrimitiveBool.class.getDeclaredField("flag");
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        Map<Class<?>, Map<String, String>> emptyMap = Collections.emptyMap();
        String uniqueName = "unique-primitive";

        Accessor accessor = factory.buildAccessor(field, emptyMap, uniqueName);
        assertNotNull("Accessor should be created for primitive boolean", accessor);
        assertTrue("Accessor should represent a method", accessor.isMethod());

        String expectedMethodName = IsMethodAccessorFactory.createIsName("flag");
        assertEquals("Method name must be the generated is‑name", expectedMethodName, accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be preserved", uniqueName, accessor.getUniqueFieldName());

        // Validate that the accessor actually invokes the method.
        PrimitiveBool instance = new PrimitiveBool();
        instance.flag = true;
        Object result = accessor.retrieve(instance);
        assertEquals("Accessor should return the value produced by isFlag()", Boolean.TRUE, result);
    }

    /**
     * Verify that a wrapper {@link Boolean} field also results in a method accessor.
     */
    @Test
    public void testBuildAccessorWithWrapperBoolean() throws Exception {
        Field field = WrapperBool.class.getDeclaredField("enabled");
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        Map<Class<?>, Map<String, String>> emptyMap = Collections.emptyMap();
        String uniqueName = "unique-wrapper";

        Accessor accessor = factory.buildAccessor(field, emptyMap, uniqueName);
        assertNotNull("Accessor should be created for Boolean wrapper", accessor);
        assertTrue("Accessor should represent a method", accessor.isMethod());

        String expectedMethodName = IsMethodAccessorFactory.createIsName("enabled");
        assertEquals("Method name must be the generated is‑name", expectedMethodName, accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be preserved", uniqueName, accessor.getUniqueFieldName());

        WrapperBool instance = new WrapperBool();
        instance.enabled = Boolean.FALSE;
        Object result = accessor.retrieve(instance);
        assertEquals("Accessor should return the Boolean value from isEnabled()", Boolean.FALSE, result);
    }

    /**
     * For a field that is not boolean (primitive or wrapper) the factory must return {@code null}.
     */
    @Test
    public void testBuildAccessorWithNonBooleanField() throws Exception {
        Field field = NonBool.class.getDeclaredField("count");
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        Map<Class<?>, Map<String, String>> emptyMap = Collections.emptyMap();
        Accessor accessor = factory.buildAccessor(field, emptyMap, "anyUniqueName");
        assertNull("Accessor should be null for non‑boolean field", accessor);
    }

    /**
     * Ensure that the factory respects the {@code nonStandardGetters} argument
     * by passing an empty map – the behavior of the factory does not depend on it,
     * but the test confirms that providing a map does not cause failures.
     */
    @Test
    public void testBuildAccessorWithNonStandardGettersMapProvided() throws Exception {
        // Prepare a map that could hold non‑standard getter information (empty for this test)
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();

        Field field = PrimitiveBool.class.getDeclaredField("flag");
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, "uniqueName");
        assertNotNull("Accessor should still be created when a non‑standard map is supplied", accessor);
        assertTrue(accessor.isMethod());
    }
}
