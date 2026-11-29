package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#createFieldAccessor(Field, String)}.
 */
public class Accessor_createFieldAccessor_1_STest {

    /** Simple bean used for reflection tests. */
    private static class TestBean {
        private int secret = 42;
    }

    @Test
    public void testCreateFieldAccessor() throws Exception {
        // Arrange – obtain the private field and create an accessor for it
        Field field = TestBean.class.getDeclaredField("secret");
        Accessor accessor = Accessor.createFieldAccessor(field, "TestBean.secret");

        // Verify that the accessor is not null
        assertNotNull("Accessor should be created", accessor);

        // Act – read the initial value via the accessor
        TestBean bean = new TestBean();
        Object initial = accessor.getValue(bean);

        // Assert – the initial value matches the field's default
        assertEquals("Initial value read via accessor must match field value",
                     42, ((Number) initial).intValue());

        // Act – change the value via the accessor
        accessor.setValue(bean, 99);

        // Assert – the underlying field has been updated
        Object updated = accessor.getValue(bean);
        assertEquals("Updated value read via accessor must reflect the set operation",
                     99, ((Number) updated).intValue());

        // Direct reflection check (optional, confirms that the accessor really touched the field)
        field.setAccessible(true);
        assertEquals("Direct field access must see the same updated value",
                     99, field.getInt(bean));
    }
}
