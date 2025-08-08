package com.eeit.midterm.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@MappedSuperclass
public abstract class Auditable {

    @Column(name = "created_by")
    protected String createdBy;

    @Column(name = "created_time")
    protected LocalDateTime createdTime;

    @Column(name = "updated_by")
    protected String updatedBy;

    @Column(name = "updated_time")
    protected LocalDateTime updatedTime;

    @PrePersist
    protected void onCreate() {
        this.createdTime = LocalDateTime.now();
        this.updatedTime = this.createdTime;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedTime = LocalDateTime.now();
    }

}
