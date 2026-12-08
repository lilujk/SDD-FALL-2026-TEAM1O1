package com.team1O1.api.Resource;

public class Search {

    private String title;
    private String author;
    private String tags;

    public Search(){}

    public Search(String title, String author, String tags){
        this.title = title;
        this.author = author;
        this.tags = tags;
    }

    public String getTag(){
        return this.tags;
    }

    public String getAuthor(){
        return this.author;
    }

    public String getTitle(){
        return this.title;
    }
}
