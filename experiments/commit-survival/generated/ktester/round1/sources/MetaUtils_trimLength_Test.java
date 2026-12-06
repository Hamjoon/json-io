package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MetaUtils_trimLength_Test{

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources required for trimLength
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test initialization required
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required
    }

    @Test
    void trimLength_nullString_returnsZero() {
        // GIVEN
        String input = null;

        // WHEN
        int result = MetaUtils.trimLength(input);

        // THEN
        assertEquals(0, result, "trimLength should return 0 for null input");
    }

    @Test
    void trimLength_emptyString_returnsZero() {
        // GIVEN
        String input = "";

        // WHEN
        int result = MetaUtils.trimLength(input);

        // THEN
        assertEquals(0, result, "trimLength should return 0 for empty string");
    }

    @Test
    void trimLength_whitespaceOnly_returnsZero() {
        // GIVEN
        String input = "   \t\n  ";

        // WHEN
        int result = MetaUtils.trimLength(input);

        // THEN
        assertEquals(0, result, "trimLength should return 0 for a string that becomes empty after trim");
    }

    @Test
    void trimLength_regularString_returnsTrimmedLength() {
        // GIVEN
        String input = "  hello world  ";

        // WHEN
        int result = MetaUtils.trimLength(input);

        // THEN
        assertEquals(11, result, "trimLength should return the length of the trimmed string");
    }

    @Test
    void trimLength_stringWithNoLeadingOrTrailingSpaces_returnsOriginalLength() {
        // GIVEN
        String input = "Java";

        // WHEN
        int result = MetaUtils.trimLength(input);

        // THEN
        assertEquals(4, result, "trimLength should return the original length when no trimming is needed");
    }
}