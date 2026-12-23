package com.texas.Notices.Repositories;

import com.texas.Notices.Entities.Notice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoticeRepository extends JpaRepository<Notice, Long> {
}
