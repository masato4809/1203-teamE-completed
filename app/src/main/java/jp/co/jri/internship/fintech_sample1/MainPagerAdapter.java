package jp.co.jri.internship.fintech_sample1;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class MainPagerAdapter extends FragmentStateAdapter {

    public MainPagerAdapter(
            @NonNull FragmentActivity activity) {

        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {

        switch (position) {

            case 0:
                return new ExpenseFragment();

            case 1:
                return new SavingFragment();

            case 2:
                return new BudgetFragment();

            default:
                throw new IllegalArgumentException(
                        "Invalid position: " + position);
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
