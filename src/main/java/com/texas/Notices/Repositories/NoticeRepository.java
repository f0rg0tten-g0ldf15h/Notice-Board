package com.texas.Notices.Repositories;

import com.texas.Notices.Entities.Notice;
import com.texas.Notices.Entities.NoticeType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoticeRepository extends JpaRepository<Notice, Long> {

    List<Notice> findByTypeOrderByDateDesc(NoticeType type);

}
