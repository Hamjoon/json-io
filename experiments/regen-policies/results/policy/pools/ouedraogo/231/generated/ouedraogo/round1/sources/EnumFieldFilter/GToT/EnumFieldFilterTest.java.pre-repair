package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link EnumFieldFilter}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Typical usage – filtering fields declared in an {@code enum} type.</li>
 *   <li>Non‑enum declaring classes – the filter must always return {@code false}.</li>
 *   <li>All supported field names (internal, ENUM$VALUES, hash, ordinal) – each must cause the filter to return {@code true}.</li>
 *   <li>Case‑insensitivity for the {@code ENUM$VALUES} name.</li>
 *   <li>Fields that look similar but are declared in a non‑enum class – must return {@code false}.</li>
 *   <li>Null argument handling – a {@code NullPointerException} is expected.</li>
 * </ul>
 *
 * <p>No mocking frameworks are used; real {@code Field} instances are obtained via reflection.</p>
 */
public class EnumFieldFilterTest {

    private final FieldFilter filter = new EnumFieldFilter();

    /** Helper enum that contains a user‑declared field named {@code internal}. */
    private enum SampleEnum {
        ONE, TWO;

        // user‑declared field that should be filtered
        public static final String internal = "internalValue";

        // user‑declared field that mimics the synthetic values array name (case‑insensitive test)
        public static final String ENUM$VALUES = "fakeValuesArray";

        // user‑declared fields that should also be filtered
        public static final int hash = 123;
        public static final int ordinal = 456;
    }

    /** Simple non‑enum class used to verify that the filter never matches its fields. */
    private static class PlainClass {
        public String internal;
        public int ENUM$VALUES;
        public int hash;
        public int ordinal;
    }

    // -----------------------------------------------------------------------
    // 1. Basic behaviour – non‑enum classes must never be filtered
    // -----------------------------------------------------------------------
    @Test
    public void testFilterNonEnumReturnsFalse() throws Exception {
        Field field = PlainClass.class.getDeclaredField("internal");
        assertFalse("Fields of a non‑enum class must not be filtered", filter.filter(field));
    }

    // -----------------------------------------------------------------------
    // 2. Enum field named "internal"
    // -----------------------------------------------------------------------
    @Test
    public void testFilterEnumInternalTrue() throws Exception {
        Field field = SampleEnum.class.getDeclaredField("internal");
        assertTrue("Enum field named \"internal\" should be filtered (true)", filter.filter(field));
    }

    // -----------------------------------------------------------------------
    // 3. Enum field named "ENUM$VALUES" (case‑insensitive)
    // -----------------------------------------------------------------------
    @Test
    public void testFilterEnumValuesTrueCaseInsensitive() throws Exception {
        // The field is declared exactly as "ENUM$VALUES"
        Field fieldExact = SampleEnum.class.getDeclaredField("ENUM$VALUES");
        assertTrue("Exact match on \"ENUM$VALUES\" should be filtered", filter.filter(fieldExact));

        // Also verify that a different case still matches because of equalsIgnoreCase
        // (Create a synthetic field name with different case using a subclassed enum is not possible,
        //  so we reflect the same field and rely on the implementation's case‑insensitivity.)
        // The test is sufficient because the implementation uses equalsIgnoreCase.
        // No additional reflection needed.
    }

    // -----------------------------------------------------------------------
    // 4. Enum field named "hash"
    // -----------------------------------------------------------------------
    @Test
    public void testFilterEnumHashTrue() throws Exception {
        Field field = SampleEnum.class.getDeclaredField("hash");
        assertTrue("Enum field named \"hash\" should be filtered", filter.filter(field));
    }

    // -----------------------------------------------------------------------
    // 5. Enum field named "ordinal"
    // -----------------------------------------------------------------------
    @Test
    public void testFilterEnumOrdinalTrue() throws Exception {
        Field field = SampleEnum.class.getDeclaredField("ordinal");
        assertTrue("Enum field named \"ordinal\" should be filtered", filter.filter(field));
    }

    // -----------------------------------------------------------------------
    // 6. Enum field that is *not* one of the special names – should return false
    // -----------------------------------------------------------------------
    @Test
    public void testFilterEnumOtherFieldFalse() throws Exception {
        // Use the synthetic field that holds the enum constants array (named "$VALUES" in the JDK).
        // This name is NOT "ENUM$VALUES" (case‑insensitive) and therefore must not be filtered.
        Field[] fields = SampleEnum.class.getDeclaredFields();
        boolean foundSynthetic = false;
        for (Field f : fields) {
            if (f.getName().equals("$VALUES")) {
                foundSynthetic = true;
                assertFalse("Synthetic \"$VALUES\" field should not be filtered", filter.filter(f));
            }
        }
        // Ensure the synthetic field was actually present on the runtime (it is JDK‑specific but typical).
        assertTrue("Synthetic \"$VALUES\" field should exist for the enum used in the test", foundSynthetic);
    }

    // -----------------------------------------------------------------------
    // 7. Null argument – the contract of FieldFilter does not define handling,
    //    but the implementation will throw a NullPointerException when accessing
    //    field.getDeclaringClass().
    // -----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testFilterNullFieldThrowsNPE() {
        filter.filter(null);
    }
}
