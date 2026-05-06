package de.syp.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.List;

@Entity
@Table(name = "software_version")
public class SoftwareVersionEntity {

    @ManyToOne
    @JoinColumn(name = "model_id", nullable = false)
    private  ModelEntity model;

    @OneToMany(mappedBy = "software_version")
    private List<RuleEntity> ruleList;

    @Id
    private Integer build_number;

    @Column(nullable = false)
    private Integer version_major;

    @Column(nullable = false)
    private Integer version_minor;

    @Column(nullable = false)
    private Integer version_patch;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ChannelType channel;

    @Column(nullable = false)
    private String url;

    @Column
    private String info;


    public ModelEntity getModel() {
        return model;
    }

    public void setModel(final ModelEntity model) {
        this.model = model;
    }

    public List<RuleEntity> getRuleList() {
        return ruleList;
    }

    public void setRuleList(final List<RuleEntity> ruleList) {
        this.ruleList = ruleList;
    }

    public Integer getBuild_number() {
        return build_number;
    }

    public void setBuild_number(final Integer build_number) {
        this.build_number = build_number;
    }

    public Integer getVersion_major() {
        return version_major;
    }

    public void setVersion_major(final Integer version_major) {
        this.version_major = version_major;
    }

    public Integer getVersion_minor() {
        return version_minor;
    }

    public void setVersion_minor(final Integer version_minor) {
        this.version_minor = version_minor;
    }

    public Integer getVersion_patch() {
        return version_patch;
    }

    public void setVersion_patch(final Integer version_patch) {
        this.version_patch = version_patch;
    }

    public ChannelType getChannel() {
        return channel;
    }

    public void setChannel(final ChannelType channel) {
        this.channel = channel;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(final String url) {
        this.url = url;
    }

    public String getInfo() {
        return info;
    }

    public void setInfo(final String info) {
        this.info = info;
    }
}
