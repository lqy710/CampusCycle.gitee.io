package com.campuscycle.service.impl;

import com.campuscycle.entity.Campus;
import com.campuscycle.repository.CampusRepository;
import com.campuscycle.service.CampusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 校区服务实现类
 */
@Service
public class CampusServiceImpl implements CampusService {
    
    @Autowired
    private CampusRepository campusRepository;
    
    @Override
    public List<Campus> getAllCampuses() {
        return campusRepository.findAll();
    }
    
    @Override
    public Campus getCampusById(Long id) {
        return campusRepository.findById(id).orElse(null);
    }
    
    @Override
    public Campus createCampus(Campus campus) {
        return campusRepository.save(campus);
    }
    
    @Override
    public Campus updateCampus(Long id, Campus campus) {
        Campus existingCampus = campusRepository.findById(id).orElse(null);
        if (existingCampus != null) {
            existingCampus.setName(campus.getName());
            existingCampus.setDescription(campus.getDescription());
            return campusRepository.save(existingCampus);
        }
        return null;
    }
    
    @Override
    public void deleteCampus(Long id) {
        campusRepository.deleteById(id);
    }
}
