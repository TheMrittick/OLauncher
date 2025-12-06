// Minimal Android Launcher in Java
// This version sorts the app list alphabetically and keeps clicks correct.

package com.example.olauncher;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ListView listView;
    private List<ApplicationInfo> apps;
    private PackageManager pm;

    // New: helper class to pair app name with ApplicationInfo
    private static class AppEntry implements Comparable<AppEntry> {
        String name;
        ApplicationInfo info;

        AppEntry(String name, ApplicationInfo info) {
            this.name = name;
            this.info = info;
        }

        @Override
        public int compareTo(AppEntry other) {
            return this.name.compareToIgnoreCase(other.name);
        }
    }

    private List<AppEntry> appEntries;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Create a simple ListView
        listView = new ListView(this);
        setContentView(listView);

        pm = getPackageManager();
        apps = pm.getInstalledApplications(0);

        // Build the list of AppEntry objects
        appEntries = new ArrayList<>();
        for (ApplicationInfo appInfo : apps) {

            if ((appInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0
                    && (appInfo.flags & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0) {
                // Pure system app — skip it
                continue;
            }


            String name = appInfo.loadLabel(pm).toString();
            appEntries.add(new AppEntry(name, appInfo));
        }

        // Sort alphabetically
        Collections.sort(appEntries);

        // Extract app names for the ListView
        List<String> appNames = new ArrayList<>();
        for (AppEntry entry : appEntries) {
            appNames.add(entry.name);
        }

        // Set adapter
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                appNames
        );
        listView.setAdapter(adapter);

        // Set click listener
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                ApplicationInfo appInfo = appEntries.get(position).info;
                Intent launchIntent = pm.getLaunchIntentForPackage(appInfo.packageName);
                try {
                    if (launchIntent != null) {
                        startActivity(launchIntent);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
}

