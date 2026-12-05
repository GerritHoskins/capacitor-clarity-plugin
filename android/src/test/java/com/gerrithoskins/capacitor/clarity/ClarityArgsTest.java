package com.gerrithoskins.capacitor.clarity;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.microsoft.clarity.models.LogLevel;
import java.util.Arrays;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

public class ClarityArgsTest {

    private static void invalid(Runnable run) {
        assertThrows(IllegalArgumentException.class, run::run);
    }

    @Test
    public void textAcceptsBoundaryLengthsWithoutTrimming() {
        assertEquals(" padded ", ClarityArgs.text(" padded ", "id"));
        assertEquals("a".repeat(255), ClarityArgs.text("a".repeat(255), "id"));
        assertEquals("a".repeat(254), ClarityArgs.text("a".repeat(254), "name", 254));
    }

    @Test
    public void textRejectsMissingBlankOverlongAndNonStrings() {
        for (Object value : Arrays.asList(null, JSONObject.NULL, "", " \t", "a".repeat(256), 42, true)) {
            invalid(() -> ClarityArgs.text(value, "id"));
        }
        invalid(() -> ClarityArgs.text("a".repeat(255), "name", 254));
    }

    @Test
    public void projectIdMustBeAlphanumeric() {
        assertEquals("demo123", ClarityArgs.projectId("demo123"));
        for (Object value : Arrays.asList("../bad", "demo 123", "demo-123", "", null)) {
            invalid(() -> ClarityArgs.projectId(value));
        }
    }

    @Test
    public void logLevelDefaultsOnlyWhenAbsent() {
        assertEquals(LogLevel.None, ClarityArgs.logLevel(null));
        assertEquals(LogLevel.Verbose, ClarityArgs.logLevel("verbose"));
        assertEquals(LogLevel.Warning, ClarityArgs.logLevel("warning"));
        for (Object value : Arrays.asList(JSONObject.NULL, "Verbose", "trace", "", 3)) {
            invalid(() -> ClarityArgs.logLevel(value));
        }
    }

    @Test
    public void boolUsesFallbackOnlyWhenAbsent() {
        assertFalse(ClarityArgs.bool(null, "adsStorage", false));
        assertTrue(ClarityArgs.bool(true, "adsStorage", false));
        invalid(() -> ClarityArgs.bool(JSONObject.NULL, "adsStorage", false));
        invalid(() -> ClarityArgs.bool(null, "analyticsStorage", null));
        invalid(() -> ClarityArgs.bool("true", "analyticsStorage", null));
    }

    @Test
    public void tagValuesAcceptsOneStringOrANonEmptyArray() throws Exception {
        assertArrayEquals(new String[] { "trial" }, ClarityArgs.tagValues("trial"));
        assertArrayEquals(new String[] { "free", "trial" }, ClarityArgs.tagValues(new JSONArray("[\"free\",\"trial\"]")));
        invalid(() -> ClarityArgs.tagValues(new JSONArray()));
        invalid(() -> ClarityArgs.tagValues(new JSONArray().put("valid").put(42)));
        invalid(() -> ClarityArgs.tagValues(new JSONArray().put(" ")));
        invalid(() -> ClarityArgs.tagValues(null));
    }

    @Test
    public void screenNameResetsOnlyOnExplicitNull() {
        assertNull(ClarityArgs.screenName(JSONObject.NULL));
        assertEquals("Home", ClarityArgs.screenName("Home"));
        invalid(() -> ClarityArgs.screenName(null));
        invalid(() -> ClarityArgs.screenName(42));
    }
}
