package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.Writers;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ZoneIdWriterTest {

    /** The class under test – a concrete implementation of PrimitiveUtf8StringWriter. */
    private final ZoneIdWriter writer = new ZoneIdWriter();

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    /** 
     * Typical usage: a standard IANA region ID. 
     * The writer should return the exact ID string supplied by ZoneId#getId().
     */
    @Test
    public void extractString_returnsId_forIanaRegion() {
        ZoneId z = ZoneId.of("America/New_York");
        String result = writer.extractString(z);
        assertThat(result, is("America/New_York"));
    }

    /** 
     * Edge case: the UTC constant. 
     * ZoneId.of("UTC") is a ZoneOffset with id “Z”. The writer must return that literal.
     */
    @Test
    public void extractString_returnsId_forUtc() {
        ZoneId utc = ZoneId.of("UTC");
        String result = writer.extractString(utc);
        assertThat(result, is("Z"));
    }

    /** 
     * Edge case: a fixed offset ZoneId (sub‑class of ZoneId). 
     * Verify that the writer correctly handles ZoneOffset instances.
     */
    @Test
    public void extractString_returnsId_forZoneOffset() {
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(5, 30); // +05:30
        String result = writer.extractString(offset);
        assertThat(result, is("+05:30"));
    }

    /** 
     * Null handling: passing a null reference should result in a NullPointerException 
     * because the implementation casts the argument to ZoneId and then dereferences it.
     */
    @Test
    public void extractString_throwsNPE_whenArgumentIsNull() {
        thrown.expect(NullPointerException.class);
        writer.extractString(null);
    }

    /** 
     * Wrong type handling: the method signature accepts Object, but the implementation
     * assumes the argument is a ZoneId. Supplying an incompatible type should also
     * result in a ClassCastException.
     */
    @Test
    public void extractString_throwsClassCastException_whenArgumentIsNotZoneId() {
        thrown.expect(ClassCastException.class);
        writer.extractString("I am not a ZoneId");
    }
}
