package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IsMethodAccessorFactory_createIsName_2_SDTest {

    @Test
    public void testCreateIsName() {
        // typical lower‑case field name
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("active"));

        // field name already starts with an upper‑case letter – the method should not duplicate the capitalisation
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("Active"));

        // empty field name – the current implementation throws an exception, so we verify that behaviour
        assertThrows(StringIndexOutOfBoundsException.class,
                () -> IsMethodAccessorFactory.createIsName(""));

        // field name that begins with a non‑letter (e.g., an underscore) – the prefix is still added unchanged
        assertEquals("is_Value", IsMethodAccessorFactory.createIsName("_value"));

        // verify the result using a Hamcrest matcher as an additional style check
        assertThat(IsMethodAccessorFactory.createIsName("enabled"), equalTo("isEnabled"));
    }
}
