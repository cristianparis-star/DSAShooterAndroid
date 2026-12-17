package edu.upc.dsa.shooterandroid;

public class Question {

    private String date;
    private String title;
    private String message;
    private String sender;

    public Question(String date, String title, String message, String sender) {
        this.date = date;
        this.title = title;
        this.message = message;
        this.sender = sender;
    }
}
