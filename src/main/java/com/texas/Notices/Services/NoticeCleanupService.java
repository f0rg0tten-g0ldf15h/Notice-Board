package com.texas.Notices.Services;

import com.texas.Notices.Entities.Notice;
import com.texas.Notices.Entities.NoticeType;
import com.texas.Notices.FileStorage.FileStorageService;
import com.texas.Notices.Repositories.NoticeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class NoticeCleanupService {

    private final NoticeRepository noticeRepository;
    private final FileStorageService fileStorageService;

    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(cron = "${app.notices.cleanup-cron:0 0 0 * * *}")
    @Transactional
    public void deleteExpiredNotices() {
        LocalDate today = LocalDate.now();
        List<Notice> expired = noticeRepository.findByTypeAndExpiryDateBefore(NoticeType.NOTICE, today);

        if (expired.isEmpty()) {
            return;
        }

        List<String> filePaths = expired.stream()
                .map(Notice::getFilePath)
                .filter(Objects::nonNull)
                .toList();

        noticeRepository.deleteAll(expired);
        filePaths.forEach(fileStorageService::deleteFile);

        log.info("Deleted {} expired notice(s) with expiryDate before {}", expired.size(), today);
    }
}
