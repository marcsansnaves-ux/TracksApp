package edu.upc.dsa.tracksapp;

// Mateixos camps que el Track del backend (id, title, singer)
public class Track {

    private String id;
    private String title;
    private String singer;

    public Track() {
    }

    public Track(String title, String singer) {
        this.title = title;
        this.singer = singer;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSinger() {
        return singer;
    }

    public void setSinger(String singer) {
        this.singer = singer;
    }
}
