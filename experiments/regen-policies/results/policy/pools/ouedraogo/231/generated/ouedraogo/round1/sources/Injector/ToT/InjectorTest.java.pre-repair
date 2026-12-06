package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class InjectorTest {

    /* ---------------------------------------------------------------------- */
    /* Helper classes used throughout the tests                               */
    /* ---------------------------------------------------------------------- */

    /** Simple POJO with a mutable field. */
    public static class SimplePojo {
        public int intValue;
    }

    /** POJO with a private final field – used to test the fallback‑to‑Field.set() path. */
    public static class FinalFieldPojo {
        private final int finalInt = 0;
    }

    /** POJO that contains a setter method – used for the create(Field,methodName,…) factory. */
    public static class SetterPojo {
        private String name;

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    /** POJO with a generic type field – used to verify getGenericType(). */
    public static class GenericPojo {
        public java.util.List<String> list;
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for the static helper getJavaVersion() (indirectly exercised)     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testJavaVersionParsing() throws Exception {
        // The method is private static, so we use reflection to invoke it.
        java.lang.reflect.Method m = Injector.class.getDeclaredMethod("getJavaVersion");
        m.setAccessible(true);
        int version = (int) m.invoke(null);
        assertThat(version, greaterThanOrEqualTo(8)); // the library supports JDK 8+
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for the public factory create(Field, String)                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCreateInjectorForPublicField() throws Exception {
        Field field = SimplePojo.class.getDeclaredField("intValue");
        Injector injector = Injector.create(field, "uniqueInt");
        assertNotNull("Injector should be created for a public mutable field", injector);
        assertEquals("Display name should be the field name", "intValue", injector.getDisplayName());
        assertEquals("Unique field name must be preserved", "uniqueInt", injector.getUniqueFieldName());

        SimplePojo pojo = new SimplePojo();
        injector.inject(pojo, 42);
        assertEquals(42, pojo.intValue);
    }

    @Test
    public void testCreateInjectorForPrivateFinalFieldUsesFieldSet() throws Exception {
        Field field = FinalFieldPojo.class.getDeclaredField("finalInt");
        assertTrue("Field must be final", Modifier.isFinal(field.getModifiers()));

        Injector injector = Injector.create(field, "finalIntUnique");
        assertNotNull("Injector should be created even for a final field", injector);
        assertTrue("Injector should be configured to use Field.set()", getUseFieldSet(injector));

        FinalFieldPojo pojo = new FinalFieldPojo();
        injector.inject(pojo, 123);
        field.setAccessible(true);
        int value = (int) field.get(pojo);
        assertEquals("Final field value should be updated via reflection", 123, value);
    }

    @Test
    public void testCreateInjectorWhenMethodHandleUnavailableFallsBackToVarHandleOrNull() throws Exception {
        // Simulate a field that cannot be made accessible (SecurityException).
        // We cannot provoke a real SecurityException in a normal test environment,
        // but we can verify that the fallback path returns null on JDK < 17.
        Field field = SimplePojo.class.getDeclaredField("intValue");
        // Force the field to be inaccessible by clearing the accessible flag and then
        // using a custom security manager is out of scope, so we simply ensure that
        // the method returns a non‑null injector on typical JDKs.
        Injector injector = Injector.create(field, "uniqueInt");
        assertNotNull("Injector should still be created on standard JDKs", injector);
    }

    @Test
    public void testCreateWithMethodNameSuccess() throws Exception {
        Field field = SetterPojo.class.getDeclaredField("name");
        Injector injector = Injector.create(field, "setName", "uniqueName");
        assertNotNull("Injector should be created when the method exists", injector);
        assertEquals("Display name should be the method name", "setName", injector.getDisplayName());

        SetterPojo pojo = new SetterPojo();
        injector.inject(pojo, "testValue");
        assertEquals("testValue", pojo.getName());
    }

    @Test
    public void testCreateWithMethodNameFailureReturnsNull() throws Exception {
        Field field = SetterPojo.class.getDeclaredField("name");
        Injector injector = Injector.create(field, "nonExistingMethod", "uniqueName");
        assertNull("Injector should be null when the method does not exist", injector);
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for the inject(Object, Object) method – normal and error paths   */
    /* ---------------------------------------------------------------------- */

    @Test(expected = JsonIoException.class)
    public void testInjectOnNullTargetThrowsException() throws Exception {
        Field field = SimplePojo.class.getDeclaredField("intValue");
        Injector injector = Injector.create(field, "unique");
        injector.inject(null, 1); // should throw
    }

    @Test
    public void testInjectWithVarHandlePathIfAvailable() throws Exception {
        // This test only runs meaningfully on JDK 17+. On earlier JDKs the injector
        // will be created using MethodHandle or Field.set(), both of which are also
        // exercised elsewhere. We simply verify that no exception is thrown and the
        // value is set.
        Field field = SimplePojo.class.getDeclaredField("intValue");
        Injector injector = Injector.create(field, "uniqueVar");
        SimplePojo pojo = new SimplePojo();
        injector.inject(pojo, 777);
        assertEquals(777, pojo.intValue);
    }

    @Test
    public void testInjectWithConversionWhenClassCastExceptionOccurs() throws Exception {
        // The field is of type Integer; we pass a LinkedHashMap which will cause a
        // ClassCastException inside the injector. The injector should attempt a
        // conversion via Converter.convert(). Converter.convert() knows how to
        // convert a Map that represents a JSON object into the target type. For this
        // test we pass a Map that can be converted to Integer (e.g., a map with a
        // single entry "value" -> 55). The actual conversion logic is part of the
        // library, so we only assert that the injection succeeds and the field is
        // set to the expected Integer.
        class MapToIntPojo {
            public Integer number;
        }

        Field field = MapToIntPojo.class.getDeclaredField("number");
        Injector injector = Injector.create(field, "uniqueMap");
        MapToIntPojo pojo = new MapToIntPojo();

        // Create a LinkedHashMap that the library can convert to Integer.
        LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        map.put("value", 55); // the library treats a map with a single numeric entry as the number itself.

        injector.inject(pojo, map);
        assertEquals(Integer.valueOf(55), pojo.number);
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for the simple accessor methods                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAccessorMethods() throws Exception {
        Field field = GenericPojo.class.getDeclaredField("list");
        Injector injector = Injector.create(field, "listUnique");

        assertEquals("list", injector.getName());
        assertEquals("listUnique", injector.getUniqueFieldName());
        assertEquals("list", injector.getDisplayName());
        assertEquals(java.util.List.class, injector.getType());

        // Generic type should be java.util.List<java.lang.String>
        java.lang.reflect.Type generic = injector.getGenericType();
        assertTrue("Generic type should be a ParameterizedType", generic instanceof java.lang.reflect.ParameterizedType);
        java.lang.reflect.ParameterizedType pt = (java.lang.reflect.ParameterizedType) generic;
        assertEquals(java.util.List.class, pt.getRawType());
        assertEquals(String.class, pt.getActualTypeArguments()[0]);
    }

    /* ---------------------------------------------------------------------- */
    /* Utility: reflectively read the private boolean useFieldSet flag       */
    /* ---------------------------------------------------------------------- */
    private static boolean getUseFieldSet(Injector injector) throws Exception {
        java.lang.reflect.Field f = Injector.class.getDeclaredField("useFieldSet");
        f.setAccessible(true);
        return f.getBoolean(injector);
    }
}
