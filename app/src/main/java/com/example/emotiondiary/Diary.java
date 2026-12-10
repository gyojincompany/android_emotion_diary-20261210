package com.example.emotiondiary;

//일기 객체를 담을 dto
public class Diary {

    private int id; //일기 번호
    private String date; //작성 날짜
    private int emotionId; //감정 이미지 번호
    private String content; //일기 내용

    //첨부한 사진 uri 저장 추가
    private String imageUri;

    public Diary(int id, String date, int emotionId, String content, String imageUri) {
        this.id = id;
        this.date = date;
        this.emotionId = emotionId;
        this.content = content;
        this.imageUri = imageUri;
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

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }
}
