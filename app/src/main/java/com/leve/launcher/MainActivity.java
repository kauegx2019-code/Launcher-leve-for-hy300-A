package com.leve.launcher;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends Activity {

    private static class App {
        final String label;
        final Intent intent;

        App(String label, Intent intent) {
            this.label = label;
            this.intent = intent;
        }
    }

    private static final String[] VIDEO_PACKAGES = {
            "com.teamsmart.videomanager.tv",
            "com.liskovsoft.smarttubetv.beta",
            "com.google.android.youtube.tv",
            "com.google.android.youtube"
    };

    private final List<App> apps = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private final List<String> labels = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        findViewById(R.id.card_video).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openVideo();
            }
        });
        findViewById(R.id.card_hdmi).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHdmi();
            }
        });
        findViewById(R.id.card_settings).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openSettings();
            }
        });

        ListView list = (ListView) findViewById(R.id.list);
        adapter = new ArrayAdapter<>(this, R.layout.item_app, R.id.label, labels);
        list.setAdapter(adapter);
        list.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(android.widget.AdapterView<?> parent, View view,
                                    int position, long id) {
                if (position >= 0 && position < apps.size()) {
                    start(apps.get(position).intent);
                }
            }
        });

        findViewById(R.id.card_video).requestFocus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadApps();
    }

    @Override
    public void onBackPressed() {
        // Na tela inicial o Voltar nao faz nada: a launcher nao fecha.
    }

    private void loadApps() {
        PackageManager pm = getPackageManager();
        Set<String> seen = new HashSet<>();
        apps.clear();

        String[] categories = {Intent.CATEGORY_LAUNCHER, Intent.CATEGORY_LEANBACK_LAUNCHER};
        for (String category : categories) {
            Intent query = new Intent(Intent.ACTION_MAIN).addCategory(category);
            List<ResolveInfo> found = pm.queryIntentActivities(query, 0);
            for (ResolveInfo ri : found) {
                String pkg = ri.activityInfo.packageName;
                if (pkg.equals(getPackageName()) || !seen.add(pkg)) {
                    continue;
                }
                Intent launch = new Intent(Intent.ACTION_MAIN)
                        .addCategory(category)
                        .setClassName(pkg, ri.activityInfo.name)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                apps.add(new App(String.valueOf(ri.loadLabel(pm)), launch));
            }
        }

        Collections.sort(apps, new Comparator<App>() {
            @Override
            public int compare(App a, App b) {
                return a.label.compareToIgnoreCase(b.label);
            }
        });

        labels.clear();
        for (App app : apps) {
            labels.add(app.label);
        }
        adapter.notifyDataSetChanged();
    }

    private void openVideo() {
        PackageManager pm = getPackageManager();
        for (String pkg : VIDEO_PACKAGES) {
            Intent intent = pm.getLeanbackLaunchIntentForPackage(pkg);
            if (intent == null) {
                intent = pm.getLaunchIntentForPackage(pkg);
            }
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                if (start(intent)) {
                    return;
                }
            }
        }
        toast("SmartTube/YouTube nao instalado");
    }

    private void openHdmi() {
        Intent intent = new Intent(Intent.ACTION_MAIN)
                .setComponent(new ComponentName("com.softwinner.awlivetv",
                        "com.softwinner.awlivetv.MainActivity"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (!start(intent)) {
            toast("Entrada HDMI indisponivel neste aparelho");
        }
    }

    private void openSettings() {
        Intent intent = new Intent(Settings.ACTION_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (!start(intent)) {
            toast("Nao foi possivel abrir as configuracoes");
        }
    }

    private boolean start(Intent intent) {
        try {
            startActivity(intent);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
