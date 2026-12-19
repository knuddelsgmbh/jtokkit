package com.knuddels.jtokkit;

import com.knuddels.jtokkit.api.GptBytePairEncodingParams;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class EncodingTruncationTest {
    @Test
    void incompleteUtf8MustNotStandInForALiteralReplacementCharacter() {
        String text = " \uFFFD";
        var ranks = new HashMap<byte[], Integer>();
        for (byte b : text.getBytes(UTF_8)) {
            ranks.put(new byte[]{b}, Byte.toUnsignedInt(b));
        }
        var encoding = new GptBytePairEncoding(new GptBytePairEncodingParams(
                "bytes", Pattern.compile("."), ranks, Map.of()
        ));

        for (int limit = 1; limit <= 4; limit++) {
            String expected = limit < 4 ? " " : text;
            for (var result : List.of(encoding.encode(text, limit), encoding.encodeOrdinary(text, limit))) {
                assertArrayEquals(expected.getBytes(UTF_8), encoding.decodeBytes(result.getTokens()));
                assertEquals(expected.length() - 1, result.getLastProcessedCharacterIndex());
                assertEquals(limit < 4, result.isTruncated());
            }
        }
    }
}
