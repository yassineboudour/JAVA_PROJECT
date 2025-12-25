package com.streamingplatform.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class LogEntry {
    private final StringProperty time;
    private final StringProperty topic;
    private final StringProperty producer;
    private final StringProperty content;

    public LogEntry(String time, String topic, String producer, String content) {
        this.time = new SimpleStringProperty(time);
        this.topic = new SimpleStringProperty(topic);
        this.producer = new SimpleStringProperty(producer);
        this.content = new SimpleStringProperty(content);
    }

    public StringProperty timeProperty() { return time; }
    public StringProperty topicProperty() { return topic; }
    public StringProperty producerProperty() { return producer; }
    public StringProperty contentProperty() { return content; }
}
