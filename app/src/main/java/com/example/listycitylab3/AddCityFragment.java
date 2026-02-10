package com.example.listycitylab3;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

public class AddCityFragment extends DialogFragment {

    private static final String ARG_CITY = "city";
    private static final String ARG_POS = "pos";

    interface AddCityDialogListener {
        void addCity(City city);
        void editCity(int position, String newName, String newProvince);
    }

    private AddCityDialogListener listener;

    // newInstance + Bundle
    public static AddCityFragment newInstance(City city, int position) {
        Bundle args = new Bundle();
        args.putSerializable(ARG_CITY, city);
        args.putInt(ARG_POS, position);

        AddCityFragment fragment = new AddCityFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof AddCityDialogListener) {
            listener = (AddCityDialogListener) context;
        } else {
            throw new RuntimeException(context + " must implement AddCityDialogListener");
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.fragment_add_city, null);
        EditText editCityName = view.findViewById(R.id.edit_text_city_text);
        EditText editProvinceName = view.findViewById(R.id.edit_text_province_text);

        // used GPT about how to go about the updates in real time.
        City cityToEdit = null;
        int position = -1;

        Bundle args = getArguments();
        if (args != null) {
            cityToEdit = (City) args.getSerializable(ARG_CITY);
            position = args.getInt(ARG_POS, -1);
        }

        if (cityToEdit != null) {
            editCityName.setText(cityToEdit.getName());
            editProvinceName.setText(cityToEdit.getProvince());
        } else {
            editCityName.setText("");
            editProvinceName.setText("");
        }

        String title = (cityToEdit == null) ? "Add a city" : "Edit city";
        String positive = (cityToEdit == null) ? "Add" : "OK";

        int finalPosition = position;
        City finalCityToEdit = cityToEdit;

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        return builder
                .setView(view)
                .setTitle(title)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(positive, (dialog, which) -> {
                    String cityName = editCityName.getText().toString();
                    String provinceName = editProvinceName.getText().toString();

                    if (finalCityToEdit == null) {
                        // ADD mode
                        listener.addCity(new City(cityName, provinceName));
                    } else {
                        listener.editCity(finalPosition, cityName, provinceName);
                    }
                })
                .create();
    }
}
