package com.campuscycle.repository;

import com.campuscycle.entity.BlockedKeyword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlockedKeywordRepository extends JpaRepository<BlockedKeyword, Long> {
    
    BlockedKeyword findByKeyword(String keyword);
    
    List<BlockedKeyword> findByKeywordIn(List<String> keywords);
    
    void deleteByKeyword(String keyword);
}
