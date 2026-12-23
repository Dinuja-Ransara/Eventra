package com.eventmanagement.portal.model;

import jakarta.persistence.*;
import lombok.*;

@Entity @Data @NoArgsConstructor @AllArgsConstructor
public class Setting {
    @Id private String name;
    @Column(name="setting_value", length=1000) private String value;
}
