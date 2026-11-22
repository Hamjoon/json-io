package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class IsMethodAccessorFactoryTest {

    /** --------------------------------------------------------------
     *  Helper classes used only for the tests
     *  -------------------------------------------------------------- */
    private static class BooleanPrimitiveHolder {
        public boolean active;
        public BooleanWrapperHolder() {}
    }

    private static class BooleanWrapperHolder {
        public Boolean active;
    }

    private static class IntHolder {
        public int count;
    }

    /** --------------------------------------------------------------
     *  Tests for the static utility method {@code createIsName}
     *  -------------------------------------------------------------- */

    @Test
    public void createIsName_normalFieldName() {
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("active"));
        assertEquals("isX", IsMethodAccessorFactory.createIsName("x"));
        assertEquals("isURL", IsMethodAccessorFactory.createIsName("uRL"));
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void createIsName_emptyStringThrows() {
        // An empty field name has no first character – the implementation will
        // throw a StringIndexOutOfBoundsException when calling charAt(0).
        IsMethodAccessorFactory.createIsName("");
    }

    /** --------------------------------------------------------------
     *  Tests for {@code buildAccessor}
     *  -------------------------------------------------------------- */

    @Test
    public void buildAccessor_booleanPrimitive_returnsMethodAccessor() throws Exception {
        Field field = BooleanPrimitiveHolder.class.getField("active");
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field,
                Collections.emptyMap(),
                "uniqueBooleanPrimitive");

        assertNotNull("Accessor should not be null for primitive boolean field", accessor);
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name must be the conventional 'is' form",
                "isActive", accessor.getFieldOrMethodName());
        // Verify that the accessor can retrieve the value from an instance
        BooleanPrimitiveHolder instance = new BooleanPrimitiveHolder();
        instance.active = true;
        assertEquals(true, accessor.retrieve(instance));
    }

    @Test
    public void buildAccessor_booleanWrapper_returnsMethodAccessor() throws Exception {
        Field field = BooleanWrapperHolder.class.getField("active");
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field,
                Collections.emptyMap(),
                "uniqueBooleanWrapper");

        assertNotNull("Accessor should not be null for Boolean wrapper field", accessor);
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name must be the conventional 'is' form",
                "isActive", accessor.getFieldOrMethodName());

        BooleanWrapperHolder instance = new BooleanWrapperHolder();
        instance.active = Boolean.FALSE;
        assertEquals(Boolean.FALSE, accessor.retrieve(instance));
    }

    @Test
    public void buildAccessor_nonBooleanField_returnsNull() throws Exception {
        Field field = IntHolder.class.getField("count");
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field,
                Collections.emptyMap(),
                "uniqueInt");

        assertNull("Accessor must be null for non‑boolean field types", accessor);
    }

    @Test(expected = NullPointerException.class)
    public void buildAccessor_nullField_throwsNPE() {
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();
        factory.buildAccessor(null, Collections.emptyMap(), "any");
    }

    @Test
    public void buildAccessor_withNonStandardGettersParameterIsIgnored() throws Exception {
        // The factory does not consult the nonStandardGetters map; we verify that
        // providing a non‑empty map does not affect the outcome.
        Map<Class<?>, Map<String, String>> nonStandard = new HashMap<>();
        Map<String, String> inner = new HashMap<>();
        inner.put("active", "getActive");
        nonStandard.put(Boolean.class, inner);

        Field field = BooleanWrapperHolder.class.getField("active");
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field, nonStandard, "unique");
        assertNotNull(accessor);
        assertEquals("isActive", accessor.getFieldOrMethodName());
    }
}
