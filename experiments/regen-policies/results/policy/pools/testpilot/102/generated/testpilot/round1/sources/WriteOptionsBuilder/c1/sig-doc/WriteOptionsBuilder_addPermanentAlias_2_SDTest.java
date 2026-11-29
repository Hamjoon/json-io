package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonWriter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.assertTrue;

/**
 * Tests that {@link WriteOptionsBuilder#addPermanentAlias(Class, String)} registers a permanent alias that is
 * automatically applied to all subsequently created {@link WriteOptionsBuilder} instances (and thus to the default
 * serialization process).
 */
public class WriteOptionsBuilder_addPermanentAlias_2_SDTest {

    @Test
    public void testAddPermanentAlias() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – a simple bean that will be serialized
        // -----------------------------------------------------------------
        class TestBean {
            public int value = 42;
        }

        // Register a permanent alias for the bean class
        WriteOptionsBuilder.addPermanentAlias(TestBean.class, "TB");

        // -----------------------------------------------------------------
        // Act – serialize an instance using the default JsonWriter (which
        // internally creates a WriteOptionsBuilder that should contain the
        // permanent alias)
        // -----------------------------------------------------------------
        String json = JsonWriter.objectToJson(new TestBean());

        // -----------------------------------------------------------------
        // Assert – the JSON must contain the type hint with the alias
        // -----------------------------------------------------------------
        assertTrue("JSON should contain the permanent alias \"TB\" as the @type value",
                json.contains("\"@type\":\"TB\""));

        // -----------------------------------------------------------------
        // Cleanup – remove the permanent alias so it does not affect other tests
        // -----------------------------------------------------------------
        // The permanent aliases are stored in a private static Map<Class<?>,String>
        // called 'permanentAliases' inside WriteOptionsBuilder.
        Field field = WriteOptionsBuilder.class.getDeclaredField("permanentAliases");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, String> map = (Map<Class<?>, String>) field.get(null);
        map.clear();
    }
}
