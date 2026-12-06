package com.cedarsoftware.io.writers;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneId;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.ZoneOffset;
import java.time.zone.ZoneRules;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ZoneIdWriter_extractString_Test {

    /**
     * Instance under test – created once per test method.
     */
    private ZoneIdWriter writer;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh writer for each test to avoid state leakage.
        writer = new ZoneIdWriter();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        writer = null;
    }

    /**
     * Provides a stream of valid {@link ZoneId} (or subclass) instances together
     * with the expected identifier string.
     */
    private static Stream<Arguments> validExtractionProvider() {
        return Stream.of(// Simple built‑in ZoneIds
        Arguments.of(ZoneId.of("UTC"), "UTC"), Arguments.of(ZoneId.of("America/New_York"), "America/New_York"), Arguments.of(ZoneId.of("GMT"), "GMT"), Arguments.of(ZoneId.of("GMT+02:00"), "GMT+02:00"), Arguments.of(ZoneId.of("UTC+01:00"), "UTC+01:00"), Arguments.of(ZoneId.of("+02:00"), "+02:00"), // ZoneOffset is a subclass of ZoneId
        Arguments.of(ZoneOffset.ofHours(5), "+05:00"), Arguments.of(ZoneOffset.ofHoursMinutes(-3, -30), "-03:30"), // Mocked ZoneId returning a custom identifier
        Arguments.of(createAnonymousZoneId("CUSTOM"), "CUSTOM"), Arguments.of(createAnonymousZoneId("CUSTOM_ID"), "CUSTOM_ID"));
    }

    /**
     * Provides a stream of inputs that should cause the method to throw a
     * specific exception.
     */
    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(// Null argument → NPE
        Arguments.of(null, NullPointerException.class), // Wrong type (String) → CCE
        Arguments.of("not a ZoneId", ClassCastException.class), // Mocked ZoneId whose getId() throws an unchecked exception
        Arguments.of(createThrowingZoneId(), IllegalStateException.class));
    }

    /**
     * Creates an anonymous {@link ZoneId} subclass that returns the supplied
     * identifier from {@code getId()} and delegates {@code getRules()} to a
     * known concrete ZoneId (UTC). This satisfies the abstract contract of
     * {@link ZoneId}.
     *
     * @param id the identifier to be returned by {@code getId()}
     * @return a concrete {@link ZoneId} instance
     */
    private static ZoneId createAnonymousZoneId(String id) {
        ZoneId mock = mock(ZoneId.class);
        when(mock.getId()).thenReturn(id);
        when(mock.getRules()).thenReturn(ZoneId.of("UTC").getRules());
        return mock;
    }

    /**
     * Creates an anonymous {@link ZoneId} subclass whose {@code getId()}
     * deliberately throws an {@link IllegalStateException}. This is used to
     * verify that {@code extractString} does not swallow runtime exceptions
     * coming from the ZoneId implementation.
     *
     * @return a {@link ZoneId} that throws when {@code getId()} is invoked
     */
    private static ZoneId createThrowingZoneId() {
        ZoneId mock = mock(ZoneId.class);
        when(mock.getId()).thenThrow(new IllegalStateException("boom"));
        when(mock.getRules()).thenReturn(ZoneId.of("UTC").getRules());
        return mock;
    }

    @Test
    void extractString_returnsZoneIdIdentifier() {
        // given
        ZoneId zone = ZoneId.of("America/New_York");
        // when
        String result = writer.extractString(zone);
        // then
        assertEquals("America/New_York", result, "extractString should return the ZoneId's identifier");
    }

    @Test
    void extractString_nullArgument_throwsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> writer.extractString(nullObj), "extractString should throw NPE when argument is null");
    }

    @Test
    void extractString_wrongType_throwsClassCastException() {
        // given
        Object notAZoneId = "just a string";
        // when / then
        assertThrows(ClassCastException.class, () -> writer.extractString(notAZoneId), "extractString should throw CCE when argument is not a ZoneId");
    }

    @ParameterizedTest(name = "[{index}] extractString({0}) → \"{1}\"")
    @MethodSource("validExtractionProvider")
    void extractString_validZoneId_returnsId(ZoneId input, String expected) {
        // when
        String result = writer.extractString(input);
        // then
        assertEquals(expected, result, () -> "Expected identifier \"" + expected + "\" but got \"" + result + "\"");
    }

    @ParameterizedTest(name = "[{index}] extractString({0}) throws {1}")
    @MethodSource("exceptionProvider")
    void extractString_invalidInput_throwsExpectedException(Object input, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> writer.extractString(input));
    }
}
