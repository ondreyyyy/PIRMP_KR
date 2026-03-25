package com.example.kursach.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.kursach.R;

public class LoginFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login, container, false);
        EditText editLogin = view.findViewById(R.id.editLogin);
        EditText editPassword = view.findViewById(R.id.editPassword);
        Button btnLogin = view.findViewById(R.id.btnLogin);
        btnLogin.setOnClickListener(v -> {
            String login = editLogin.getText().toString();
            String password = editPassword.getText().toString();
            if (TextUtils.isEmpty(login) || TextUtils.isEmpty(password)) {
                Toast.makeText(getContext(), "Введите логин и пароль", Toast.LENGTH_SHORT).show();
            } else if (login.equals("admin") && password.equals("admin")) {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).setAdminMode(true);
                    ((MainActivity) getActivity()).openFragment(new AdminFragment());
                }
            } else {
                Toast.makeText(getContext(), "Неверный логин или пароль", Toast.LENGTH_SHORT).show();
            }
        });
        return view;
    }
}
