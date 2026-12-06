package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_unknownTypeClass_31_SDTest {

    @Test
    public void testUnknownTypeClass() throws Exception {
        // Arrange – create a builder and specify the class to use for unknown types
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> expected = LinkedHashMap.class;
        builder.unknownTypeClass(expected);

        // Act – build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert – the private field that stores the unknown‑type class must contain the value we set
        Field field = options.getClass().getDeclaredField("unknownTypeClass");
        field.setAccessible(true);
        Object actual = field.get(options);

        assertSame("unknownTypeClass should be stored exactly as the class supplied",
                expected, actual);
    }
}
