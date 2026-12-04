package jp.co.jri.internship.fintech_sample1;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

public class ExpenseFragment extends Fragment {

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_expense,
                container,
                false);

        int consecutiveDays = requireActivity().getIntent().getIntExtra("ConsecutiveDays", 0);
        TextView loginStatus = view.findViewById(R.id.tvLoginStatus);
        loginStatus.setText(getString(R.string.login_status, consecutiveDays));

        return view;
    }
}
