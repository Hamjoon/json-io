package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.time.ZoneId;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.time.ZoneOffset;
import java.util.Locale;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_setZoneId_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance.
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        builder = null;
    }

    @Test
    void setZoneIdShouldReturnSameBuilderInstance() {
        ZoneId zone = ZoneId.of("America/New_York");
        ReadOptionsBuilder returned = builder.setZoneId(zone);
        assertSame(builder, returned, "setZoneId should return the same builder for chaining");
    }

    @Test
    void setZoneIdShouldStoreProvidedZoneId() {
        ZoneId expected = ZoneId.of("UTC");
        builder.setZoneId(expected);
        ReadOptions built = builder.build();
        // The built ReadOptions exposes its ConverterOptions, which holds the ZoneId.
        ZoneId actual = built.getConverterOptions().getZoneId();
        assertEquals(expected, actual, "The ZoneId set via setZoneId should be reflected in the built options");
    }

    @Test
    void setZoneIdWithNullShouldResultInNullZoneIdInBuiltOptions() {
        builder.setZoneId(null);
        ReadOptions built = builder.build();
        ZoneId actual = built.getConverterOptions().getZoneId();
        assertNull(actual, "When null is passed to setZoneId, the built options should contain a null ZoneId");
    }

    @Test
    void setZoneIdShouldOverrideEarlierValue() {
        builder.setZoneId(ZoneId.of("Asia/Tokyo"));
        builder.setZoneId(ZoneId.of("America/Los_Angeles"));
        ReadOptions built = builder.build();
        assertEquals(ZoneId.of("America/Los_Angeles"), built.getConverterOptions().getZoneId(), "The last setZoneId call should win and overwrite the earlier value");
    }

    @Test
    void nullThenNonNullOverrideShouldStoreLastNonNullValue() {
        builder.setZoneId(null);
        builder.setZoneId(ZoneId.of("America/Chicago"));
        ReadOptions built = builder.build();
        assertEquals(ZoneId.of("America/Chicago"), built.getConverterOptions().getZoneId(), "A null followed by a valid ZoneId should result in the valid value being stored");
    }

    @Test
    void setZoneIdShouldAcceptZoneOffset() {
        ZoneOffset offset = ZoneOffset.ofHours(3);
        builder.setZoneId(offset);
        ReadOptions built = builder.build();
        assertEquals(offset, built.getConverterOptions().getZoneId(), "A ZoneOffset should be stored and retrieved correctly");
    }

    @Test
    void setZoneIdAfterSettingLocaleShouldNotAffectLocale() {
        builder.setLocale(Locale.FRANCE);
        builder.setZoneId(ZoneId.of("Europe/Paris"));
        ReadOptions built = builder.build();
        assertEquals(Locale.FRANCE, built.getConverterOptions().getLocale(), "Locale should remain unchanged after calling setZoneId");
        assertEquals(ZoneId.of("Europe/Paris"), built.getConverterOptions().getZoneId(), "ZoneId should be stored correctly after setting another option");
    }

    @Test
    void builtReadOptionsShouldBeImmutableAfterSubsequentBuilderChanges() {
        // First configuration
        builder.setZoneId(ZoneId.of("Europe/London"));
        ReadOptions ro1 = builder.build();
        // Change builder after first build
        builder.setZoneId(ZoneId.of("Asia/Kolkata"));
        ReadOptions ro2 = builder.build();
        assertAll(() -> assertEquals(ZoneId.of("Europe/London"), ro1.getConverterOptions().getZoneId(), "First built ReadOptions should retain its original ZoneId"), () -> assertEquals(ZoneId.of("Asia/Kolkata"), ro2.getConverterOptions().getZoneId(), "Second built ReadOptions should reflect the updated ZoneId"));
    }

    @Test
    void setZoneIdWithSystemDefaultShouldStoreSystemDefault() {
        ZoneId systemDefault = ZoneId.systemDefault();
        builder.setZoneId(systemDefault);
        ReadOptions built = builder.build();
        assertEquals(systemDefault, built.getConverterOptions().getZoneId(), "Explicitly setting the system default ZoneId should be stored unchanged");
    }

    @ParameterizedTest(name = "setZoneId should store {0}")
    @CsvSource({ "America/New_York", "UTC", "Europe/Paris", "Asia/Tokyo" })
    void setZoneIdShouldStoreVariousValidZones(String zoneIdStr) {
        ZoneId zone = ZoneId.of(zoneIdStr);
        builder.setZoneId(zone);
        ReadOptions built = builder.build();
        assertEquals(zone, built.getConverterOptions().getZoneId(), "ZoneId " + zoneIdStr + " should be stored correctly");
    }
}