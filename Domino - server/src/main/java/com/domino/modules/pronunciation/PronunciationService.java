package com.domino.modules.pronunciation;

import com.domino.entity.PronunciationJobEntity;
import com.domino.mapper.PronunciationJobMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PronunciationService {

    private final PronunciationJobMapper jobMapper;
    private final PronunciationJobProcessor jobProcessor;

    public PronunciationService(PronunciationJobMapper jobMapper, PronunciationJobProcessor jobProcessor) {
        this.jobMapper = jobMapper;
        this.jobProcessor = jobProcessor;
    }

    @Transactional
    public String submitJob(Long userId, String referenceText) {
        String id = UUID.randomUUID().toString();
        PronunciationJobEntity job = new PronunciationJobEntity();
        job.setId(id);
        job.setUserId(userId);
        job.setReferenceText(referenceText != null ? referenceText.substring(0, Math.min(referenceText.length(), 512)) : "");
        job.setStatus("PENDING");
        jobMapper.insert(job);
        jobProcessor.run(id);
        return id;
    }

    public PronunciationJobEntity getJob(String id) {
        return jobMapper.findById(id);
    }
}
