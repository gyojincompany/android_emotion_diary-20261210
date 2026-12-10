package com.example.emotiondiary;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

public class DetailActivity extends Activity {

    //위젯 선언
    TextView txtDetailDate;
    TextView txtDetailEmotion;
    TextView txtDetailContent;

    ImageView imageDetail;

    Button btnEdit;
    Button btnDelete;

    Button btnBack;

    DBHelper dbHelper;

    int diaryId; //일기 상세내용을 보기 위한 일기 기본키 id

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_detail);

        txtDetailDate = findViewById(R.id.txtDetailDate);
        txtDetailEmotion = findViewById(R.id.txtDetailEmotion);
        txtDetailContent = findViewById(R.id.txtDetailContent);
        imageDetail = findViewById(R.id.imageDetail);

        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack = findViewById(R.id.btnBack);

        dbHelper = new DBHelper(this);

        //메인 화면의 일기 리스트에서 특정 일기를 클릭->일기번호가 전달
        diaryId = getIntent().getIntExtra(
                "diaryId",
                -1
        );

        //일기 수정 버튼
        btnEdit.setOnClickListener(
                v->{
                    Intent intent = new Intent(
                            DetailActivity.this,
                            WriteActivity.class
                    );
                    intent.putExtra("diaryId",diaryId);

                    startActivity(intent);
                }
        );

        //일기 삭제 버튼
        btnDelete.setOnClickListener(
                v->{
                    deleteDiary(); //일기 삭제  함수
                }
        );

        //목록으로 돌아가기 버튼
        btnBack.setOnClickListener(
                v->{
                    finish(); //이전화면으로 돌아가기
                }
        );
    }

    //특정 id의 일기 상세정보를 조회하는 메서드
    private void loadDiary() {
        Diary diary = dbHelper.getDiary(diaryId);

        if(diary == null) { //참->해당 일기 존재하지 않음
            Toast.makeText(
                    this,
                    "선택하신 일기가 존재하지 않습니다.",
                    Toast.LENGTH_SHORT
            ).show();

            finish(); //기존 일기가 없으면 현재 화면을 닫고 이전화면으로 복귀

            return;
        }

        txtDetailDate.setText(diary.getDate());
        txtDetailContent.setText(diary.getContent());
        txtDetailEmotion.setText(getEmotion(diary.getEmotionId()));
        //감정 이모지 선택을 숫자->이모지를 포함한 문자열로 출력
        //사진 출력
        String imageUri = diary.getImageUri();

        if (imageUri != null && !imageUri.isEmpty()) {
            try {
                imageDetail.setImageURI(
                        Uri.parse(imageUri)
                );

                imageDetail.setVisibility(
                        ImageView.VISIBLE
                );
            } catch (Exception e) {
                imageDetail.setVisibility(
                        ImageView.GONE
                );

                Toast.makeText(
                        this,
                        "사진을 불러오지 못했습니다.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        } else {
            imageDetail.setImageURI(null);
            imageDetail.setVisibility(
                    ImageView.GONE
            );
        }
    }

    private void deleteDiary() {
        dbHelper.deleteDiary(diaryId);

        Toast.makeText(
                this,
                "일기가 삭제되었습니다.",
                Toast.LENGTH_SHORT
        ).show();

        finish(); //삭제되면 현재 화면의 일기->메인화면으로 이동
    }

    private String getEmotion(int emotionId) {

        switch (emotionId) {

            case 1:
                return "😊 행복";

            case 2:
                return "😐 보통";

            case 3:
                return "😢 슬픔";

            case 4:
                return "😡 화남";

            case 5:
                return "🥰 사랑";

            default:
                return "감정 없음";
        }
    }

    //수정화면이나 글 삭제 후 최신 데이터 다시 로딩 후 출력
    @Override
    protected void onResume() {
        super.onResume();

        loadDiary();
    }
}
