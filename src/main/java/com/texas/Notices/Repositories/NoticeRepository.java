package com.texas.Notices.Repositories;

import com.texas.Notices.Entities.Notice;
import com.texas.Notices.Entities.NoticeType;
import com.texas.Notices.Entities.ReportStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface NoticeRepository extends JpaRepository<Notice, Long> {

    @EntityGraph(attributePaths = {"department", "createdBy"})
    List<Notice> findByTypeOrderByDateDesc(NoticeType type);

    @EntityGraph(attributePaths = {"department", "createdBy"})
    List<Notice> findByTypeAndStatusOrderByDateDesc(NoticeType type, ReportStatus status);

    @EntityGraph(attributePaths = {"department", "createdBy"})
    List<Notice> findByTypeAndDepartmentIdOrderByDateDesc(NoticeType type, Long departmentId);

    List<Notice> findByTypeAndExpiryDateBefore(NoticeType type, LocalDate date);

}
