package com.gerrithoskins.capacitor.clarity;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.getcapacitor.PluginCall;
import org.junit.Before;
import org.junit.Test;

public class ClarityResultPolicyTest {

    private PluginCall call;

    @Before
    public void setUp() {
        call = mock(PluginCall.class);
        when(call.getMethodName()).thenReturn("setCustomTag");
    }

    @Test
    public void trueResolves() {
        ClarityPlugin.resolve(call, true);
        verify(call).resolve();
        verify(call, never()).reject(anyString(), anyString());
    }

    @Test
    public void falseRejectsWithStableCode() {
        assertFalse(ClarityPlugin.accepted(call, false));
        verify(call).reject("Clarity did not accept setCustomTag.", "CLARITY_SDK_REJECTED");
        verify(call, never()).resolve();
    }

    @Test
    public void nullIsTreatedAsRejection() {
        ClarityPlugin.resolve(call, null);
        verify(call).reject("Clarity did not accept setCustomTag.", "CLARITY_SDK_REJECTED");
        verify(call, never()).resolve();
    }

    @Test
    public void acceptedLeavesTheCallOpenForTheCaller() {
        assertTrue(ClarityPlugin.accepted(call, true));
        verify(call, never()).resolve();
        verify(call, never()).reject(anyString(), anyString());
    }
}
