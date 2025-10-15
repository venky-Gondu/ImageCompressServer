package com.ImageCompressor.MultiThreadedCompressor.Service;

public class RetrievalResult {
    public enum Status { PROCESSING, DONE, FAILED, NOT_FOUND }

    private final Status status;
    private final byte[] data;

    public RetrievalResult(Status status, byte[] data) {
        this.status = status;
        this.data = data;
    }

    public Status getStatus() {
        return status;
    }

    public byte[] getData() {
        return data;
    }
}
