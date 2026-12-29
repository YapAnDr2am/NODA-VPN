package com.noda.vpn;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(10, 15, 48);
    private final int panel = Color.rgb(27, 33, 78);
    private final int blue = Color.rgb(55, 119, 255);
    private String category = "Обычные";
    private String selected = "Авто";
    private LinearLayout serverList;
    private TextView status;

    private static class Server {
        String flag, name, protocol, ping, category;
        Server(String f, String n, String p, String ms, String c) {
            flag=f; name=n; protocol=p; ping=ms; category=c;
        }
    }

    private final List<Server> servers = new ArrayList<>();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        seedServers();
        render();
    }

    private void seedServers() {
        // Демонстрационные записи. Реальные серверы будут загружаться из подписки.
        servers.add(new Server("🇫🇮", "Финляндия", "VLESS", "—", "Обычные"));
        servers.add(new Server("🇫🇷", "Франция", "VLESS", "—", "Обычные"));
        servers.add(new Server("🇩🇪", "Германия", "VLESS", "—", "Обычные"));
        servers.add(new Server("🇵🇱", "Польша", "VLESS", "—", "Обычные"));
        servers.add(new Server("🇫🇮", "Финляндия | Б/С", "VLESS / XHTTP", "—", "Б/С"));
        servers.add(new Server("🇫🇷", "Франция | Б/С", "VLESS / XHTTP", "—", "Б/С"));
        servers.add(new Server("🇳🇱", "Нидерланды | Б/С", "VLESS / XHTTP", "—", "Б/С"));
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private GradientDrawableLike rounded(int color) {
        return new GradientDrawableLike(color);
    }

    private void render() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(20), dp(20), dp(20));
        page.setBackgroundColor(bg);
        scroll.addView(page);

        LinearLayout header = row();
        TextView logo = text("N", 38, blue, true);
        TextView title = text(" NODA VPN", 25, Color.WHITE, true);
        header.addView(logo); header.addView(title);
        TextView gear = text("⚙", 28, Color.WHITE, false);
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(-2,-2);
        gp.gravity = Gravity.RIGHT; gp.weight = 1;
        gear.setGravity(Gravity.RIGHT);
        header.addView(gear, gp);
        page.addView(header);

        TextView power = text("⏻\n", 62, Color.WHITE, true);
        power.setGravity(Gravity.CENTER);
        power.setPadding(0, dp(36), 0, 0);
        page.addView(power);
        status = text("Отключено", 18, 0xFF9EADE0, true);
        status.setGravity(Gravity.CENTER);
        page.addView(status);
        TextView hint = text("Нажмите, чтобы подключиться", 14, 0xFF9EADE0, false);
        hint.setGravity(Gravity.CENTER);
        page.addView(hint);
        TextView unavailable = text("\nПодключение появится после интеграции VPN-движка", 12, 0xFF9EADE0, false);
        unavailable.setGravity(Gravity.CENTER);
        page.addView(unavailable);

        TextView chosen = text("\nВыбранный сервер\n" + selected + "  ›", 17, Color.WHITE, true);
        chosen.setPadding(dp(16),dp(15),dp(16),dp(15));
        chosen.setBackground(rounded(panel).drawable);
        page.addView(chosen);

        LinearLayout tabs = row();
        for (String tab : new String[]{"Обычные", "Б/С", "Авто"}) {
            TextView b = text(tab, 15, Color.WHITE, true);
            b.setGravity(Gravity.CENTER);
            b.setPadding(dp(12),dp(13),dp(12),dp(13));
            b.setBackground(rounded(tab.equals(category) ? blue : panel).drawable);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,-2,1);
            lp.setMargins(dp(3),dp(12),dp(3),dp(12));
            tabs.addView(b,lp);
            b.setOnClickListener(v -> {
                if (tab.equals("Авто")) { selected = "Авто"; category = "Авто"; }
                else category = tab;
                render();
            });
        }
        page.addView(tabs);

        serverList = new LinearLayout(this);
        serverList.setOrientation(LinearLayout.VERTICAL);
        if (!category.equals("Авто")) {
            for (Server s : servers) if (s.category.equals(category)) addServer(s);
        } else {
            addServer(new Server("🌐", "Авто — автоматический выбор", "NODA", "—", "Авто"));
        }
        page.addView(serverList);

        TextView footer = text("\nПодписка NodaVPN будет подключена на следующем этапе.", 12, 0xFF9EADE0, false);
        footer.setGravity(Gravity.CENTER);
        page.addView(footer);
        setContentView(scroll);
    }

    private void addServer(Server s) {
        TextView item = text(s.flag + "   " + s.name + "\n       " + s.protocol + "     " + s.ping, 15, Color.WHITE, true);
        item.setPadding(dp(14),dp(17),dp(14),dp(17));
        item.setBackground(rounded(panel).drawable);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,dp(4),0,dp(4));
        serverList.addView(item,lp);
        item.setOnClickListener(v -> {
            selected = s.name;
            Toast.makeText(this, "Выбран сервер: " + selected, Toast.LENGTH_SHORT).show();
            render();
        });
    }

    private LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }
    private int dp(int x) { return (int)(x * getResources().getDisplayMetrics().density + 0.5f); }

    private static class GradientDrawableLike {
        android.graphics.drawable.GradientDrawable drawable;
        GradientDrawableLike(int color) {
            drawable = new android.graphics.drawable.GradientDrawable();
            drawable.setColor(color);
            drawable.setCornerRadius(28);
        }
    }
}
