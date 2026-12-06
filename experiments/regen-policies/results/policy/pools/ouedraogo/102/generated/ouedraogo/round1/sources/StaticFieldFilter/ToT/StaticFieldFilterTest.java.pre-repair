package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertThrows;

/**
 * Comprehensive JUnit‑4 test suite for {@link StaticFieldFilter}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Typical static fields (public, private, final)</li>
 *   <li>Typical non‑static instance fields</li>
 *   <li>Edge case: {@code null} argument (expect {@link NullPointerException})</li>
 * </ul>
 *
 * <p>No mocking frameworks are used; real {@link Field} instances are obtained via reflection
 * from an inner helper class.</p>
 */
public class StaticFieldFilterTest {

    /** The filter under test. */
    private FieldFilter filter;

    /** Helper class that defines a variety of fields with different modifiers. */
    private static class Sample {
        public static int PUBLIC_STATIC = 1;
        private static String PRIVATE_STATIC = "secret";
        protected static final double FINAL_STATIC = Math.PI;
        static long PACKAGE_STATIC = 42L;

        public int publicInstance = 10;
        private String privateInstance = "instance";
        protected final boolean protectedFinalInstance = true;
        boolean packageInstance = false;
    }

    @Before
    public void setUp() {
        filter = new StaticFieldFilter();
    }

    /** Helper to obtain a {@link Field} object from {@link Sample} by name. */
    private static Field getField(String name) throws NoSuchFieldException {
        return Sample.class.getDeclaredField(name);
    }

    @Test
    public void filter_returnsTrue_forPublicStaticField() throws Exception {
        Field field = getField("PUBLIC_STATIC");
        assertThat("PUBLIC_STATIC should be recognised as static", filter.filter(field), is(true));
    }

    @Test
    public void filter_returnsTrue_forPrivateStaticField() throws Exception {
        Field field = getField("PRIVATE_STATIC");
        assertThat("PRIVATE_STATIC should be recognised as static", filter.filter(field), is(true));
    }

    @Test
    public void filter_returnsTrue_forFinalStaticField() throws Exception {
        Field field = getField("FINAL_STATIC");
        assertThat("FINAL_STATIC should be recognised as static", filter.filter(field), is(true));
    }

    @Test
    public void filter_returnsTrue_forPackageStaticField() throws Exception {
        Field field = getField("PACKAGE_STATIC");
        assertThat("PACKAGE_STATIC should be recognised as static", filter.filter(field), is(true));
    }

    @Test
    public void filter_returnsFalse_forPublicInstanceField() throws Exception {
        Field field = getField("publicInstance");
        assertThat("publicInstance should NOT be recognised as static", filter.filter(field), is(false));
    }

    @Test
    public void filter_returnsFalse_forPrivateInstanceField() throws Exception {
        Field field = getField("privateInstance");
        assertThat("privateInstance should NOT be recognised as static", filter.filter(field), is(false));
    }

    @Test
    public void filter_returnsFalse_forProtectedFinalInstanceField() throws Exception {
        Field field = getField("protectedFinalInstance");
        assertThat("protectedFinalInstance should NOT be recognised as static", filter.filter(field), is(false));
    }

    @Test
    public void filter_returnsFalse_forPackageInstanceField() throws Exception {
        Field field = getField("packageInstance");
        assertThat("packageInstance should NOT be recognised as static", filter.filter(field), is(false));
    }

    @Test
    public void filter_throwsNullPointerException_whenFieldIsNull() {
        assertThrows(NullPointerException.class, () -> filter.filter(null));
    }
}
