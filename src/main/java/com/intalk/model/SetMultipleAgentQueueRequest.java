package com.intalk.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class SetMultipleAgentQueueRequest {

    @JsonProperty("token")
    private String token;

    @JsonProperty("location_id")
    private String locationId;

    @JsonProperty("agent_id")
    private List<String> agentId;

    @JsonProperty("queue_id")
    private String queueId;

    public SetMultipleAgentQueueRequest() {
    }

    public SetMultipleAgentQueueRequest(String token, String locationId, List<String> agentId, String queueId) {
        this.token = token;
        this.locationId = locationId;
        this.agentId = agentId;
        this.queueId = queueId;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    public List<String> getAgentId() {
        return agentId;
    }

    public void setAgentId(List<String> agentId) {
        this.agentId = agentId;
    }

    public String getQueueId() {
        return queueId;
    }

    public void setQueueId(String queueId) {
        this.queueId = queueId;
    }

    @Override
    public String toString() {
        return "SetMultipleAgentQueueRequest{" +
                "token='" + token + '\'' +
                ", locationId='" + locationId + '\'' +
                ", agentId=" + agentId +
                ", queueId='" + queueId + '\'' +
                '}';
    }
}
