package test.krypto;

import main.krypto.FreqAnalysis;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Map;

public class FreqAnalysisTest {

    @Test
    public void ensureFreqAnalysisIgnoresNonLetters() {
        String text = "abc123";
        Map<String, Integer> frequencies = FreqAnalysis.analyze(text, 1);

        Assertions.assertFalse(frequencies.containsKey("1"));
    }

    @Test
    public void ensureFreqAnalysisWorks() {
        String text = "abca";
        Map<String, Integer> frequencies = FreqAnalysis.analyze(text, 1);

        Assertions.assertEquals(2, frequencies.get("A"));
        Assertions.assertEquals(1, frequencies.get("B"));
        Assertions.assertEquals(1, frequencies.get("C"));
    }
}
