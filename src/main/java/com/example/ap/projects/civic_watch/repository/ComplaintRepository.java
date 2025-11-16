package com.example.ap.projects.civic_watch.repository;

import com.example.ap.projects.civic_watch.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Integer> {
    List<Complaint> findByUserUserId(int userId);
}

