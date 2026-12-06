package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.util.Convert;
import com.cedarsoftware.util.ClassPair;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_15_STest {

    @Test
    public void testAddConverterOverride() {
        // Arrange – create a builder and a simple conversion function
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        Convert<String, Integer> conversion = new Convert<String, Integer>() {
            @Override
            public Integer convert(String source) {
                // simple conversion: parse the string as an integer
                return Integer.valueOf(source);
            }
        };

        // Act – add the converter override and build the options
        builder.addConverterOverride(String.class, Integer.class, conversion);
        ReadOptions options = builder.build();

        // Assert – the internal map of overrides contains the expected entry
        Map<ClassPair, Convert<?, ?>> overrides = options.getConverterOverrides();
        assertNotNull("Converter overrides map should not be null", overrides);

        ClassPair expectedKey = new ClassPair(String.class, Integer.class);
        assertTrue("Overrides should contain the key for String->Integer conversion",
                overrides.containsKey(expectedKey));

        // The stored conversion function should be the same instance we supplied
        assertSame("Stored conversion function should be the one that was added",
                conversion, overrides.get(expectedKey));
    }
}
