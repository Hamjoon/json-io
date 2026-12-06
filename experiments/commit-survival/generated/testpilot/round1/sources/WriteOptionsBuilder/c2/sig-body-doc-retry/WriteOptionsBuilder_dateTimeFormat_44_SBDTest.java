package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_dateTimeFormat_44_SBDTest {

    @Test
    public void testDateTimeFormat() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – set a custom date‑time format
        String fmt = "yyyy/MM/dd HH:mm:ss";
        builder.dateTimeFormat(fmt);

        /* -----------------------------------------------------------------
         * In json‑io the custom writer for Date is not stored in a generic
         * Map but inside an inner static class called WriteOptionsBuilder.Writers.
         * This class holds a field of type DateWriter (also an inner class) that
         * contains the format string we supplied.
         *
         * The test therefore has to locate the Writers instance, then the
         * DateWriter field, and finally the private "format" field inside it.
         * ----------------------------------------------------------------- */

        // 1️⃣ Locate the Writers field inside WriteOptionsBuilder
        Field writersField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            // The inner class is named "Writers"
            if (f.getType().getSimpleName().equals("Writers")) {
                writersField = f;
                break;
            }
        }
        assertNotNull("Could not locate the Writers field inside WriteOptionsBuilder", writersField);
        writersField.setAccessible(true);
        Object writersInstance = writersField.get(builder);
        assertNotNull("Writers instance should not be null", writersInstance);

        // 2️⃣ Inside Writers, locate the DateWriter field
        Field dateWriterField = null;
        for (Field f : writersInstance.getClass().getDeclaredFields()) {
            if (f.getType().getSimpleName().equals("DateWriter")) {
                dateWriterField = f;
                break;
            }
        }
        assertNotNull("Writers should contain a field of type DateWriter", dateWriterField);
        dateWriterField.setAccessible(true);
        Object dateWriter = dateWriterField.get(writersInstance);
        assertNotNull("DateWriter instance must not be null", dateWriter);

        // 3️⃣ Verify the class name of the writer (sanity check)
        assertEquals("DateWriter", dateWriter.getClass().getSimpleName());

        // 4️⃣ Verify that the writer stores the format we supplied.
        //    The DateWriter holds a private field called "format" (String).
        Field fmtField = null;
        for (Field f : dateWriter.getClass().getDeclaredFields()) {
            if (f.getType() == String.class && "format".equals(f.getName())) {
                fmtField = f;
                break;
            }
        }
        assertNotNull("DateWriter should have a 'format' field", fmtField);
        fmtField.setAccessible(true);
        String storedFormat = (String) fmtField.get(dateWriter);
        assertEquals("The stored format must match the one supplied to dateTimeFormat()", fmt, storedFormat);
    }
}
