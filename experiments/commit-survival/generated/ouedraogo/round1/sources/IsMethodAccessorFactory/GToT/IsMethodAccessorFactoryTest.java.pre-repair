package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class IsMethodAccessorFactoryTest {

    /* --------------------------------------------------------------------- *
     *  Helper bean used to obtain Field instances for the tests.           *
     * --------------------------------------------------------------------- */
    private static class TestBean {
        public boolean primitiveBool;
        public Boolean wrapperBool;
        public int notBool;
        public boolean b;               // single‑character field name
        public boolean UpperCase;       // field name already starts with upper case
    }

    private static Field getField(String name) throws NoSuchFieldException {
        return TestBean.class.getDeclaredField(name);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for the static utility method createIsName(String)            *
     * --------------------------------------------------------------------- */

    @Test
    public void testCreateIsNameTypical() {
        assertEquals("isFoo", IsMethodAccessorFactory.createIsName("foo"));
    }

    @Test
    public void testCreateIsNameSingleCharacter() {
        assertEquals("isB", IsMethodAccessorFactory.createIsName("b"));
    }

    @Test
    public void testCreateIsNameAlreadyUpperCase() {
        assertEquals("isUpperCase", IsMethodAccessorFactory.createIsName("UpperCase"));
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testCreateIsNameEmptyString() {
        IsMethodAccessorFactory.createIsName("");
    }

    /* --------------------------------------------------------------------- *
     *  Tests for the instance method buildAccessor(Field, Map, String)     *
     * --------------------------------------------------------------------- */

    @Test
    public void testBuildAccessorWithPrimitiveBoolean() throws Exception {
        Field field = getField("primitiveBool");
        AccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field, Collections.emptyMap(), "uniqueName1");

        assertNotNull("Accessor should be created for primitive boolean field", accessor);
        assertTrue("Accessor must represent a method accessor", accessor.isMethod());
        assertEquals("Method name must follow isX convention", "isPrimitiveBool", accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be propagated", "uniqueName1", accessor.getUniqueFieldName());
        assertEquals(boolean.class, accessor.getFieldType());
    }

    @Test
    public void testBuildAccessorWithWrapperBoolean() throws Exception {
        Field field = getField("wrapperBool");
        AccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field, Collections.emptyMap(), "uniqueName2");

        assertNotNull("Accessor should be created for Boolean wrapper field", accessor);
        assertTrue("Accessor must represent a method accessor", accessor.isMethod());
        assertEquals("Method name must follow isX convention", "isWrapperBool", accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be propagated", "uniqueName2", accessor.getUniqueFieldName());
        assertEquals(Boolean.class, accessor.getFieldType());
    }

    @Test
    public void testBuildAccessorReturnsNullForNonBoolean() throws Exception {
        Field field = getField("notBool");
        AccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field, Collections.emptyMap(), "uniqueName3");

        assertNull("Factory must return null for non‑boolean field types", accessor);
    }

    @Test
    public void testBuildAccessorWithNullNonStandardGettersMap() throws Exception {
        Field field = getField("primitiveBool");
        AccessorFactory factory = new IsMethodAccessorFactory();

        // The implementation never dereferences the map, so null is acceptable.
        Accessor accessor = factory.buildAccessor(field, null, "uniqueName4");

        assertNotNull("Accessor should still be created when nonStandardGetters is null", accessor);
        assertEquals("isPrimitiveBool", accessor.getFieldOrMethodName());
    }

    @Test
    public void testBuildAccessorWithSingleCharacterFieldName() throws Exception {
        Field field = getField("b");
        AccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field, Collections.emptyMap(), "singleChar");

        assertNotNull(accessor);
        assertEquals("isB", accessor.getFieldOrMethodName());
    }

    @Test
    public void testBuildAccessorWithUpperCaseFieldName() throws Exception {
        Field field = getField("UpperCase");
        AccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field, Collections.emptyMap(), "upperCase");

        assertNotNull(accessor);
        // createIsName will capitalize the first character again, leaving it unchanged.
        assertEquals("isUpperCase", accessor.getFieldOrMethodName());
    }

    @Test(expected = NullPointerException.class)
    public void testBuildAccessorWithNullFieldThrowsException() {
        AccessorFactory factory = new IsMethodAccessorFactory();
        // The method immediately dereferences field, so NPE is expected.
        factory.buildAccessor(null, Collections.emptyMap(), "any");
    }
}
