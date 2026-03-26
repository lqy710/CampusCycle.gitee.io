package com.campuscycle.repository;

import com.campuscycle.entity.Campus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * 校区Repository接口
 */
@Repository
public interface CampusRepository extends JpaRepository<Campus, Long> {
}
