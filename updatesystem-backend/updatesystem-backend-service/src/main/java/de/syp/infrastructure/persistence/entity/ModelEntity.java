package de.syp.infrastructure.persistence.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.List;

@Entity
@Table(name = "model")
public class ModelEntity {

    @Id
    private Integer id;

    @Column(nullable = false)
    private String name;

    @OneToMany(mappedBy = "model")
    private List<SoftwareVersionEntity> softwareVersionList;

    public Integer getId() {
        return id;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public List<SoftwareVersionEntity> getSoftwareVersionList() {
        return softwareVersionList;
    }

    public void setSoftwareVersionList(final List<SoftwareVersionEntity> softwareVersionList) {
        this.softwareVersionList = softwareVersionList;
    }
}
