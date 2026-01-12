package com.pajakin.pajakin.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.pajakin.pajakin.models.MasterPtkp;
import com.pajakin.pajakin.repository.MasterPtkpRepository;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MasterPtkpService {
    private final MasterPtkpRepository masterPtkpRepository;

    public List<MasterPtkp>getAllPtkp(){
        return masterPtkpRepository.findAll();
    }

    @PostConstruct
    public void seedDataPtkp() {
        if (masterPtkpRepository.count() == 0) {
            masterPtkpRepository.save(new MasterPtkp("TK/0", 54000000.0, "Tidak Kawin, 0 Tanggungan"));
            masterPtkpRepository.save(new MasterPtkp("TK/1", 58500000.0, "Tidak Kawin, 1 Tanggungan"));
            masterPtkpRepository.save(new MasterPtkp("TK/2", 63000000.0, "Tidak Kawin, 2 Tanggungan"));
            masterPtkpRepository.save(new MasterPtkp("TK/3", 67500000.0, "Tidak Kawin, 3 Tanggungan"));
            masterPtkpRepository.save(new MasterPtkp("K/0", 58500000.0, "Kawin, 0 Tanggungan"));
            masterPtkpRepository.save(new MasterPtkp("K/1", 63000000.0, "Kawin, 1 Tanggungan"));
            masterPtkpRepository.save(new MasterPtkp("K/2", 67500000.0, "Kawin, 2 Tanggungan"));
            masterPtkpRepository.save(new MasterPtkp("K/3", 72000000.0, "Kawin, 3 Tanggungan"));
            masterPtkpRepository.save(new MasterPtkp("K/I/0", 112500000.0, "Kawin + Penghasilan Istri Digabung, 0 Tanggungan"));
            masterPtkpRepository.save(new MasterPtkp("K/I/1", 117000000.0, "Kawin + Penghasilan Istri Digabung, 1 Tanggungan"));
            masterPtkpRepository.save(new MasterPtkp("K/I/2", 121500000.0, "Kawin + Penghasilan Istri Digabung, 2 Tanggungan"));
            masterPtkpRepository.save(new MasterPtkp("K/I/3", 126000000.0, "Kawin + Penghasilan Istri Digabung, 3 Tanggungan"));
        }
    }
}
