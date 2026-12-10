package com.example.emotiondiary;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class WriteActivity extends Activity {


    TextView txtDate;

    RadioGroup radioEmotion;

    EditText editContent;

    Button btnSave;

    Button btnSelectImage;

    Button btnRemoveImage;

    ImageView imagePreview;

    DBHelper dbHelper;

    //수정 시에 사용할 일기 번호
    int diaryId = -1;

    //선택한 사진의 uri
    String imageUri = null;

    //사진 선택 결과를 구분하기 위한 요청 코드 상수
    private static final int REQUEST_IMAGE = 100;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_write);

        //activity_write.xml의 위젯과 연결
        txtDate = findViewById(R.id.txtDate);
        radioEmotion = findViewById(R.id.radioEmotion);
        editContent= findViewById(R.id.editContent);
        btnSave = findViewById(R.id.btnSave);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnRemoveImage = findViewById(R.id.btnRemoveImage);
        imagePreview = findViewById(R.id.imagePreview);
        dbHelper = new DBHelper(this);

        //오늘 날짜 가져오기
        String today = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.KOREA //한국 오늘 시간
        ).format(new Date());

        txtDate.setText(today);

        //이전 화면에서 전달한 일기 번호
        diaryId = getIntent().getIntExtra(
                "diaryId",
                -1
        );

        //일기 수정 모드라면 기존 데이터 출력
        if (diaryId != -1) {

            loadDiary(); //기존 일기 불러오기 메서드

            btnSave.setText("일기 수정하기"); //버튼의 이름을 수정하기로 변경하기
        }

        // 사진 선택 버튼 이벤트 처리
        btnSelectImage.setOnClickListener(
                v->{
                    selectImage();
                }
        );

        // 사진 제거 버튼 이벤트 처리
        btnRemoveImage.setOnClickListener(
                v->{
                    removeImage();
                }
        );

        //일기 저장 버튼 이벤트 처리
        btnSave.setOnClickListener(
                v->{
                    saveDiary(); //일기 저장하는 메서드 호출
                }
        );
    }

    // 갤러리에서 사진 선택
    private void selectImage() {

        Intent intent = new Intent(
                Intent.ACTION_OPEN_DOCUMENT
        );

        intent.addCategory(
                Intent.CATEGORY_OPENABLE
        );

        intent.setType("image/*");

        intent.addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION |
                        Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
        );

        startActivityForResult(
                intent,
                REQUEST_IMAGE
        );
    }

    //사진 선택한 결과 출력


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_IMAGE && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();

            if(uri != null) {
                int flags = data.getFlags()
                        & (Intent.FLAG_GRANT_READ_URI_PERMISSION
                        | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

                // flags가 0이면 최소한 READ 권한 플래그를 지정
                if (flags == 0) {
                    flags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
                }

                try {
                    getContentResolver().takePersistableUriPermission(uri, flags);
                } catch (SecurityException e) {
                    // 일부 앱/URI는 persistable 권한을 지원하지 않으므로 즉시 표시만 진행하거나
                    // 앱 내부 캐시/파일로 복사해 저장하는 방식을 고려하세요.
                    e.printStackTrace();
                }

                imageUri = uri.toString();
                showImage();
            }
        }
    }

    //사진 미리 보기
    private void showImage() {
        if (imageUri != null) {
            imagePreview.setImageURI(
                    Uri.parse(imageUri)
            );

            imagePreview.setVisibility(
                    ImageView.VISIBLE
            );

            btnRemoveImage.setVisibility(
                    Button.VISIBLE
            );
        }
    }

    //사진 제거하기
    private void removeImage() {
        imageUri=null;

        imagePreview.setImageURI(null);

        imagePreview.setVisibility(
                ImageView.GONE
        );

        btnRemoveImage.setVisibility(
                Button.GONE
        );
    }

    //기존 일기 불러오기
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

        txtDate.setText(diary.getDate());
        editContent.setText(diary.getContent());
        //diary.getEmotionId() //정수값 1~5
        switch (diary.getEmotionId()) {
            case 1:
                radioEmotion.check(R.id.radioHappy);
                break;
            case 2:
                radioEmotion.check(R.id.radioNormal);
                break;
            case 3:
                radioEmotion.check(R.id.radioSad);
                break;
            case 4:
                radioEmotion.check(R.id.radioAngry);
                break;
            case 5:
                radioEmotion.check(R.id.radioLove);
                break;
        }

        imageUri = diary.getImageUri();

        if(imageUri != null && !imageUri.isEmpty()) {
            showImage();
        }
    }

    private void saveDiary() {
        String date = txtDate.getText().toString();
        String content = editContent.getText().toString().trim();
        int checkedId = radioEmotion.getCheckedRadioButtonId();

        if(checkedId == -1) {
            Toast.makeText(
                    this,
                    "감정을 선택하세요.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (content.isEmpty()) {
            Toast.makeText(
                    this,
                    "일기 내용을 입력하세요.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int emotionId = 0;

        if (checkedId == R.id.radioHappy) {
            emotionId = 1;
        } else if (checkedId == R.id.radioNormal) {
            emotionId = 2;
        } else if (checkedId == R.id.radioSad) {
            emotionId = 3;
        } else if (checkedId == R.id.radioAngry) {
            emotionId = 4;
        } else {
            emotionId = 5;
        }

        if (diaryId == -1) { //일기 새로 쓰기 모드
            dbHelper.insertDiary(date, emotionId, content, imageUri);
            Toast.makeText(
                    this,
                    "일기가 저장되었습니다.",
                    Toast.LENGTH_SHORT
            ).show();

        } else { //일기 수정 모드
            dbHelper.updateDiary(
                    diaryId,
                    date,
                    emotionId,
                    content,
                    imageUri
            );

            Toast.makeText(
                    this,
                    "일기가 수정되었습니다.",
                    Toast.LENGTH_SHORT
            ).show();
        }

        finish(); //저장 후에 화면을 닫고, 이전화면(백그라운드의 화면)으로 복귀
    }

}
