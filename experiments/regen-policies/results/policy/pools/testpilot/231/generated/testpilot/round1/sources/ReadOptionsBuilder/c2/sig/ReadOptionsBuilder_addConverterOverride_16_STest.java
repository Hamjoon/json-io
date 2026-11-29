package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.Convert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_16_STest {

    @Test
    public void testAddConverterOverride() throws Exception {
        // Arrange – create a builder and a simple conversion function
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Convert<String, Integer> conversion = (source, options) -> Integer.valueOf(source);

        // Act – add the converter override
        builder.addConverterOverride(String.class, Integer.class, conversion);

        // Assert – the internal map of overrides contains the expected entry
        Field overridesField = ReadOptionsBuilder.class.getDeclaredField("converterOverrides");
        overridesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> overrides = (Map<Object, Object>) overridesField.get(builder);

        assertEquals("There should be exactly one converter override registered", 1, overrides.size());
        assertTrue("The stored conversion function should be the one we supplied",
                overrides.containsValue(conversion));

        // Verify that the key correctly records the source and target classes
        Object key = overrides.keySet().iterator().next();
        Method getSource = key.getClass().getMethod("getSource");
        Method getTarget = key.getClass().getMethod("getTarget");

        assertEquals("Key source class should be String", String.class, getSource.invoke(key));
        assertEquals("Key target class should be Integer", Integer.class, getTarget.invoke(key));
    }
}
