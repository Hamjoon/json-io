package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.Convert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_16_SDTest {

    @Test
    public void testAddConverterOverride() throws Exception {
        // Arrange – create a builder and a simple conversion function
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Convert<String> conversion = (source, options) -> Integer.valueOf(source);

        // Act – add the converter override
        ReadOptionsBuilder returned = builder.addConverterOverride(String.class, Integer.class, conversion);

        // Assert – the method returns the same builder (fluent API)
        assertSame("addConverterOverride should return the same builder instance", builder, returned);

        // Find the internal map that stores converter overrides (field name is not part of the public API)
        Field mapField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the internal Map that holds converter overrides", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Object, Object> converterMap = (Map<Object, Object>) mapField.get(builder);
        assertNotNull("Converter map should not be null after adding an override", converterMap);
        assertEquals("Converter map should contain exactly one entry", 1, converterMap.size());

        // Verify that the stored conversion function is the same instance we supplied
        Object storedConversion = converterMap.values().iterator().next();
        assertSame("Stored conversion function should be the same instance that was added", conversion, storedConversion);
    }
}
