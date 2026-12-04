package jp.co.jri.internship.fintech_sample1;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class Main2Activity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // レイアウト（activity_main2.xml）を表示する
        setContentView(R.layout.activity_main2);
        AppBrand.showInActionBar(this);
        findViewById(R.id.btLogout).setOnClickListener(v -> SessionNavigation.logout(this));

        // intentに格納されている遷移元のボタン名（buttonName）を受け取る
        Intent intent = getIntent();
        String buttonName = intent.getStringExtra("ButtonName");

        // アダプタ(TapPagerAdapter)を用いてタブ切り替え時のViewPager2の内容表示を制御する.
        // 遷移元のボタン名（buttonName）もアダプタに受け渡す
        ViewPager2 pager = (ViewPager2)findViewById(R.id.pager);
        TapPagerAdapter adapter = new TapPagerAdapter(this, buttonName,
                intent.getStringExtra("UserId"));
        pager.setAdapter(adapter);

        // TabLayoutとViewPager2を関連付ける（押下されたタブと内容表示を関連付ける）
        TabLayout tabs = (TabLayout)findViewById(R.id.tab_layout);
        String[] tabNames = {
                "全体予算",
                "カテゴリー別予算"
        };

        new TabLayoutMediator(
                tabs,
                pager,
                (tab, position) -> {
                    if (position == 0) {
                        tab.setText("全体予算");
                    } else if (position == 1) {
                        tab.setText("カテゴリー別予算");
                    } else if (position == 2) {
                        tab.setText("予算");
                    } else {
                        tab.setText("TAB" + (position + 1));
                    }
                }
        ).attach();
    }
}

