package com.texas.Notices.Repositories;

import com.texas.Notices.Entities.Users;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<Users, Long> {
}
