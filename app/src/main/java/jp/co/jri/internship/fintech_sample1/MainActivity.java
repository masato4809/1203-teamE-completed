package jp.co.jri.internship.fintech_sample1;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.SimpleAdapter;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    //　プログラムの起動時に実行するメソッド
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // レイアウト（activity_main.xml）を表示する
        setContentView(R.layout.activity_main);
        AppBrand.showInActionBar(this);

        int consecutiveDays = CharacterProgression.displayedDays(
                getIntent().getIntExtra("ConsecutiveDays", 0));
        TextView loginStatus = findViewById(R.id.tvLoginStatus);
        loginStatus.setText(getString(R.string.login_status, consecutiveDays));
        showCharacters(CharacterProgression.stageFor(consecutiveDays));
        findViewById(R.id.btLogout).setOnClickListener(v -> SessionNavigation.logout(this));

        ViewPager2 viewPager = findViewById(R.id.mainViewPager);
        viewPager.setAdapter(new MainPagerAdapter(this));
        viewPager.setOffscreenPageLimit(2);
        TabLayout tabLayout = findViewById(R.id.mainTabLayout);
        String[] tabNames = {"支出分析", "節約状況", "予算確認"};
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> tab.setText(tabNames[position])).attach();
        if (savedInstanceState == null) viewPager.setCurrentItem(0, false);

        // 「表示」ボタンをタップしたらonClick()を呼び出す
        findViewById(R.id.btSearch).setOnClickListener(this);
        // 「予算を作成・確認」ボタンをタップしたらonClick()を呼び出す
        findViewById(R.id.btLink).setOnClickListener(this);

        // キーボードの制御（フォーカスが外れたときにキーボードを非表示にする）
        EditText etStart = findViewById(R.id.etStart);
        EditText etEnd = findViewById(R.id.etEnd);
        etStart.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(v.getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
            }
        });
        etEnd.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(v.getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
            }
        });
    }

    private void showCharacters(int stage) {
        int[] featuredImages = {
                R.drawable.midosuke,
                R.drawable.midosuke_papa,
                R.drawable.midosuke_mama,
                R.drawable.midosuke_grandparents,
                R.drawable.midosuke_papa,
                R.drawable.midosuke_grandparents,
                R.drawable.midosuke
        };
        int[] featuredDescriptions = {
                R.string.midosuke_character,
                R.string.papa_character,
                R.string.mama_character,
                R.string.grandparents_character,
                R.string.papa_character,
                R.string.grandparents_character,
                R.string.midosuke_character
        };
        int[][] companions = {
                {}, {}, {}, {},
                {R.drawable.midosuke_mama},
                {R.drawable.midosuke},
                {R.drawable.midosuke_papa, R.drawable.midosuke_mama,
                        R.drawable.midosuke_grandparents}
        };
        int[][] companionDescriptions = {
                {}, {}, {}, {},
                {R.string.mama_character},
                {R.string.midosuke_character},
                {R.string.papa_character, R.string.mama_character,
                        R.string.grandparents_character}
        };

        ImageView featured = findViewById(R.id.ivFeaturedCharacter);
        featured.setImageResource(featuredImages[stage]);
        featured.setContentDescription(getString(featuredDescriptions[stage]));

        LinearLayout companionRow = findViewById(R.id.companionRow);
        companionRow.removeAllViews();
        companionRow.setVisibility(companions[stage].length == 0 ? View.GONE : View.VISIBLE);
        for (int index = 0; index < companions[stage].length; index++) {
            ImageView character = new ImageView(this);
            character.setImageResource(companions[stage][index]);
            character.setContentDescription(getString(companionDescriptions[stage][index]));
            character.setScaleType(ImageView.ScaleType.FIT_CENTER);
            companionRow.addView(character, new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));
        }
    }

    // ボタンをタップした時に実行するメソッド
    @Override
    public void onClick(View view) {
        // クリックされたボタンを識別
        int getButton = view.getId();
        // 「表示」がクリックされたとき、表示処理用のメソッドを呼び出す
        if (getButton == R.id.btSearch) {
            clickBtSearch(view);
        }
        // 「予算を作成・確認」がクリックされたとき、画面遷移用のメソッドを呼び出す
        if (getButton == R.id.btLink) {
            clickBtnLink(view);
        }
    }

    //「表示」がクリックされたとき
    @SuppressLint("DefaultLocale")
    public void clickBtSearch(View view) {

        // 共通の検索ボタンから支出分析タブの履歴・集計を更新する。
        ViewPager2 viewPager = findViewById(R.id.mainViewPager);
        viewPager.setCurrentItem(0, false);

        // 収支の集計領域を準備する
        int sumIncome = 0;  // 収入の集計領域
        int sumExpense = 0; // 支出の集計領域

        // 最大支出の格納領域を準備する
        int maxAmount = 0;      // 最大支出の金額
        String maxTransDate = null;    // 最大支出の取引日付
        String maxSupplier = null;     // 最大支出の取引先
        String maxContent = null;      // 最大支出の内容
        String maxUse = null;          // 最大支出の用途

        // 対象期間の始まりと終わりを入力する
        EditText etStart = findViewById(R.id.etStart);     // Viewにプログラムでの変数名を割り当てる
        EditText etEnd = findViewById(R.id.etEnd);       // Viewにプログラムでの変数名を割り当てる
        String startDate = etStart.getText().toString();   // EditTextに入力した内容を文字列にして変数に渡す
        String endDate = etEnd.getText().toString();     // EditTextに入力した内容を文字列にして変数に渡す

        // ボタン押下時にフォーカスを外してキーボードを閉じる
        etStart.clearFocus();
        etEnd.clearFocus();

        // 表示用のList(fintechDataList)を用意する
        List<FintechData> fintechDataList = new ArrayList<>();

        // データの読み込み（FintechDataBase.csv → ローカルファイル LocalFintechDataBase.txt 経由）
        // ・「表示」をタップするたびに deleteFile で古いローカルファイルを削除してから読み込むため、
        //   FintechDataBase.csv の変更が常に反映される（古いデータが残らない）。
        // ・【演習用メモ】下の deleteFile の行をコメントアウトすると、ローカルファイルが削除されず残る。
        //   その場合、2回目以降の「表示」ではCSVを読み込まずローカルファイルを参照するため、
        //   CSVの更新は反映されなくなる一方、ローカルファイルに追加したデータを保持できる
        //   （データ追加機能の演習向け）。
        CsvReader parser = new CsvReader();
        String filename = "LocalFintechDataBase.txt";
        this.deleteFile(filename);
        File file = this.getFileStreamPath(filename);
        parser.readerFintechDataBase(getApplicationContext(), file.exists());

        // 読み込んだデータ(parser.fintechObjects)を1件ずつ取り出し、対象期間で絞り込んで
        // 表示用のList(fintechDataList)に入れる
        for (FintechData fdata : parser.fintechObjects) {
            // transDateがstartDateから、endDateまでの日付のデータのみListに入れる
            if (fdata.getTransDate().compareTo(startDate) >= 0) {
                if (fdata.getTransDate().compareTo(endDate) <= 0) {
                    fintechDataList.add(fdata);
                    // 収支の合計を集計する
                    if (fdata.getAmount() >= 0) {
                        sumIncome = sumIncome + fdata.getAmount();   // 収入の合計を求める
                    } else {
                        sumExpense = sumExpense + fdata.getAmount(); // 支出の合計を求める
                    }
                    // 最大支出を求める
                    if (maxAmount >= fdata.getAmount()) {
                        maxAmount = fdata.getAmount();
                        maxTransDate = fdata.getTransDate();
                        maxSupplier = fdata.getSupplier();
                        maxContent = fdata.getContent();
                        maxUse = fdata.getUse();
                    }
                }
            }
        }

        // Adapterに表示用のList(fintechDataList)を受け渡す
        List<Map<String, ?>> listData = fintechDataToMapList(fintechDataList);  // Adapterに渡す形式のlist型変数の宣言と初期化
        SimpleAdapter adapter = new SimpleAdapter(                  // ()内で指定した内容のAdapterを生成する
                MainActivity.this,
                listData,                                           // ListView用に自作したレイアウトにFintechDataのどの項目を表示するかを指定する
                R.layout.custom_list_layout,                        // 自作したレイアウト名
                new String[]{"transDate", "content", "amount"},     // 表示するFintechDataの項目を指定
                new int[]{R.id.tvList1, R.id.tvList2, R.id.tvList3} // 自作したレイアウトのViewのidを指定
        );

        // Adapterの内容をlistViewに表示する
        ListView lvHistoricalData = findViewById(R.id.lvHistoricalData);//Viewにプログラムでの変数名を割り当てる
        lvHistoricalData.setAdapter(adapter);   //Adapterの内容をlvHistoricalDataに表示する

        // 収入の合計を出力する
        TextView tvIncome = findViewById(R.id.tvIncome);
        tvIncome.setText(String.format("%,d", sumIncome));

        // 支出の合計を出力する
        TextView tvExpense = findViewById(R.id.tvExpense);
        tvExpense.setText(String.format("%,d", sumExpense));

        // 最大支出を表示する（各要素を紐づけ→値を反映）
        TextView tvMaxTransDate = findViewById(R.id.tvMaxTransDate);
        TextView tvMaxSupplier = findViewById(R.id.tvMaxSupplier);
        TextView tvMaxContent = findViewById(R.id.tvMaxContent);
        TextView tvMaxUse = findViewById(R.id.tvMaxUse);
        TextView tvMaxAmount = findViewById(R.id.tvMaxAmount);

        tvMaxTransDate.setText(maxTransDate);
        tvMaxSupplier.setText(maxSupplier);
        tvMaxContent.setText(maxContent);
        tvMaxUse.setText(maxUse);
        tvMaxAmount.setText(String.format("%,d", maxAmount));
    }

    //「予算を作成・確認」がクリックされたとき
    public void clickBtnLink(View view) {
        Intent intent = new Intent(this, Main2Activity.class);  //インテントの作成

        // 遷移先で表示するため、遷移ボタンのボタン名を取得しintentに格納する
        TextView tv = (TextView) view;
        String buttonName = tv.getText().toString();
        intent.putExtra("ButtonName",buttonName);
        intent.putExtra("UserId", getIntent().getStringExtra("UserId"));

        startActivity(intent); //画面遷移
    }

    // Adapterに渡す形式のlist型変数の宣言と初期化
    private List<Map<String, ?>> fintechDataToMapList(List<FintechData> fintechDataList) {
        List<Map<String, ?>> data = new ArrayList<>();
        for (FintechData fintechData : fintechDataList) {
            data.add(fintechDataToMap(fintechData));
        }
        return data;
    }

    // Adapterに渡す形式のlist型変数の宣言と初期化（詳細）
    @SuppressLint("DefaultLocale")
    private Map<String, ?> fintechDataToMap(FintechData fintechData) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", fintechData.getId());
        map.put("transDate", fintechData.getTransDate());
        map.put("transTime", fintechData.getTransTime());
        map.put("service", fintechData.getService());
        map.put("category", fintechData.getCategory());
        map.put("supplier", fintechData.getSupplier());
        map.put("content", fintechData.getContent());
        map.put("use", fintechData.getUse());
        map.put("amount", String.format("%,d", fintechData.getAmount()));
        map.put("balance", String.format("%,d", fintechData.getBalance()));
        return map;
    }
}
