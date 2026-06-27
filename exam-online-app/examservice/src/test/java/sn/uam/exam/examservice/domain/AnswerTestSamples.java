package sn.uam.exam.examservice.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class AnswerTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Answer getAnswerSample1() {
        return new Answer().id(1L).questionId(1L).freeText("freeText1").selectedChoiceIds("selectedChoiceIds1");
    }

    public static Answer getAnswerSample2() {
        return new Answer().id(2L).questionId(2L).freeText("freeText2").selectedChoiceIds("selectedChoiceIds2");
    }

    public static Answer getAnswerRandomSampleGenerator() {
        return new Answer()
            .id(longCount.incrementAndGet())
            .questionId(longCount.incrementAndGet())
            .freeText(UUID.randomUUID().toString())
            .selectedChoiceIds(UUID.randomUUID().toString());
    }
}
