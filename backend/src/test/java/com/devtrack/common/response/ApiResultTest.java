package com.devtrack.common.response;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ApiResultTest {

    @Test
    void ok_returnsSuccessEnvelopeWithData() {
        ApiResult<String> result = ApiResult.ok("payload");

        assertTrue(result.isSuccess());
        assertEquals("payload", result.getData());
        assertNull(result.getError());
        assertNotNull(result.getTimestamp());
    }

    @Test
    void fail_returnsFailureEnvelopeWithError() {
        ApiResult<Void> result = ApiResult.fail("BAD_REQUEST", "Invalid input");

        assertFalse(result.isSuccess());
        assertNull(result.getData());
        assertNotNull(result.getError());
        assertEquals("BAD_REQUEST", result.getError().getCode());
        assertEquals("Invalid input", result.getError().getMessage());
        assertNotNull(result.getTimestamp());
    }
}