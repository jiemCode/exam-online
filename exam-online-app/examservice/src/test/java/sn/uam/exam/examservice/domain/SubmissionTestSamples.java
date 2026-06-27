package sn.uam.exam.examservice.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class SubmissionTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Submission getSubmissionSample1() {
        return new Submission().id(1L).studentLogin("studentLogin1");
    }

    public static Submission getSubmissionSample2() {
        return new Submission().id(2L).studentLogin("studentLogin2");
    }

    public static Submission getSubmissionRandomSampleGenerator() {
        return new Submission().id(longCount.incrementAndGet()).studentLogin(UUID.randomUUID().toString());
    }
}
