package model;

public class SMSService {

    private String sender;
    private String receiver;
    private String content;

    public SMSService() {
    }

    public SMSService(String sender, String receiver, String content) {
        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
    }

    public void setMessageReceiver(String receiver) {
        this.receiver = receiver;
    }

    public void setMessageSender(String sender) {
        this.sender = sender;
    }

    public void setMessageContent(String content) {
        this.content = content;
    }

    public boolean sendMessage() {
        return false;
    }

    public String getSender() {
        return sender;
    }

    public String getReceiver() {
        return receiver;
    }

    public String getContent() {
        return content;
    }
}
