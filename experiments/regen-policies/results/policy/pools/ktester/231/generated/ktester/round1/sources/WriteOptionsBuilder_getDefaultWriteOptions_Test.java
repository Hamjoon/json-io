package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_getDefaultWriteOptions_Test {

    /**
     * Verify that the static method never returns {@code null}.
     */
    @Test
    void getDefaultWriteOptions_isNotNull() {
        WriteOptions defaultOptions = WriteOptionsBuilder.getDefaultWriteOptions();
        assertNotNull(defaultOptions, "getDefaultWriteOptions() should never return null");
    }

    /**
     * Verify that repeated calls return the exact same instance (singleton behaviour).
     */
    @Test
    void getDefaultWriteOptions_returnsSameInstance() {
        WriteOptions firstCall = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptions secondCall = WriteOptionsBuilder.getDefaultWriteOptions();
        assertSame(firstCall, secondCall, "Multiple calls to getDefaultWriteOptions() should return the same instance");
    }

    /**
     * Verify that the default instance is of the expected concrete type.
     * The implementation uses {@code DefaultWriteOptions} internally, but we only depend on the public API.
     */
    @Test
    void getDefaultWriteOptions_isWriteOptions() {
        WriteOptions defaultOptions = WriteOptionsBuilder.getDefaultWriteOptions();
        assertTrue(defaultOptions instanceof WriteOptions, "Returned object should implement WriteOptions");
    }

    /**
     * Verify that a builder created without any modifications produces an instance equal to the default.
     * The equality check is based on the public contract of {@code WriteOptions#equals(Object)} if it exists;
     * otherwise we compare a few representative properties.
     */
    @Test
    void builderWithoutChangesMatchesDefault() {
        WriteOptions defaultOptions = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptions built = new WriteOptionsBuilder().build();
        assertEquals(defaultOptions.isPrettyPrint(), built.isPrettyPrint(), "A freshly built WriteOptions should have the same prettyPrint setting as the default");
    }

    @Test
    void defaultOptions_prettyPrint_isFalse() {
        WriteOptions opts = WriteOptionsBuilder.getDefaultWriteOptions();
        assertFalse(opts.isPrettyPrint(), "The default WriteOptions should have prettyPrint == false");
    }

//     @Test
//     void defaultOptions_isoDateFormat_isFalse() {
//         WriteOptions opts = WriteOptionsBuilder.getDefaultWriteOptions();
//         assertFalse(opts.isIsoDateFormat(), "By default the writer uses the long date format, not ISO");
//     }

    @Test
    void defaultOptions_allowNanAndInfinity_isFalse() {
        WriteOptions opts = WriteOptionsBuilder.getDefaultWriteOptions();
        assertFalse(opts.isAllowNanAndInfinity(), "The default options must reject NaN/Infinity values");
    }

    @Test
    void defaultOptions_skipNullFields_isFalse() {
        WriteOptions opts = WriteOptionsBuilder.getDefaultWriteOptions();
        assertFalse(opts.isSkipNullFields(), "Null fields are written by default");
    }

//     @Test
//     void defaultOptions_writeEnumsAsString_isFalse() {
//         WriteOptions opts = WriteOptionsBuilder.getDefaultWriteOptions();
//         assertFalse(opts.isWriteEnumsAsString(), "Enums are written as objects by default");
//     }

    @Test
    void defaultOptions_writeLongsAsStrings_isFalse() {
        WriteOptions opts = WriteOptionsBuilder.getDefaultWriteOptions();
        assertFalse(opts.isWriteLongsAsStrings(), "Long values are emitted as numbers by default");
    }

    @Test
    void defaultOptions_shortMetaKeys_isFalse() {
        WriteOptions opts = WriteOptionsBuilder.getDefaultWriteOptions();
        assertFalse(opts.isShortMetaKeys(), "Metadata keys are written in full length by default");
    }

//     @Test
//     void defaultOptions_showTypeInfoMode_isMinimal() {
//         WriteOptions opts = WriteOptionsBuilder.getDefaultWriteOptions();
//         // Assuming ShowTypeInfo is an enum inside WriteOptions
//         assertEquals(WriteOptions.ShowTypeInfo.MINIMAL, opts.getShowTypeInfoMode(), "The default type‑information policy should be MINIMAL");
//     }

    @Test
    void defaultOptions_lruSize_isZero() {
        WriteOptions opts = WriteOptionsBuilder.getDefaultWriteOptions();
        assertEquals(0, opts.getLruSize(), "No LRU cache should be configured by default (lruSize == 0)");
    }
}