package jp.co.jri.internship.fintech_sample1;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        // TabLayoutとViewPager2を取得
        TabLayout tabLayout =
                findViewById(R.id.mainTabLayout);

        ViewPager2 viewPager =
                findViewById(R.id.mainViewPager);

        // Adapterを設定
        MainPagerAdapter adapter =
                new MainPagerAdapter(this);

        viewPager.setAdapter(adapter);

        // タブの名前
        String[] tabNames = {
                "支出分析",
                "節約状況",
                "予算確認"
        };

        // タブとViewPager2を連携
        new TabLayoutMediator(
                tabLayout,
                viewPager,
                (tab, position) ->
                        tab.setText(tabNames[position])
        ).attach();

        // スワイプを有効にする
        viewPager.setUserInputEnabled(true);

        // 3タブの画面を保持する
        viewPager.setOffscreenPageLimit(2);

        // 初回起動時はTab1を表示
        if (savedInstanceState == null) {
            viewPager.setCurrentItem(0, false);
        }
    }
}
