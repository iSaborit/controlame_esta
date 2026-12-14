package app.model;

import java.util.Date;

/**
 * Message
 */
public class Message {

    private String id;
    private String convId;
    private String senderId;
    private String content;
    private EMessageStatus status;
    private Date timestamp;

    public Message(String id, String convId, String senderId, String content, String status, long timestamp) {
        this.id = id;
        this.convId = convId;
        this.senderId = senderId;
        this.content = content;
        this.status = EMessageStatus.valueOf(status);
        this.timestamp = new Date(timestamp);
    }

    public String getId() {
        return id;
    }

    public String getConvId() {
        return convId;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getContent() {
        return content;
    }

    public EMessageStatus getStatus() {
        return status;
    }

    public long getTimestampLong() {
        return timestamp.toInstant().toEpochMilli();
    }

}
