package com.eventmanagement.portal.repository;

import com.eventmanagement.portal.model.Setting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SettingRepository extends JpaRepository<Setting, String> {}
