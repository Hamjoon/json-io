package com.cedarsoftware.io;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Locale;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_setCharset_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination
        builder = new ReadOptionsBuilder();
    }

    /**
     * Supplies test data for {@link #testSetCharsetUpdatesConverterOptions}.
     *
     * Each {@link Arguments} consists of:
     * <ol>
     *   <li>description</li>
     *   <li>charset to set (may be {@code null})</li>
     *   <li>expected charset after {@code build()}</li>
     * </ol>
     */
    private static Stream<Arguments> charsetProvider() {
        return Stream.of(Arguments.of("Standard UTF‑8", StandardCharsets.UTF_8, StandardCharsets.UTF_8), Arguments.of("Standard ISO‑8859‑1", StandardCharsets.ISO_8859_1, StandardCharsets.ISO_8859_1), Arguments.of("Null charset clears value", null, null), Arguments.of("Non‑standard UTF‑16", Charset.forName("UTF-16"), Charset.forName("UTF-16")), Arguments.of("US‑ASCII after locale change", StandardCharsets.US_ASCII, StandardCharsets.US_ASCII));
    }

//     @Test
//     void testSetCharsetUpdatesConverterOptions() {
//         // Act: set the charset (if non‑null) and build the options.
//         ReadOptionsBuilder intermediate = (charsetToSet == null) ? builder.setCharset(null) : builder.setCharset(charsetToSet);
//         ReadOptions options = intermediate.build();
//         // Assert: the built options expose the expected charset.
//         assertNotNull(options, "Built ReadOptions should not be null");
//         assertEquals(expectedCharset, options.getConverterOptions().getCharset(), "Charset stored in ConverterOptions does not match expectation");
//     }

    @Test
    void testSetCharsetReturnsBuilderForChaining() {
        Charset charset = StandardCharsets.UTF_16;
        // Act
        ReadOptionsBuilder returned = builder.setCharset(charset);
        // Assert
        assertSame(builder, returned, "setCharset should return the same builder instance for chaining");
    }

    @Test
    void testSetCharsetWithNullClearsCharset() {
        // Arrange: start with a non‑default charset
        builder.setCharset(StandardCharsets.ISO_8859_1);
        // Act: set to null
        ReadOptions options = builder.setCharset(null).build();
        // Assert: the charset in the built options should be null
        assertNull(options.getConverterOptions().getCharset(), "Setting charset to null should result in a null charset in the built options");
    }

    @Test
    void testMultipleSetCharsetCalls_LastOneWins() {
        // Arrange: first set UTF‑8, then ISO‑8859‑1.
        builder.setCharset(StandardCharsets.UTF_8);
        // Act: overwrite with a different charset.
        ReadOptions options = builder.setCharset(StandardCharsets.ISO_8859_1).build();
        // Assert
        assertEquals(StandardCharsets.ISO_8859_1, options.getConverterOptions().getCharset(), "The last setCharset call should determine the stored charset");
    }

    @Test
    void testNullThenNonNullCharset_LastOneWins() {
        // Act: null followed by a concrete charset.
        Charset iso8859_2 = Charset.forName("ISO-8859-2");
        ReadOptions options = builder.setCharset(null).setCharset(iso8859_2).build();
        // Assert
        assertEquals(iso8859_2, options.getConverterOptions().getCharset(), "A non‑null charset set after a null should overwrite the null value");
    }

    @Test
    void testSettingSameCharsetTwice_IsIdempotent() {
        // Act: set UTF‑8 twice.
        ReadOptions options = builder.setCharset(StandardCharsets.UTF_8).setCharset(StandardCharsets.UTF_8).build();
        // Assert
        assertEquals(StandardCharsets.UTF_8, options.getConverterOptions().getCharset(), "Setting the same charset twice should leave the value unchanged");
    }

    @Test
    void testSetLocaleBeforeSetCharset_ChainWorksCorrectly() {
        // Act: set a locale first, then charset.
        ReadOptions options = builder.setLocale(Locale.GERMANY).setCharset(StandardCharsets.US_ASCII).build();
        // Assert
        assertEquals(StandardCharsets.US_ASCII, options.getConverterOptions().getCharset(), "Charset should be correctly stored even when another builder method precedes it");
        // Verify that the locale was also stored (extra confidence, not required by the original spec).
        assertEquals(Locale.GERMANY, options.getConverterOptions().getLocale(), "Locale should be stored correctly when set before charset");
    }
}