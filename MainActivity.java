Java

package pt.calendariodeturnos;

import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.time.*;
import java.time.format.TextStyle;
import java.util.*;

public class MainActivity extends Activity {

    private Calendar shown = Calendar.getInstance();

    private LinearLayout root, calendarGrid, legend, calendarCard;
    private TextView monthTitle, selectedInfo, dailyPanel;
    private Button toggleButton;

    private boolean dailyMode = false;

    private final Map<String,Integer> overrides = new HashMap<>();

    private final String[] shifts = {
        "Dia","Dia","Tarde","Noite","Folga","Folga"
    };

    private final int[] colors = {
        0xFFFFD66B,0xFFFFD66B,0xFFFFB36B,
        0xFF9BC5E8,0xFFB7DDB8,0xFFB7DDB8
    };

    private final int[] labelColors = {
        0xFFFFD66B,0xFFFFB36B,0xFF9BC5E8,0xFFB7DDB8
    };

    private final LocalDate anchor = LocalDate.of(2026,12,4);
    private LocalDate selected = LocalDate.now();

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        for (String k : getPreferences(0).getAll().keySet()) {
            overrides.put(k, getPreferences(0).getInt(k, -1));
        }

        shown.set(2026, Calendar.DECEMBER, 1);
        build();
    }

    private int shiftIndex(LocalDate d) {
        String key = d.toString();

        if (overrides.containsKey(key)) {
            return overrides.get(key);
        }

        long delta = java.time.temporal.ChronoUnit.DAYS.between(anchor,d);
        return Math.floorMod((int)delta,6);
    }

    private String shiftName(LocalDate d) {
        return shifts[shiftIndex(d)];
    }

    private int shiftColor(LocalDate d) {
        int i = shiftIndex(d);

        if (i==0 || i==1) return colors[0];
        if (i==2) return colors[2];
        if (i==3) return colors[3];

        return colors[4];
    }

    private GradientDrawable bg(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radius);
        return g;
    }

    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);

        if (bold) {
            t.setTypeface(null,Typeface.BOLD);
        }

        return t;
    }

    private void build() {

        ScrollView scroll = new ScrollView(this);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18,18,18,22);
        root.setBackgroundColor(0xFFF5F7F8);

        scroll.addView(root);
        setContentView(scroll);

        TextView title = text(
            "Calendário de Turnos",24,0xFF173B50,true
        );
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = text(
            "Ciclo: Dia · Dia · Tarde · Noite · Folga · Folga",
            13,0xFF52636D,false
        );
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0,6,0,18);
        root.addView(subtitle);

        // Navegação
        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(0,8,0,12);

        Button prev = new Button(this);
        prev.setText("‹");

        Button next = new Button(this);
        next.setText("›");

        monthTitle = text("",19,0xFF173B50,true);
        monthTitle.setGravity(Gravity.CENTER);

        nav.addView(prev,new LinearLayout.LayoutParams(58,52));
        nav.addView(monthTitle,new LinearLayout.LayoutParams(0,52,1));
        nav.addView(next,new LinearLayout.LayoutParams(58,52));

        root.addView(nav);

        prev.setOnClickListener(v -> {
            if (dailyMode) {
                selected = selected.minusDays(1);
                updateShownMonth();
            } else {
                shown.add(Calendar.MONTH,-1);
            }
            render();
        });

        next.setOnClickListener(v -> {
            if (dailyMode) {
                selected = selected.plusDays(1);
                updateShownMonth();
            } else {
                shown.add(Calendar.MONTH,1);
            }
            render();
        });

        // Botão para alternar entre mensal e diário
        toggleButton = new Button(this);
        root.addView(toggleButton);

        toggleButton.setOnClickListener(v -> {
            dailyMode = !dailyMode;
            render();
        });

        // Informação do dia selecionado, agora acima do calendário
        selectedInfo = text("",17,0xFF173B50,true);
        selectedInfo.setPadding(4,18,4,14);
        selectedInfo.setGravity(Gravity.CENTER);
        root.addView(selectedInfo);

        // Calendário mensal
        calendarCard = new LinearLayout(this);
        calendarCard.setOrientation(LinearLayout.VERTICAL);
        calendarCard.setPadding(8,10,8,10);
        calendarCard.setBackground(bg(Color.WHITE,22));
        root.addView(calendarCard);

        String[] days = {"Seg","Ter","Qua","Qui","Sex","Sáb","Dom"};

        LinearLayout week = new LinearLayout(this);

        for (String d : days) {
            TextView tv = text(d,12,0xFF667780,true);
            tv.setGravity(Gravity.CENTER);
            week.addView(tv,new LinearLayout.LayoutParams(0,38,1));
        }

        calendarCard.addView(week);

        calendarGrid = new LinearLayout(this);
        calendarGrid.setOrientation(LinearLayout.VERTICAL);
        calendarCard.addView(calendarGrid);

        // Vista diária
        dailyPanel = text("",23,0xFF24343C,true);
        dailyPanel.setGravity(Gravity.CENTER);
        dailyPanel.setPadding(12,30,12,30);
        dailyPanel.setMinHeight(230);
        dailyPanel.setBackground(bg(Color.WHITE,22));
        root.addView(dailyPanel);

        dailyPanel.setOnClickListener(v -> showEdit(selected));

        TextView hint = text(
            "Toca num dia para alterar manualmente o turno. " +
            "A alteração fica guardada neste telemóvel.",
            12,0xFF52636D,false
        );
        hint.setPadding(4,16,4,16);
        root.addView(hint);

        TextView legendTitle = text(
            "Legenda",15,0xFF173B50,true
        );
        root.addView(legendTitle);

        legend = new LinearLayout(this);
        legend.setOrientation(LinearLayout.VERTICAL);
        legend.setPadding(0,6,0,0);
        root.addView(legend);

        render();
    }

    private void updateShownMonth() {
        shown.set(
            selected.getYear(),
            selected.getMonthValue()-1,
            1
        );
    }

    private void render() {

        Locale locale = new Locale("pt","PT");

        if (dailyMode) {
            monthTitle.setText(
                selected.getMonth().getDisplayName(
                    TextStyle.FULL,locale
                ) + " " + selected.getYear()
            );

            toggleButton.setText("Ver calendário mensal");

            selectedInfo.setText("Vista diária");

            calendarCard.setVisibility(View.GONE);
            dailyPanel.setVisibility(View.VISIBLE);

            String dayName = selected.getDayOfWeek()
                .getDisplayName(TextStyle.FULL,locale);

            String dateText = selected.getDayOfMonth() +
                " de " +
                selected.getMonth().getDisplayName(TextStyle.FULL,locale) +
                " de " + selected.getYear();

            dailyPanel.setText(
                dayName.toUpperCase(locale) +
                "\n\n" +
                dateText +
                "\n\n" +
                shiftName(selected).toUpperCase(locale) +
                "\n\nToca para alterar o turno"
            );

            dailyPanel.setBackground(
                bg(shiftColor(selected),22)
            );

        } else {

            monthTitle.setText(
                new java.text.SimpleDateFormat(
                    "MMMM yyyy",locale
                ).format(shown.getTime())
            );

            toggleButton.setText("Ver calendário diário");

            selectedInfo.setText(
                "Dia selecionado: " +
                selected.toString() +
                " — " + shiftName(selected)
            );

            calendarCard.setVisibility(View.VISIBLE);
            dailyPanel.setVisibility(View.GONE);

            renderMonth();
        }

        renderLegend();
    }

    private void renderMonth() {

        int year = shown.get(Calendar.YEAR);
        int month = shown.get(Calendar.MONTH);

        calendarGrid.removeAllViews();

        LocalDate first = LocalDate.of(year,month+1,1);

        int offset = first.getDayOfWeek().getValue()-1;
        int count = first.lengthOfMonth();
        int cells = ((offset+count+6)/7)*7;

        for (int r=0; r<cells/7; r++) {

            LinearLayout row = new LinearLayout(this);

            for (int c=0; c<7; c++) {

                int n = r*7+c-offset;

                FrameLayout cell = new FrameLayout(this);

                LinearLayout.LayoutParams lp =
                    new LinearLayout.LayoutParams(0,62,1);

                lp.setMargins(2,2,2,2);
                row.addView(cell,lp);

                if (n>=1 && n<=count) {

                    LocalDate date =
                        LocalDate.of(year,month+1,n);

                    TextView tv = text(
                        String.valueOf(n)+"\n"+shiftName(date),
                        11,0xFF24343C,true
                    );

                    tv.setGravity(Gravity.CENTER);
                    tv.setBackground(
                        bg(shiftColor(date),12)
                    );

                    if (date.equals(selected)) {
                        GradientDrawable outline =
                            bg(shiftColor(date),12);

                        outline.setStroke(4,0xFF245A78);
                        tv.setBackground(outline);
                    }

                    cell.addView(
                        tv,
                        new FrameLayout.LayoutParams(-1,-1)
                    );

                    tv.setOnClickListener(v -> {
                        selected = date;
                        updateShownMonth();
                        showEdit(date);
                        render();
                    });
                }
            }

            calendarGrid.addView(row);
        }
    }

    private void renderLegend() {

        legend.removeAllViews();

        String[] names = {
            "Dia","Tarde","Noite","Folga"
        };

        for (int i=0; i<names.length; i++) {

            TextView t = text(
                "   "+names[i],13,0xFF24343C,true
            );

            t.setPadding(8,6,8,6);
            t.setBackground(
                bg(labelColors[i],14)
            );

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-2,-2);

            p.setMargins(0,3,0,3);
            legend.addView(t,p);
        }
    }

    private void showEdit(LocalDate date) {

        final String[] options = {
            "Automático (ciclo)",
            "Dia",
            "Tarde",
            "Noite",
            "Folga"
        };

        int current = overrides.containsKey(date.toString())
            ? overrides.get(date.toString()) : -1;

        int checked = current<0 ? 0 :
            (current<=1 ? 1 :
            current==2 ? 2 :
            current==3 ? 3 : 4);

        new AlertDialog.Builder(this)
            .setTitle("Alterar "+date.toString())
            .setSingleChoiceItems(options,checked,(dialog,which)->{

                if (which==0) {
                    overrides.remove(date.toString());

                    getPreferences(0).edit()
                        .remove(date.toString()).apply();

                } else {

                    int idx = which==1 ? 0 :
                        which==2 ? 2 :
                        which==3 ? 3 : 4;

                    overrides.put(date.toString(),idx);

                    getPreferences(0).edit()
                        .putInt(date.toString(),idx).apply();
                }

                dialog.dismiss();
                render();

            })
            .setNegativeButton("Cancelar",null)
            .show();
    }
}
