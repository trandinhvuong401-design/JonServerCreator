
package com.jonserver.creator;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.view.ViewGroup;

public class MainActivity extends Activity {

    private TextView status;
    private Spinner edition;
    private EditText port, ram, players;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(25, 30, 25, 25);
        root.setBackgroundColor(Color.rgb(16, 23, 19));

        TextView title = new TextView(this);
        title.setText("JONSERVER CREATOR");
        title.setTextSize(26);
        title.setTextColor(Color.rgb(98, 217, 139));
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("MINECRAFT SERVER MANAGER");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle);

        status = new TextView(this);
        status.setText("\n● SERVER OFFLINE\n");
        status.setTextColor(Color.YELLOW);
        status.setTextSize(18);
        root.addView(status);

        addLabel(root, "CHỌN LOẠI SERVER");

        edition = new Spinner(this);
        String[] types = {"Minecraft Java", "Minecraft Bedrock"};

        edition.setAdapter(new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            types
        ));

        root.addView(edition);

        port = addInput(root, "Cổng server", "25565");
        players = addInput(root, "Số người chơi", "10");
        ram = addInput(root, "RAM (MB)", "2048");

        Button start = createButton("START SERVER");
        root.addView(start);

        start.setOnClickListener(v -> {
            Intent intent = new Intent(
                this,
                ServerService.class
            );

            intent.setAction(ServerService.ACTION_START);

            String type = edition.getSelectedItem().toString();

            intent.putExtra(
                "edition",
                type.contains("Java") ? "Java" : "Bedrock"
            );

            intent.putExtra("port", getNumber(port, 25565));
            intent.putExtra("players", getNumber(players, 10));
            intent.putExtra("ram", getNumber(ram, 2048));

            if (android.os.Build.VERSION.SDK_INT >= 26) {
                startForegroundService(intent);
            } else {
                startService(intent);
            }

            status.setText("● ĐANG KIỂM TRA SERVER...");
            status.setTextColor(Color.YELLOW);
        });

        Button stop = createButton("STOP SERVER");
        root.addView(stop);

        stop.setOnClickListener(v -> {
            Intent intent = new Intent(
                this,
                ServerService.class
            );

            intent.setAction(ServerService.ACTION_STOP);
            startService(intent);

            status.setText("● SERVER OFFLINE");
            status.setTextColor(Color.YELLOW);
        });

        TextView footer = new TextView(this);
        footer.setText(
            "\nJonServer Creator v1.0 Alpha\n" +
            "Android Minecraft Server Manager"
        );

        footer.setTextColor(Color.GRAY);
        footer.setGravity(Gravity.CENTER);

        root.addView(footer);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);

        setContentView(scroll);
    }

    private void addLabel(LinearLayout root, String value) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(Color.rgb(98, 217, 139));
        text.setPadding(0, 20, 0, 5);
        root.addView(text);
    }

    private EditText addInput(
        LinearLayout root,
        String hint,
        String value
    ) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setText(value);
        input.setSingleLine(true);
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);

        root.addView(input);

        return input;
    }

    private Button createButton(String name) {
        Button button = new Button(this);
        button.setText(name);
        button.setTextColor(Color.BLACK);
        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(98, 217, 139)
            )
        );

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );

        params.topMargin = 15;
        button.setLayoutParams(params);

        return button;
    }

    private int getNumber(EditText input, int fallback) {
        try {
            return Math.max(1, Integer.parseInt(
                input.getText().toString().trim()
            ));
        } catch (Exception e) {
            return fallback;
        }
    }
}
