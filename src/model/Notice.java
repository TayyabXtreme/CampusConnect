package model;

import java.io.Serializable;
import java.util.Date;

public class Notice implements Serializable {
    private static final long serialVersionUID = 3L;

    private int id;
    private String title;
    private String content;
    private String category;
    private String postedBy;
    private Date postedAt;
    private boolean active;

    public Notice() {}

    public Notice(String title, String content, String category, String postedBy) {
        this.title = title;
        this.content = content;
        this.category = category;
        this.postedBy = postedBy;
        this.postedAt = new Date();
        this.active = true;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getPostedBy() { return postedBy; }
    public void setPostedBy(String postedBy) { this.postedBy = postedBy; }

    public Date getPostedAt() { return postedAt; }
    public void setPostedAt(Date postedAt) { this.postedAt = postedAt; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        return "Notice{" + title + ", " + category + "}";
    }
}
