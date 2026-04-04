package com.domino.modules.pronunciation;

import com.domino.entity.PronunciationJobEntity;
import com.domino.mapper.PronunciationJobMapper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class PronunciationJobProcessor {

    private final PronunciationJobMapper jobMapper;

    public PronunciationJobProcessor(PronunciationJobMapper jobMapper) {
        this.jobMapper = jobMapper;
    }

    @Async
    public void run(String jobId) {
        PronunciationJobEntity job = jobMapper.findById(jobId);
        if (job == null) {
            return;
        }
        try {
            Thread.sleep(800);
            job.setStatus("SUCCEEDED");
            job.setAccuracy(BigDecimal.valueOf(88.5).setScale(2, RoundingMode.HALF_UP));
            job.setFluency(BigDecimal.valueOf(82.0).setScale(2, RoundingMode.HALF_UP));
            job.setCompleteness(BigDecimal.valueOf(90.0).setScale(2, RoundingMode.HALF_UP));
            job.setErrorMessage(null);
            jobMapper.updateScores(job);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            job.setStatus("FAILED");
            job.setErrorMessage("interrupted");
            jobMapper.updateScores(job);
        } catch (Exception e) {
            job.setStatus("FAILED");
            job.setErrorMessage(e.getMessage());
            jobMapper.updateScores(job);
        }
    }
}
