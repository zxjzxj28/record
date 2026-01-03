package edu.zju.record.ifly.media.audio;

public class AudioRecordException extends RuntimeException {

    private final long serialVersionUID = -1494092412387923456L;

    public AudioRecordException() {
        super();
    }

    public AudioRecordException(String detailMessage) {
        super(detailMessage);
    }
}
