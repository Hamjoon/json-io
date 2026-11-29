package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.Convert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_16_STest {

    // Simple source class for the conversion test
    public static class SourceDummy {
        public final String value;

        public SourceDummy(String value) {
            this.value = value;
        }
    }

    // Simple target class that the source will be converted into
    public static class TargetDummy {
        public final String value;

        public TargetDummy(String value) {
            this.value = value;
        }
    }

    @Test
    public void testAddConverterOverride() throws Exception {
        // Arrange – create a conversion function that turns a SourceDummy into a TargetDummy
        Convert<SourceDummy> converter = new Convert<SourceDummy>() {
            @Override
            public Object convert(Object src) {
                SourceDummy s = (SourceDummy) src;
                return new TargetDummy(s.value);
            }
        };

        // Act – add the converter override to a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addConverterOverride(SourceDummy.class, TargetDummy.class, converter);

        // Use reflection to obtain the internal map that stores converter overrides
        Field overridesField = ReadOptionsBuilder.class.getDeclaredField("converterOverrides");
        overridesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?, ?> overridesMap = (Map<?, ?>) overridesField.get(builder);

        // Assert – the map should contain exactly one entry and the stored converter should be the one we added
        assertNotNull("Converter overrides map should not be null", overridesMap);
        assertEquals("There should be exactly one converter override registered", 1, overridesMap.size());
        assertTrue("The registered converter should be the one we supplied",
                overridesMap.containsValue(converter));
    }
}
