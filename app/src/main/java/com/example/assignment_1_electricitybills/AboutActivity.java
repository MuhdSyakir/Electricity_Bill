package com.example.assignment_1_electricitybills;

import android.os.Bundle;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        TextView textGithubLink = findViewById(R.id.textViewGithubLink);
        textGithubLink.setText(Html.fromHtml(getString(R.string.github_url_html), Html.FROM_HTML_MODE_LEGACY));
        textGithubLink.setMovementMethod(LinkMovementMethod.getInstance());

        Button buttonBack = findViewById(R.id.buttonBackAbout);
        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}