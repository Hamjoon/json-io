package com.cedarsoftware.io;

import com.cedarsoftware.util.io.Convert;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_16_STest {

    @Test
    public void testAddConverterOverride() throws Exception {
        // Arrange – create a builder and a simple Convert implementation
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Convert<Object> convert = new Convert<Object>() {
            @Override
            public Object convert(Object o) {
                return "converted";
            }
        };

        // Act – add a converter override and capture the returned builder
        ReadOptionsBuilder returned = builder.addConverterOverride(Integer.class, String.class, convert);

        // Assert – the method should be fluent (return the same builder)
        assertSame("addConverterOverride should return the same builder instance", builder, returned);

        // Use reflection to locate the internal map that stores the overrides
        Field mapField = null;
        for (Field f : builder.getClass().getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal Map field that holds converter overrides", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> converterMap = (Map<Object, Object>) mapField.get(builder);

        // The map should now contain exactly one entry
        assertEquals("Converter map should contain exactly one entry after addConverterOverride", 1, converterMap.size());

        // Verify that the stored value is the same Convert instance we supplied
        boolean found = false;
        for (Object value : converterMap.values()) {
            if (value == convert) {
                found = true;
                break;
            }
        }
        assertTrue("The supplied Convert instance should be stored in the converter map", found);
    }
}
