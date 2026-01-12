package com.pajakin.pajakin.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pajakin.pajakin.models.MasterPtkp;

@Repository
public interface MasterPtkpRepository extends JpaRepository<MasterPtkp, String>{
}