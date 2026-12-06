package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.Writers;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.StringWriter;
import java.time.ZoneId;

import static org.junit.Assert.*;

public class ZoneIdWriterTest {

    private final ZoneIdWriter writer = new ZoneIdWriter();

    @Test
    public void extractString_returnsId_forStandardRegion() {
        ZoneId zone = ZoneId.of("America/New_York");
        String id = writer.extractString(zone);
        assertEquals("America/New_York", id);
    }

    @Test
    public void extractString_returnsId_forUtc() {
        ZoneId zone = ZoneId.of("UTC");
        String id = writer.extractString(zone);
        assertEquals("UTC", id);
    }

    @Test
    public void extractString_returnsId_forOffsetZone() {
        ZoneId zone = ZoneId.of("+02:00");
        String id = writer.extractString(zone);
        assertEquals("+02:00", id);
    }

    @Test
    public void extractString_returnsId_forShortId() {
        ZoneId zone = ZoneId.of("Z"); // equivalent to UTC
        String id = writer.extractString(zone);
        assertEquals("Z", id);
    }

    @Test(expected = NullPointerException.class)
    public void extractString_throwsNPE_whenNull() {
        writer.extractString(null);
    }

    @Test(expected = ClassCastException.class)
    public void extractString_throwsClassCastException_whenNotZoneId() {
        writer.extractString("not a ZoneId");
    }

    @Test
    public void writePrimitiveForm_writesCorrectString() throws IOException {
        ZoneId zone = ZoneId.of("Europe/Paris");
        StringWriter out = new StringWriter();

        // WriterContext is part of the library; we mock it because its behaviour is not relevant for this test.
        WriterContext ctx = Mockito.mock(WriterContext.class);

        // The inherited method should write the same string that extractString returns.
        writer.writePrimitiveForm(zone, out, ctx);

        assertEquals(writer.extractString(zone), out.toString());
    }
}
