package com.example.emotiondiary;



import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;


public class MainActivity extends AppCompatActivity {

    Button btnWrite;
    Button btnSort;
    ListView listDiary;

    DBHelper dbHelper;

    ArrayList<Diary> diaryList;

    boolean newsort = true; //기본 정렬 방식->id desc->최신 일기가 위로 올라오도록 정렬

    //초기 설정
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        //위젯과 연결
        btnWrite = findViewById(R.id.btnWrite);
        btnSort = findViewById(R.id.btnSort);
        listDiary = findViewById(R.id.listDiary);

        dbHelper = new DBHelper(this);

        //일기 작성하기 버튼 클릭->일기 작성화면으로 이동
        btnWrite.setOnClickListener(
                v->{
                    Intent intent = new Intent(
                            MainActivity.this, //출발 화면
                            WriteActivity.class //도착 화면의 클래스 정보
                    );
                    startActivity(intent); //도착 화면 실행
                    //MainActivity가 백그라운드로 들어가고, WriteActivity 화면이 나옴
                }
        );

        //정렬 방식 변경 버튼 클릭
        btnSort.setOnClickListener(
                v->{
                    newsort = !newsort;

                    if (newsort == true) {
                        //버튼의 이름을 최신순 정렬로 변경
                        btnSort.setText("최신순 정렬");
                    } else {
                        //버튼의 이름을 오래된순 정렬로 변경
                        btnSort.setText("오래된순 정렬");
                    }

                    loadDiary(); //일기 목록 새로 불러오기
                }
        );

        //일기 목록에서 일기 1개 항목을 클릭
        //클릭->일기 상세보기 화면으로 이동
        listDiary.setOnItemClickListener(
                (parent, view, position, id) -> {
                   Diary diary = diaryList.get(position);
                   //일기 리스트내의 해당 일기의 인덱스->position

                   Intent intent = new Intent(
                           MainActivity.this,
                           DetailActivity.class
                   );

                   intent.putExtra(
                           "diaryId",
                           diary.getId()
                   );

                   startActivity(intent);
                }
        );
    }

    //일기 목록 다시 불러오기
    private void loadDiary() {
        diaryList = dbHelper.getAllDiaryList(newsort); //모든 일기 목록 불러오기

        ArrayList<String> displayList = new ArrayList<>(); // 화면에 보여질 일기 요소만 추출한 리스트

        for(Diary diary :diaryList) {

            String item =
                    getEmotion(diary.getEmotionId()) + " " + diary.getDate() + "\n"
                    + diary.getContent();

            displayList.add(item);
        }

        //ArrayAdapter가 위에서 만든 일기제목문자열 목록을 ListView에 출력
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        displayList
                );
        //안드로이드 기본 한칸 -> simple_list_item_1
        //simple_list_item_1 기본 한칸 씩 사용해서 diaplayList를 출력
        listDiary.setAdapter(adapter);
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

    //일기 쓴 후나 일기 내용 본 후에 다시 메인화면으로 복귀->목록 갱신
    @Override
    protected void onResume() {
        super.onResume();

        loadDiary(); //일기 목록을 다시 불러와서 최신 내용으로 갱신
    }
}