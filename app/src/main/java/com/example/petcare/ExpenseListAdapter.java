package com.example.petcare;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.List;
import java.util.Locale;

public class ExpenseListAdapter extends ArrayAdapter<Expense> {

    public ExpenseListAdapter(Context context, List<Expense> expenses) {
        super(context, 0, expenses);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_expense_row, parent, false);
        }

        Expense e = getItem(position);

        TextView title = convertView.findViewById(R.id.expenseTitle);
        TextView category = convertView.findViewById(R.id.expenseCategory);
        TextView date = convertView.findViewById(R.id.expenseDate);
        TextView amount = convertView.findViewById(R.id.expenseAmount);

        if (e != null) {

            title.setText(e.getTitle());
            category.setText(e.getCategory());
            date.setText(e.getDate());
            amount.setText(String.format(Locale.US, "Rs. %.2f", e.getAmount()));
        }

        return convertView;
    }
}