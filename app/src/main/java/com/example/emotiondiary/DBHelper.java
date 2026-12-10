package com.example.emotiondiary;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {

    //데이터베이스 이름
    private static final String DB_NAME = "emotionDiaryImg.db";

    //데이터베이스 버전
    private static final int DB_VERSION = 1;

    //테이블 이름
    private static final String TABLE_NAME = "diary";

    //생성자
    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    //테이블 생성
    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE diary (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "date TEXT, " +
                "emotionId INTEGER, " +
                "content TEXT, " +
                "imageUri TEXT)";

        db.execSQL(sql); //sql문 실행->테이블 생성
    }

    //데이터베이스 버전 변경 시 호출
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS diary");

        onCreate(db);
    }

    //일기 생성 메서드
    public Long insertDiary(String date, int emotionId, String content, String imageUri) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("date", date);
        values.put("emotionId", emotionId);
        values.put("content", content);
        values.put("imageUri", imageUri);

        Long result = db.insert("diary", null, values);
        //성공하면 생성된 행번호를 반환, 실패하면 -1이 반환

        db.close();

        return result;
    }

    //모든 일기 조회
    public ArrayList<Diary> getAllDiaryList(boolean newsort) {

        ArrayList<Diary> diaryList = new ArrayList<>();
        //일기들을 담을 빈 리스트 선언

        SQLiteDatabase db = getReadableDatabase();

        String order = newsort ? "id DESC" : "id ASC";

        Cursor cursor = db.query(
                "diary", //테이블 이름
                null, //조회할 컬럼 명-> * -> null
                null, //where 조건 -> 모든 일기 리스트 가져오기 -> null
                null, //조건절
                null, //group by -> null
                null, //having 절 -> null
                order
        );

        while (cursor.moveToNext()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
            int emotionId = cursor.getInt(cursor.getColumnIndexOrThrow("emotionId"));
            String content = cursor.getString(cursor.getColumnIndexOrThrow("content"));
            String imageUri = cursor.getString(cursor.getColumnIndexOrThrow("imageUri"));

            Diary diary = new Diary(id, date, emotionId, content, imageUri);

            diaryList.add(diary);
        }
        cursor.close();
        db.close();

        return diaryList;

    }

    //특정 번호의 일기1개 조회
    public Diary getDiary(int id) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                "diary",
                null,
                "id=?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
                //SELECT * FROM diary WHERE id=?
        );

        Diary diary = null;

        if (cursor.moveToFirst()) {
            String date  = cursor.getString(cursor.getColumnIndexOrThrow("date"));
            int emotionId = cursor.getInt(cursor.getColumnIndexOrThrow("emotionId"));
            String content = cursor.getString(cursor.getColumnIndexOrThrow("content"));
            String imageUri = cursor.getString(cursor.getColumnIndexOrThrow("imageUri"));

            diary = new Diary(id, date, emotionId, content, imageUri);
        }

        cursor.close();
        db.close();

        return diary;
    }

    //일기 수정
    public int updateDiary(int id, String date, int emotionId, String content, String imageUri) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("date", date);
        values.put("emotionId", emotionId);
        values.put("content",content);
        values.put("imageUri", imageUri);

        int result = db.update(
                "diary",
                values,
                "id=?",
                new String[]{String.valueOf(id)}
        ); //성공했을 경우 반환되는 값->수정된 행의 갯수

        db.close();

        return result; //result->1이면 수정 성공
    }

    //일기 삭제
    public int deleteDiary(int id) {
        SQLiteDatabase db = getWritableDatabase();

        int result = db.delete(
                "diary",
                "id=?",
                new String[]{String.valueOf(id)}
        );

        db.close();
        return result; //삭제된 행의 갯수가 반환 -> 1
    };


}