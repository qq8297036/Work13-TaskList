package com.sence.work13;

public class TaskItem {
    private final long createdAt;
    private final String content;

    public TaskItem(long createdAt, String content) {
        this.createdAt = createdAt;
        this.content = content;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public String getContent() {
        return content;
    }

    public String toStorageLine() {
        return createdAt + "|" + content.replace("\\", "\\\\").replace("\n", "\\n").replace("|", "\\p");
    }

    public static TaskItem fromStorageLine(String line) {
        String[] parts = line.split("\\|", 2);
        if (parts.length != 2) {
            return null;
        }

        try {
            long createdAt = Long.parseLong(parts[0]);
            String content = parts[1].replace("\\p", "|").replace("\\n", "\n").replace("\\\\", "\\");
            return new TaskItem(createdAt, content);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    @Override
    public String toString() {
        return content;
    }
}
