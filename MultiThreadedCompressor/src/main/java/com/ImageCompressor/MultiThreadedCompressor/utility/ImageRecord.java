package com.ImageCompressor.MultiThreadedCompressor.utility;

public class ImageRecord {
    public enum Status { PROCESSING, DONE, FAILED }

    private Status status;
    private byte[] data;

    public ImageRecord(Status status, byte[] data) {
        this.status = status;
        this.data = data;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }
}
