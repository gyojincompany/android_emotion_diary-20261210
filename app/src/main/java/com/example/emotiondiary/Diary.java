package com.example.emotiondiary;

//일기 한개를 담을 DTO 클래스
public class Diary {

    private int id; //기본키 일기 번호
    private String date; //일기 쓴 날짜
    private int emotionId; //감정 이미지 번호
    private String content; //일기 내용

    public Diary(int id, String date, int emotionId, String content) {
        this.id = id;
        this.date = date;
        this.emotionId = emotionId;
        this.content = content;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getEmotionId() {
        return emotionId;
    }

    public void setEmotionId(int emotionId) {
        this.emotionId = emotionId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
