package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateFormat_41_SBTest {

    @Test
    public void testIsoDateFormat() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.isoDateFormat();

        // Use the json‑io reflection utilities to read the private field that stores the format
        AccessorFactory factory = AccessorFactory.getInstance();
        Accessor dateFormatAccessor = factory.createFieldAccessor(
                WriteOptionsBuilder.class,
                "dateTimeFormat",   // the internal field name used by WriteOptionsBuilder
                true);              // force access to private fields

        Object actualFormat = dateFormatAccessor.getValue(builder);

        // Assert: the builder should now hold the ISO date format constant
        assertNotNull("The dateTimeFormat field should not be null after isoDateFormat()", actualFormat);
        assertEquals("isoDateFormat() must set the dateTimeFormat to ISO_DATE_FORMAT",
                WriteOptionsBuilder.ISO_DATE_FORMAT,
                actualFormat);
    }
}
