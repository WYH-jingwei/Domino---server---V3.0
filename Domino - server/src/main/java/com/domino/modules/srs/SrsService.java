package com.domino.modules.srs;

import com.domino.entity.SrsItem;
import com.domino.mapper.SrsMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class SrsService {

    private final SrsMapper srsMapper;

    public SrsService(SrsMapper srsMapper) {
        this.srsMapper = srsMapper;
    }

    public List<SrsItem> todayDue(Long userId) {
        LocalDate today = LocalDate.now();
        return srsMapper.findDueOnOrBefore(userId, today);
    }

    @Transactional
    public void recordReview(Long userId, String word, boolean correct) {
        SrsItem item = srsMapper.findByUserAndWord(userId, word);
        int oldIdx = item == null || item.getIntervalIndex() == null ? -1 : item.getIntervalIndex();
        int newIdx;
        if (correct) {
            newIdx = oldIdx < 0 ? 0 : Math.min(oldIdx + 1, SrsScheduler.maxIntervalIndex());
        } else {
            newIdx = 0;
        }
        int days = SrsScheduler.intervalDaysForIndex(newIdx);
        LocalDate next = LocalDate.now().plusDays(days);
        if (item == null) {
            SrsItem n = new SrsItem();
            n.setUserId(userId);
            n.setWord(word);
            n.setIntervalIndex(newIdx);
            n.setNextReviewDate(next);
            srsMapper.insert(n);
        } else {
            srsMapper.updateSchedule(item.getId(), newIdx, next);
        }
    }
}
