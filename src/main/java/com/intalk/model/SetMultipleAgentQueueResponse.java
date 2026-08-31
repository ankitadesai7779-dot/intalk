package com.intalk.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SetMultipleAgentQueueResponse {

    @JsonProperty("method")
    private String method;

    @JsonProperty("data")
    private Object data;

    @JsonProperty("message")
    private String message;

    @JsonProperty("status")
    private Integer status;

    @JsonProperty("error")
    private Object error;

    public SetMultipleAgentQueueResponse() {
    }

    public SetMultipleAgentQueueResponse(String method, Object data, String message, Integer status, Object error) {
        this.method = method;
        this.data = data;
        this.message = message;
        this.status = status;
        this.error = error;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Object getError() {
        return error;
    }

    public void setError(Object error) {
        this.error = error;
    }

    @Override
    public String toString() {
        return "SetMultipleAgentQueueResponse{" +
                "method='" + method + '\'' +
                ", data=" + data +
                ", message='" + message + '\'' +
                ", status=" + status +
                ", error=" + error +
                '}';
    }
}
