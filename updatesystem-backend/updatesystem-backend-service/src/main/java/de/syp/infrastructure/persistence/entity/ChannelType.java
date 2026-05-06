package de.syp.infrastructure.persistence.entity;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum ChannelType {
    @JsonProperty("stable")
    STABLE,

    @JsonProperty("beta")
    BETA,

    @JsonProperty("dev")
    DEV
}
