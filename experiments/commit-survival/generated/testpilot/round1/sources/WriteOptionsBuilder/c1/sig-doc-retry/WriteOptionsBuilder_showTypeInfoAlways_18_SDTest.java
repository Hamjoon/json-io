package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoAlways_18_SDTest {

    @Test
    public void testShowTypeInfoAlways() throws Exception {
        // Build WriteOptions with the showTypeInfoAlways() flag enabled
        WriteOptions options = new WriteOptionsBuilder()
                .showTypeInfoAlways()
                .build();

        // The WriteOptions class stores the setting in a field named "typeInfo"
        // (the field is of an enum type, but the enum is not publicly visible).
        Field typeInfoField = WriteOptions.class.getDeclaredField("typeInfo");
        typeInfoField.setAccessible(true);
        Object actual = typeInfoField.get(options);

        // Verify that the enum value's name is "ALWAYS"
        assertTrue("typeInfo should be an enum instance", actual instanceof Enum);
        assertEquals("ALWAYS", ((Enum<?>) actual).name());
    }
}
