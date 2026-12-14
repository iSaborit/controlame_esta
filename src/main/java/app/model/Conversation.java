package app.model;

import java.util.Date;

/**
 * Conversation
 */
public class Conversation {

    private String id;
    private String peerId;
    private Date createdAt;
    private Date updatedAt;

    public Conversation(String id, String peerId, long created, long updated) {
        this.id = id;
        this.peerId = peerId;
        this.createdAt = new Date(created);
        this.updatedAt = new Date(updated);
    }
}
