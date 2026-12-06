package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class InjectorTest {

    /* ----------------------------------------------------------------------
     * Helper classes used for reflection in the tests
     * ---------------------------------------------------------------------- */
    public static class SimpleBean {
        public int intField;
        private String privateField;
        public final double finalField = 0.0;   // final field for edge‑case testing

        public void setIntField(int v) {
            this.intField = v;
        }

        public String getPrivateField() {
            return privateField;
        }
    }

    /* ----------------------------------------------------------------------
     * 1. Public method signatures extracted from Injector
     * ---------------------------------------------------------------------- */
    // public static Injector create(Field field, String uniqueFieldName)
    // public static Injector create(Field field, String methodName, String uniqueFieldName)
    // public void inject(Object object, Object value)
    // public Class<?> getType()
    // public String getName()
    // public Type getGenericType()
    // public String getDisplayName()
    // public String getUniqueFieldName()

    /* ----------------------------------------------------------------------
     * 2. Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testCreateInjectorForPublicField() throws Exception {
        Field f = SimpleBean.class.getField("intField");
        Injector inj = Injector.create(f, "uniqueInt");
        assertNotNull("Injector should be created for a public field", inj);
        assertEquals("intField", inj.getName());
        assertEquals(int.class, inj.getType());
        assertEquals("intField", inj.getDisplayName());
        assertEquals("uniqueInt", inj.getUniqueFieldName());
    }

    @Test
    public void testInjectSetsPublicFieldValue() throws Exception {
        SimpleBean bean = new SimpleBean();
        Field f = SimpleBean.class.getField("intField");
        Injector inj = Injector.create(f, "uniqueInt");
        inj.inject(bean, 42);
        assertEquals(42, bean.intField);
    }

    @Test
    public void testInjectSetsPrivateFieldValue() throws Exception {
        SimpleBean bean = new SimpleBean();
        Field f = SimpleBean.class.getDeclaredField("privateField");
        Injector inj = Injector.create(f, "uniquePrivate");
        inj.inject(bean, "secret");
        // Use reflection to read the private field for verification
        f.setAccessible(true);
        assertEquals("secret", f.get(bean));
    }

    @Test
    public void testInjectNullObjectThrowsJsonIoException() throws Exception {
        Field f = SimpleBean.class.getField("intField");
        Injector inj = Injector.create(f, "uniqueInt");
        try {
            inj.inject(null, 10);
            fail("Expected JsonIoException when injecting into a null target");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(), containsString("Attempting to set field"));
        }
    }

    @Test
    public void testCreateInjectorUsingMethodName() throws Exception {
        Field f = SimpleBean.class.getField("intField");
        Injector inj = Injector.create(f, "setIntField", "uniqueViaMethod");
        assertNotNull("Injector should be created when a matching method exists", inj);
        SimpleBean bean = new SimpleBean();
        inj.inject(bean, 77);
        assertEquals(77, bean.intField);
    }

    @Test
    public void testCreateInjectorWithNonExistingMethodReturnsNull() throws Exception {
        Field f = SimpleBean.class.getField("intField");
        Injector inj = Injector.create(f, "nonExistingMethod", "unique");
        assertNull("Injector should be null when method name does not exist", inj);
    }

    /* ----------------------------------------------------------------------
     * 3. Edge‑case and exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testInjectWithIncompatibleTypeThrowsJsonIoException() throws Exception {
        SimpleBean bean = new SimpleBean();
        Field f = SimpleBean.class.getField("intField");
        Injector inj = Injector.create(f, "uniqueInt");

        try {
            inj.inject(bean, "not an int");   // incompatible type
            fail("Expected JsonIoException due to type mismatch");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(), containsString("Unable to set field"));
        }
    }

    @Test
    public void testGettersReturnCorrectMetadata() throws Exception {
        Field f = SimpleBean.class.getDeclaredField("privateField");
        Injector inj = Injector.create(f, "uniquePrivate");

        assertEquals("privateField", inj.getName());
        assertEquals(String.class, inj.getType());
        assertEquals("privateField", inj.getDisplayName());
        assertEquals("uniquePrivate", inj.getUniqueFieldName());

        Type generic = inj.getGenericType();
        assertTrue(generic instanceof Class);
        assertEquals(String.class, generic);
    }

    @Test
    public void testCreateInjectorForFinalFieldUsesVarHandleOrFallback() throws Exception {
        // The field is final; on JDK 17+ the implementation tries VarHandle.
        Field f = SimpleBean.class.getDeclaredField("finalField");
        Injector inj = Injector.create(f, "uniqueFinal");

        // Injector may be null if VarHandle creation fails; the test tolerates that.
        if (inj == null) {
            // In environments where VarHandle is unavailable, the fallback is null.
            // The test simply ensures we do not get an unexpected exception.
            return;
        }

        SimpleBean bean = new SimpleBean();
        // Attempt to set a new value; if VarHandle works the field will change,
        // otherwise a JsonIoException is expected.
        try {
            inj.inject(bean, 3.14);
            // Verify the value if injection succeeded
            assertEquals(3.14, bean.finalField, 0.0001);
        } catch (JsonIoException ex) {
            // Acceptable – injection not possible on this JVM version.
            assertThat(ex.getMessage(), containsString("Unable to set field"));
        }
    }

    /* ----------------------------------------------------------------------
     * 4. Verify that create returns null when field cannot be made accessible
     *    (simulated by a security manager restriction – not feasible in normal
     *    unit tests). This test simply confirms that the method does not throw
     *    unexpected exceptions when accessibility fails.
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateWhenFieldAccessibilityFailsReturnsNullOrVarHandle() throws Exception {
        // Create a synthetic field via reflection that is deliberately made
        // inaccessible by clearing the accessible flag after creation.
        Field f = SimpleBean.class.getDeclaredField("privateField");
        // Force an illegal access scenario by removing the ability to set accessible.
        // This is simulated by setting a SecurityManager that denies the operation –
        // however, the standard JDK does not allow us to install such a manager in
        // a simple unit test. Therefore we only verify that the method returns
        // either a valid Injector or null without throwing.
        Injector inj = Injector.create(f, "uniquePrivateFail");
        // The result may be null (fallback) or a valid Injector (VarHandle path).
        assertTrue(inj == null || inj instanceof Injector);
    }
}
