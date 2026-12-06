package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class IsMethodAccessorFactoryTest {

    /** Helper class containing fields of different types for reflection. */
    private static class Sample {
        public boolean primitiveBool;
        public Boolean objectBool;
        public int intField;
        public String stringField;
        public boolean a;               // single‑character name
        public boolean isActive;        // name already starts with “is”
        public boolean Active;          // first character already uppercase
    }

    /** Returns the {@link Field} object for the given field name in {@link Sample}. */
    private static Field getField(String name) throws NoSuchFieldException {
        return Sample.class.getDeclaredField(name);
    }

    /** Creates an empty non‑standard getters map required by the factory method. */
    private static Map<Class<?>, Map<String, String>> emptyNonStandardGetters() {
        return Collections.emptyMap();
    }

    @Test
    public void testCreateIsName_NormalField() {
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("active"));
        assertEquals("isA", IsMethodAccessorFactory.createIsName("a"));
        assertEquals("isIsActive", IsMethodAccessorFactory.createIsName("isActive"));
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("Active"));
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testCreateIsName_EmptyString() {
        // An empty field name will cause charAt(0) to throw an exception.
        IsMethodAccessorFactory.createIsName("");
    }

    @Test
    public void testBuildAccessor_PrimitiveBoolean() throws Exception {
        Field field = getField("primitiveBool");
        AccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field, emptyNonStandardGetters(), "uniquePrimitive");

        assertNotNull("Accessor should be created for primitive boolean field", accessor);
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name must follow is‑pattern", "isPrimitiveBool", accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be preserved", "uniquePrimitive", accessor.getUniqueFieldName());
        assertEquals("Declaring class must match the field's class", Sample.class, accessor.getDeclaringClass());
        assertEquals("Field type must be boolean primitive", boolean.class, accessor.getFieldType());
    }

    @Test
    public void testBuildAccessor_ObjectBoolean() throws Exception {
        Field field = getField("objectBool");
        AccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field, emptyNonStandardGetters(), "uniqueObject");

        assertNotNull("Accessor should be created for Boolean object field", accessor);
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name must follow is‑pattern", "isObjectBool", accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be preserved", "uniqueObject", accessor.getUniqueFieldName());
        assertEquals("Declaring class must match the field's class", Sample.class, accessor.getDeclaringClass());
        assertEquals("Field type must be Boolean class", Boolean.class, accessor.getFieldType());
    }

    @Test
    public void testBuildAccessor_NonBooleanReturnsNull() throws Exception {
        AccessorFactory factory = new IsMethodAccessorFactory();

        // int field – not boolean
        Field intField = getField("intField");
        assertNull("Non‑boolean primitive should yield null accessor", factory.buildAccessor(intField, emptyNonStandardGetters(), "u1"));

        // String field – not boolean
        Field stringField = getField("stringField");
        assertNull("Non‑boolean object should yield null accessor", factory.buildAccessor(stringField, emptyNonStandardGetters(), "u2"));
    }

    @Test
    public void testBuildAccessor_EdgeCaseFieldNames() throws Exception {
        AccessorFactory factory = new IsMethodAccessorFactory();

        // Single‑character field name
        Field singleChar = getField("a");
        Accessor accessorSingle = factory.buildAccessor(singleChar, emptyNonStandardGetters(), "single");
        assertNotNull(accessorSingle);
        assertEquals("isA", accessorSingle.getFieldOrMethodName());

        // Field name already starting with “is”
        Field alreadyIs = getField("isActive");
        Accessor accessorIs = factory.buildAccessor(alreadyIs, emptyNonStandardGetters(), "alreadyIs");
        assertNotNull(accessorIs);
        assertEquals("isIsActive", accessorIs.getFieldOrMethodName());

        // Field name with leading capital letter
        Field capital = getField("Active");
        Accessor accessorCap = factory.buildAccessor(capital, emptyNonStandardGetters(), "capital");
        assertNotNull(accessorCap);
        assertEquals("isActive", accessorCap.getFieldOrMethodName());
    }
}
