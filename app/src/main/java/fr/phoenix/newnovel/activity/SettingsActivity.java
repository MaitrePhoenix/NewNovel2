package fr.phoenix.newnovel.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import fr.phoenix.newnovel.ListSiteTrad;
import fr.phoenix.newnovel.R;
import fr.phoenix.newnovel.adapter.SiteTradOptionAdapter;
import fr.phoenix.newnovel.storage.SettingsManager;

public class SettingsActivity extends AppCompatActivity implements View.OnClickListener, TextWatcher {
    private SiteTradOptionAdapter siteTradOptionAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        RecyclerView recyclerView = findViewById(R.id.listSiteTradExclu);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        siteTradOptionAdapter = new SiteTradOptionAdapter(ListSiteTrad.listSiteTrad);
        recyclerView.setAdapter(siteTradOptionAdapter);

        EditText textSizeLecture = findViewById(R.id.inputSizeTexteLecture);
        textSizeLecture.setText(String.valueOf(SettingsManager.getTextLectureSize(this)));
        textSizeLecture.addTextChangedListener(this);

        findViewById(R.id.boutonListFavoris).setOnClickListener(this);
        findViewById(R.id.boutonListeNovel).setOnClickListener(this);
        findViewById(R.id.boutonListTelechargement).setOnClickListener(this);
        findViewById(R.id.boutonDiscord).setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.boutonListeNovel) {
            finish();
            overridePendingTransition(0, 0);
        }
        else if (v.getId() == R.id.boutonListFavoris) {
            finish();
            Intent intent = new Intent(this, ListFavoriActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        }
        else if (v.getId() == R.id.boutonListTelechargement) {
            finish();
            Intent intent = new Intent(this, ListDownloadActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        } else if (v.getId() == R.id.boutonDiscord) {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://discord.gg/BjpmmFAhGB"));
            startActivity(browserIntent);
        }
    }

    @Override
    public void afterTextChanged(Editable s) {
        try {
            int size = Integer.parseInt(s.toString());
            SettingsManager.setTextLectureSize(this, size);
        } catch (NumberFormatException ignored) {}
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {}
}