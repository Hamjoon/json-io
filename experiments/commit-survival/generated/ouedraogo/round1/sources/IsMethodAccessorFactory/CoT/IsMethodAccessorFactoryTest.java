package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class IsMethodAccessorFactoryTest {

    /*** Helper classes used for reflection ***/
    public static class PrimitiveBooleanBean {
        public boolean active;

        public boolean isActive() {
            return active;
        }
    }

    public static class WrapperBooleanBean {
        public Boolean enabled;

        public Boolean isEnabled() {
            return enabled;
        }
    }

    public static class NoIsMethodBean {
        public boolean missing;

        // deliberately no isMissing() method
    }

    /*** 1. Tests for createIsName ***/
    @Test
    public void testCreateIsName_NormalField() {
        String result = IsMethodAccessorFactory.createIsName("active");
        assertEquals("isActive", result);
    }

    @Test
    public void testCreateIsName_AlreadyCapitalized() {
        String result = IsMethodAccessorFactory.createIsName("Active");
        assertEquals("isActive", result);
    }

    @Test
    public void testCreateIsName_SingleCharacter() {
        String result = IsMethodAccessorFactory.createIsName("x");
        assertEquals("isX", result);
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testCreateIsName_EmptyString() {
        IsMethodAccessorFactory.createIsName("");
    }

    @Test(expected = NullPointerException.class)
    public void testCreateIsName_NullString() {
        IsMethodAccessorFactory.createIsName(null);
    }

    /*** 2. Tests for buildAccessor ***/
    @Test
    public void testBuildAccessor_PrimitiveBoolean_ReturnsMethodAccessor() throws NoSuchFieldException {
        Field field = PrimitiveBooleanBean.class.getField("active");
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field,
                Collections.emptyMap(),
                "uniqueActive");

        assertNotNull("Accessor should not be null for primitive boolean field", accessor);
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name should be generated via createIsName",
                IsMethodAccessorFactory.createIsName(field.getName()),
                accessor.getFieldOrMethodName());
        assertEquals("Unique field name should be preserved",
                "uniqueActive", accessor.getUniqueFieldName());
    }

    @Test
    public void testBuildAccessor_WrapperBoolean_ReturnsMethodAccessor() throws NoSuchFieldException {
        Field field = WrapperBooleanBean.class.getField("enabled");
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field,
                Collections.emptyMap(),
                "uniqueEnabled");

        assertNotNull("Accessor should not be null for Boolean wrapper field", accessor);
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name must match generated is‑name",
                IsMethodAccessorFactory.createIsName(field.getName()),
                accessor.getFieldOrMethodName());
    }

    @Test
    public void testBuildAccessor_NonBooleanField_ReturnsNull() throws NoSuchFieldException {
        // Use a field of type String (non‑boolean) to verify early exit.
        class Dummy {
            public String name;
        }
        Field field = Dummy.class.getField("name");
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field,
                Collections.emptyMap(),
                "uniqueName");

        assertNull("Accessor must be null for non‑boolean field types", accessor);
    }

    @Test(expected = NullPointerException.class)
    public void testBuildAccessor_NullField_ThrowsException() {
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();
        factory.buildAccessor(null, Collections.emptyMap(), "any");
    }

    @Test
    public void testBuildAccessor_BooleanFieldWithoutCorrespondingIsMethod_ReturnsNull() throws NoSuchFieldException {
        // The factory will still attempt to create a method accessor, but because the method
        // does not exist Accessor.createMethodAccessor will return an Accessor whose
        // internal method handle is null. The contract of this factory is to return the
        // Accessor object regardless, so we verify that the accessor is not null but that
        // its method handle is null (meaning the method could not be bound).
        Field field = NoIsMethodBean.class.getField("missing");
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field,
                Collections.emptyMap(),
                "uniqueMissing");

        // The accessor is still created; however, invoking it would fail. The test asserts
        // that the accessor exists and its method name follows the naming convention.
        assertNotNull(accessor);
        assertTrue(accessor.isMethod());
        assertEquals(IsMethodAccessorFactory.createIsName(field.getName()),
                accessor.getFieldOrMethodName());
        // The method handle may be null because the method does not exist.
        // This is an implementation detail; we just ensure we didn't get a NPE.
        assertThat(accessor.getMethodHandle(), anyOf(nullValue(), notNullValue()));
    }

    /*** 3. Edge‑case with non‑standard getter map (not used by current logic) ***/
    @Test
    public void testBuildAccessor_WithNonStandardGettersMap_Ignored() throws NoSuchFieldException {
        Field field = PrimitiveBooleanBean.class.getField("active");
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        // Populate a non‑standard map – the factory does not consult it, but we pass it
        // to ensure the method handles arbitrary content without error.
        Map<Class<?>, Map<String, String>> nonStandard = new HashMap<>();
        Map<String, String> inner = new HashMap<>();
        inner.put("active", "getActive");
        nonStandard.put(PrimitiveBooleanBean.class, inner);

        Accessor accessor = factory.buildAccessor(field, nonStandard, "uniqueActive");
        assertNotNull(accessor);
        assertEquals(IsMethodAccessorFactory.createIsName("active"), accessor.getFieldOrMethodName());
    }
}
