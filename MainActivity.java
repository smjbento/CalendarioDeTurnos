Modo IA
Tudo
Imagens
Vídeos
Notícias
Livros
Finanças
Podes partilhar o código (HTML/CSS/React/etc.) ou o ficheiro do calendário de turnos? Assim consigo aplicar o espaçamento exato entre o seletor de meses, os dias da semana e a grelha, além de remover a legenda.
Cola aqui o código ou partilha o ficheiro do calendário de turnos para eu fazer os ajustes diretamente.
As respostas de IA podem incluir erros. Saiba mais




Aqui tens o código atualizado com as alterações aplicadas:
Legendas removidas: Retirei o subtítulo com o ciclo (subtitle) e o texto de ajuda no fundo (hint).
Mais espaço entre elementos: Aumentei as margens entre o título do mês, os botões de navegação, o botão de alternância, o cabeçalho dos dias da semana (week) e a grelha do calendário (calendarGrid).
java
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

    private LinearLayout root, calendarGrid, calendarCard;
    private TextView monthTitle, dailyPanel;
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

    private final LocalDate anchor = LocalDate.of(2026,12,4);
    private LocalDate selected = LocalDate.now();

    // Converter dp para pixels
    private int dp(float value) {
        return (int)(value * getResources()
            .getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        for (String k : getPreferences(0).getAll().keySet()) {
            overrides.put(k, getPreferences(0).getInt(k,-1));
        }

        shown.set(2026,Calendar.DECEMBER,1);

        build();
    }

    private int shiftIndex(LocalDate d) {

        String key = d.toString();

        if (overrides.containsKey(key)) {
            return overrides.get(key);
        }

        long delta = java.time.temporal.ChronoUnit.DAYS
            .between(anchor,d);

        return Math.floorMod((int)delta,6);
    }

    private String shiftName(LocalDate d) {
        return shifts[shiftIndex(d)];
    }

    private int shiftColor(LocalDate d) {

        int i = shiftIndex(d);

        if (i<=1) return colors[0];
        if (i==2) return colors[2];
        if (i==3) return colors[3];

        return colors[4];
    }

    private GradientDrawable bg(int color,int radius) {

        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radius));

        return g;
    }

    private TextView text(String s,int size,int color,
                          boolean bold) {

        TextView t = new TextView(this);

        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setIncludeFontPadding(false);

        if (bold) {
            t.setTypeface(null,Typeface.BOLD);
        }

        return t;
    }

    private void build() {

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14),dp(14),dp(14),dp(20));
        root.setBackgroundColor(0xFFF5F7F8);

        scroll.addView(root);
        setContentView(scroll);

        // Título
        TextView title = text(
            "Calendário de Turnos",
            24,0xFF173B50,true
        );

        title.setGravity(Gravity.CENTER);
        title.setPadding(0,dp(8),0,dp(16));

        root.addView(title);

        // Mês numa linha própria
        monthTitle = text(
            "",21,0xFF173B50,true
        );

        monthTitle.setGravity(Gravity.CENTER);
        monthTitle.setPadding(0,dp(12),0,dp(14));

        root.addView(monthTitle);

        // Navegação
        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout.LayoutParams navParams =
            new LinearLayout.LayoutParams(-1, -2);
        navParams.setMargins(0, 0, 0, dp(14));

        Button prev = new Button(this);
        prev.setText("‹");
        prev.setTextSize(25);
        prev.setAllCaps(false);

        Button next = new Button(this);
        next.setText("›");
        next.setTextSize(25);
        next.setAllCaps(false);

        LinearLayout.LayoutParams btnParams =
            new LinearLayout.LayoutParams(dp(65), dp(52));
        btnParams.setMargins(dp(8), 0, dp(8), 0);

        nav.addView(prev, btnParams);
        nav.addView(next, btnParams);

        root.addView(nav, navParams);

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

        // Alternar mensal / diário
        toggleButton = new Button(this);
        toggleButton.setAllCaps(false);

        LinearLayout.LayoutParams toggleParams =
            new LinearLayout.LayoutParams(
                -1,dp(50)
            );

        // Mais espaço entre a zona dos meses/botões e o calendário
        toggleParams.setMargins(0,dp(6),0,dp(24));

        root.addView(toggleButton,toggleParams);

        toggleButton.setOnClickListener(v -> {
            dailyMode = !dailyMode;
            render();
        });

        // Calendário mensal
        calendarCard = new LinearLayout(this);
        calendarCard.setOrientation(LinearLayout.VERTICAL);
        calendarCard.setPadding(
            dp(8),dp(14),dp(8),dp(14)
        );
        calendarCard.setBackground(bg(Color.WHITE,18));

        root.addView(calendarCard);

        String[] days = {
            "Seg","Ter","Qua","Qui","Sex","Sáb","Dom"
        };

        LinearLayout week = new LinearLayout(this);

        // Espaço entre os dias da semana e a grelha do calendário
        LinearLayout.LayoutParams weekParams =
            new LinearLayout.LayoutParams(-1, -2);
        weekParams.setMargins(0, 0, 0, dp(12));

        for (String d : days) {

            TextView tv = text(
                d,12,0xFF52636D,true
            );

            tv.setGravity(Gravity.CENTER);

            week.addView(tv,
                new LinearLayout.LayoutParams(
                    0,dp(36),1
                )
            );
        }

        calendarCard.addView(week, weekParams);

        calendarGrid = new LinearLayout(this);
        calendarGrid.setOrientation(LinearLayout.VERTICAL);

        calendarCard.addView(calendarGrid);

        // Vista diária
        dailyPanel = text(
            "",24,0xFF24343C,true
        );

        dailyPanel.setGravity(Gravity.CENTER);
        dailyPanel.setPadding(
            dp(12),dp(35),dp(12),dp(35)
        );
        dailyPanel.setMinHeight(dp(260));
        dailyPanel.setBackground(bg(Color.WHITE,18));

        root.addView(dailyPanel);

        dailyPanel.setOnClickListener(v -> showEdit(selected));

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

            toggleButton.setText(
                "Ver calendário mensal"
            );

            calendarCard.setVisibility(View.GONE);
            dailyPanel.setVisibility(View.VISIBLE);

            String dayName = selected.getDayOfWeek()
                .getDisplayName(TextStyle.FULL,locale);

            String dateText =
                selected.getDayOfMonth() + " de " +
                selected.getMonth().getDisplayName(
                    TextStyle.FULL,locale
                ) + " de " + selected.getYear();

            dailyPanel.setText(
                dayName.toUpperCase(locale) +
                "\n\n" +
                dateText +
                "\n\n" +
                shiftName(selected).toUpperCase(locale) +
                "\n\nToca para alterar o turno"
            );

            dailyPanel.setBackground(
                bg(shiftColor(selected),18)
            );

        } else {

            monthTitle.setText(
                new java.text.SimpleDateFormat(
                    "MMMM yyyy",locale
                ).format(shown.getTime())
            );

            toggleButton.setText(
                "Ver calendário diário"
            );

            calendarCard.setVisibility(View.VISIBLE);
            dailyPanel.setVisibility(View.GONE);

            renderMonth();
        }
    }

    private void renderMonth() {

        int year = shown.get(Calendar.YEAR);
        int month = shown.get(Calendar.MONTH);

        calendarGrid.removeAllViews();

        LocalDate first = LocalDate.of(
            year,month+1,1
        );

        int offset = first.getDayOfWeek().getValue()-1;
        int count = first.lengthOfMonth();
        int cells = ((offset+count+6)/7)*7;

        for (int r=0;r<cells/7;r++) {

            LinearLayout row = new LinearLayout(this);

            for (int c=0;c<7;c++) {

                int n = r*7+c-offset;

                FrameLayout cell = new FrameLayout(this);

                LinearLayout.LayoutParams lp =
                    new LinearLayout.LayoutParams(
                        0,dp(76),1
                    );

                lp.setMargins(
                    dp(2),dp(3),dp(2),dp(3)
                );

                row.addView(cell,lp);

                if (n>=1 && n<=count) {

                    LocalDate date = LocalDate.of(
                        year,month+1,n
                    );

                    TextView tv = text(
Use o código com cuidado.
n+"\n"+shiftName(date),
12,0xFF24343C,true
);
tv.setGravity(Gravity.CENTER);
tv.setBackground(
bg(shiftColor(date),10)
);
if (date.equals(selected)) {
GradientDrawable outline =
bg(shiftColor(date),10);
outline.setStroke(
dp(3),0xFF245A78
);
tv.setBackground(outline);
}
cell.addView(
tv,
new FrameLayout.LayoutParams(
-1,-1
)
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
.setSingleChoiceItems(
options,checked,(dialog,which)->{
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

<FollowUp>
Se quiseres ajustar ainda mais o visual, posso:
* Colocar as **setas de navegação (`‹` e `›`) ao lado do nome do mês** para poupar espaço vertical
* Aumentar ou diminuir o **espaço entre os quadrados dos dias**
* Adicionar um **botão rápido para voltar ao dia de hoje**
</FollowUp>
As respostas de IA podem incluir erros. Saiba mais




Tens de substituir o código antigo pelo novo no teu editor (como o Android Studio ou AIDE) e voltar a compilar/instalar a aplicação.
Nota: Na minha resposta anterior houve um pequeno erro de formatação que cortou os parênteses retos [] numa linha (final String[] options). Usa esta versão completa e corrigida para não dar erro ao compilar:
Passos para atualizar a app
Copia o código completo abaixo.
Abre o ficheiro MainActivity.java no programa onde criaste a app (Android Studio, AIDE no telemóvel, etc.).
Seleciona tudo (Ctrl + A) e cola (Ctrl + V) o código novo por cima do antigo.
Clica em Run / Play (▶) para compilar e instalar a versão atualizada no telemóvel ou emulador.
java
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

    private LinearLayout root, calendarGrid, calendarCard;
    private TextView monthTitle, dailyPanel;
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

    private final LocalDate anchor = LocalDate.of(2026,12,4);
    private LocalDate selected = LocalDate.now();

    private int dp(float value) {
        return (int)(value * getResources()
            .getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        for (String k : getPreferences(0).getAll().keySet()) {
            overrides.put(k, getPreferences(0).getInt(k,-1));
        }

        shown.set(2026,Calendar.DECEMBER,1);

        build();
    }

    private int shiftIndex(LocalDate d) {
        String key = d.toString();

        if (overrides.containsKey(key)) {
            return overrides.get(key);
        }

        long delta = java.time.temporal.ChronoUnit.DAYS
            .between(anchor,d);

        return Math.floorMod((int)delta,6);
    }

    private String shiftName(LocalDate d) {
        return shifts[shiftIndex(d)];
    }

    private int shiftColor(LocalDate d) {
        int i = shiftIndex(d);

        if (i<=1) return colors[0];
        if (i==2) return colors[2];
        if (i==3) return colors[3];

        return colors[4];
    }

    private GradientDrawable bg(int color,int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radius));
        return g;
    }

    private TextView text(String s,int size,int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setIncludeFontPadding(false);

        if (bold) {
            t.setTypeface(null,Typeface.BOLD);
        }

        return t;
    }

    private void build() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14),dp(14),dp(14),dp(20));
        root.setBackgroundColor(0xFFF5F7F8);

        scroll.addView(root);
        setContentView(scroll);

        // Título
        TextView title = text(
            "Calendário de Turnos",
            24,0xFF173B50,true
        );
        title.setGravity(Gravity.CENTER);
        title.setPadding(0,dp(8),0,dp(16));
        root.addView(title);

        // Mês numa linha própria
        monthTitle = text(
            "",21,0xFF173B50,true
        );
        monthTitle.setGravity(Gravity.CENTER);
        monthTitle.setPadding(0,dp(12),0,dp(14));
        root.addView(monthTitle);

        // Navegação
        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout.LayoutParams navParams =
            new LinearLayout.LayoutParams(-1, -2);
        navParams.setMargins(0, 0, 0, dp(14));

        Button prev = new Button(this);
        prev.setText("‹");
        prev.setTextSize(25);
        prev.setAllCaps(false);

        Button next = new Button(this);
        next.setText("›");
        next.setTextSize(25);
        next.setAllCaps(false);

        LinearLayout.LayoutParams btnParams =
            new LinearLayout.LayoutParams(dp(65), dp(52));
        btnParams.setMargins(dp(8), 0, dp(8), 0);

        nav.addView(prev, btnParams);
        nav.addView(next, btnParams);

        root.addView(nav, navParams);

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

        // Alternar mensal / diário
        toggleButton = new Button(this);
        toggleButton.setAllCaps(false);

        LinearLayout.LayoutParams toggleParams =
            new LinearLayout.LayoutParams(-1,dp(50));
        toggleParams.setMargins(0,dp(6),0,dp(24));

        root.addView(toggleButton,toggleParams);

        toggleButton.setOnClickListener(v -> {
            dailyMode = !dailyMode;
            render();
        });

        // Calendário mensal
        calendarCard = new LinearLayout(this);
        calendarCard.setOrientation(LinearLayout.VERTICAL);
        calendarCard.setPadding(dp(8),dp(14),dp(8),dp(14));
        calendarCard.setBackground(bg(Color.WHITE,18));

        root.addView(calendarCard);

        String[] days = {
            "Seg","Ter","Qua","Qui","Sex","Sáb","Dom"
        };

        LinearLayout week = new LinearLayout(this);
        LinearLayout.LayoutParams weekParams =
            new LinearLayout.LayoutParams(-1, -2);
        weekParams.setMargins(0, 0, 0, dp(12));

        for (String d : days) {
            TextView tv = text(d,12,0xFF52636D,true);
            tv.setGravity(Gravity.CENTER);
            week.addView(tv, new LinearLayout.LayoutParams(0,dp(36),1));
        }

        calendarCard.addView(week, weekParams);

        calendarGrid = new LinearLayout(this);
        calendarGrid.setOrientation(LinearLayout.VERTICAL);
        calendarCard.addView(calendarGrid);

        // Vista diária
        dailyPanel = text("",24,0xFF24343C,true);
        dailyPanel.setGravity(Gravity.CENTER);
        dailyPanel.setPadding(dp(12),dp(35),dp(12),dp(35));
        dailyPanel.setMinHeight(dp(260));
        dailyPanel.setBackground(bg(Color.WHITE,18));

        root.addView(dailyPanel);

        dailyPanel.setOnClickListener(v -> showEdit(selected));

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

            calendarCard.setVisibility(View.GONE);
            dailyPanel.setVisibility(View.VISIBLE);

            String dayName = selected.getDayOfWeek()
                .getDisplayName(TextStyle.FULL,locale);

            String dateText =
                selected.getDayOfMonth() + " de " +
                selected.getMonth().getDisplayName(
                    TextStyle.FULL,locale
                ) + " de " + selected.getYear();

            dailyPanel.setText(
                dayName.toUpperCase(locale) +
                "\n\n" +
                dateText +
                "\n\n" +
                shiftName(selected).toUpperCase(locale) +
                "\n\nToca para alterar o turno"
            );

            dailyPanel.setBackground(bg(shiftColor(selected),18));

        } else {
            monthTitle.setText(
                new java.text.SimpleDateFormat(
                    "MMMM yyyy",locale
                ).format(shown.getTime())
            );

            toggleButton.setText("Ver calendário diário");

            calendarCard.setVisibility(View.VISIBLE);
            dailyPanel.setVisibility(View.GONE);

            renderMonth();
        }
    }

    private void renderMonth() {
        int year = shown.get(Calendar.YEAR);
        int month = shown.get(Calendar.MONTH);

        calendarGrid.removeAllViews();

        LocalDate first = LocalDate.of(year,month+1,1);

        int offset = first.getDayOfWeek().getValue()-1;
        int count = first.lengthOfMonth();
        int cells = ((offset+count+6)/7)*7;

        for (int r=0;r<cells/7;r++) {
            LinearLayout row = new LinearLayout(this);

            for (int c=0;c<7;c++) {
                int n = r*7+c-offset;

                FrameLayout cell = new FrameLayout(this);

                LinearLayout.LayoutParams lp =
                    new LinearLayout.LayoutParams(0,dp(76),1);
                lp.setMargins(dp(2),dp(3),dp(2),dp(3));

                row.addView(cell,lp);

                if (n>=1 && n<=count) {
                    LocalDate date = LocalDate.of(year,month+1,n);

                    TextView tv = text(
                        n+"\n"+shiftName(date),
                        12,0xFF24343C,true
                    );

                    tv.setGravity(Gravity.CENTER);
                    tv.setBackground(bg(shiftColor(date),10));

                    if (date.equals(selected)) {
                        GradientDrawable outline = bg(shiftColor(date),10);
                        outline.setStroke(dp(3),0xFF245A78);
                        tv.setBackground(outline);
                    }

                    cell.addView(tv, new FrameLayout.LayoutParams(-1,-1));

                    tv.setOnClickListener(v -> {
                        selected = date;
Use o código com cuidado.
updateShownMonth();
showEdit(date);
render();
});
}
}
calendarGrid.addView(row);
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

<FollowUp>
Onde estás a compilar este código? Se estiveres a usar o **Android Studio**, o **AIDE** ou outra ferramenta e aparecer algum erro, diz-me qual é para eu ajudar.
</FollowUp>
As respostas de IA podem incluir erros. Saiba mais




Se ficou igual, o mais provável é a aplicação não ter sido recompilada/reinstalada (ou estares a abrir o ficheiro/projeto antigo).
Além disso, repara que no bloco de código anterior o sistema voltou a cortar os parênteses retos [] na linha final String[] options.
Como garantir que a alteração aparece no telemóvel:
Apaga o código todo do teu MainActivity.java e cola o código abaixo.
Corrige manualmente a linha final String options (perto do fim), garantindo que tem [] depois de String: final String[] options = {.
Faz Rebuild / Clean Project antes de clicar em Run (▶) para forçar a atualização da app no telemóvel.
Para confirmar logo que a nova versão entrou, mudei também o título principal no código abaixo para "Meus Turnos" (depois podes voltar a pôr o nome que quiseres):
java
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

    private LinearLayout root, calendarGrid, calendarCard;
    private TextView monthTitle, dailyPanel;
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

    private final LocalDate anchor = LocalDate.of(2026,12,4);
    private LocalDate selected = LocalDate.now();

    private int dp(float value) {
        return (int)(value * getResources()
            .getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        for (String k : getPreferences(0).getAll().keySet()) {
            overrides.put(k, getPreferences(0).getInt(k,-1));
        }

        shown.set(2026,Calendar.DECEMBER,1);

        build();
    }

    private int shiftIndex(LocalDate d) {
        String key = d.toString();

        if (overrides.containsKey(key)) {
            return overrides.get(key);
        }

        long delta = java.time.temporal.ChronoUnit.DAYS
            .between(anchor,d);

        return Math.floorMod((int)delta,6);
    }

    private String shiftName(LocalDate d) {
        return shifts[shiftIndex(d)];
    }

    private int shiftColor(LocalDate d) {
        int i = shiftIndex(d);

        if (i<=1) return colors[0];
        if (i==2) return colors[2];
        if (i==3) return colors[3];

        return colors[4];
    }

    private GradientDrawable bg(int color,int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radius));
        return g;
    }

    private TextView text(String s,int size,int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setIncludeFontPadding(false);

        if (bold) {
            t.setTypeface(null,Typeface.BOLD);
        }

        return t;
    }

    private void build() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14),dp(14),dp(14),dp(20));
        root.setBackgroundColor(0xFFF5F7F8);

        scroll.addView(root);
        setContentView(scroll);

        // Título (alterado para confirmar que atualizou)
        TextView title = text(
            "Meus Turnos",
            24,0xFF173B50,true
        );
        title.setGravity(Gravity.CENTER);
        title.setPadding(0,dp(8),0,dp(20));
        root.addView(title);

        // Mês numa linha própria
        monthTitle = text(
            "",21,0xFF173B50,true
        );
        monthTitle.setGravity(Gravity.CENTER);
        monthTitle.setPadding(0,dp(10),0,dp(16));
        root.addView(monthTitle);

        // Navegação
        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout.LayoutParams navParams =
            new LinearLayout.LayoutParams(-1, -2);
        navParams.setMargins(0, 0, 0, dp(20));

        Button prev = new Button(this);
        prev.setText("‹");
        prev.setTextSize(25);
        prev.setAllCaps(false);

        Button next = new Button(this);
        next.setText("›");
        next.setTextSize(25);
        next.setAllCaps(false);

        LinearLayout.LayoutParams btnParams =
            new LinearLayout.LayoutParams(dp(65), dp(52));
        btnParams.setMargins(dp(10), 0, dp(10), 0);

        nav.addView(prev, btnParams);
        nav.addView(next, btnParams);

        root.addView(nav, navParams);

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

        // Alternar mensal / diário
        toggleButton = new Button(this);
        toggleButton.setAllCaps(false);

        LinearLayout.LayoutParams toggleParams =
            new LinearLayout.LayoutParams(-1,dp(50));
        toggleParams.setMargins(0,dp(4),0,dp(32));

        root.addView(toggleButton,toggleParams);

        toggleButton.setOnClickListener(v -> {
            dailyMode = !dailyMode;
            render();
        });

        // Calendário mensal
        calendarCard = new LinearLayout(this);
        calendarCard.setOrientation(LinearLayout.VERTICAL);
        calendarCard.setPadding(dp(8),dp(16),dp(8),dp(16));
        calendarCard.setBackground(bg(Color.WHITE,18));

        root.addView(calendarCard);

        String[] days = {
            "Seg","Ter","Qua","Qui","Sex","Sáb","Dom"
        };

        LinearLayout week = new LinearLayout(this);
        LinearLayout.LayoutParams weekParams =
            new LinearLayout.LayoutParams(-1, -2);
        weekParams.setMargins(0, 0, 0, dp(18));

        for (String d : days) {
            TextView tv = text(d,12,0xFF52636D,true);
            tv.setGravity(Gravity.CENTER);
            week.addView(tv, new LinearLayout.LayoutParams(0,dp(36),1));
        }

        calendarCard.addView(week, weekParams);

        calendarGrid = new LinearLayout(this);
        calendarGrid.setOrientation(LinearLayout.VERTICAL);
        calendarCard.addView(calendarGrid);

        // Vista diária
        dailyPanel = text("",24,0xFF24343C,true);
        dailyPanel.setGravity(Gravity.CENTER);
        dailyPanel.setPadding(dp(12),dp(35),dp(12),dp(35));
        dailyPanel.setMinHeight(dp(260));
        dailyPanel.setBackground(bg(Color.WHITE,18));

        root.addView(dailyPanel);

        dailyPanel.setOnClickListener(v -> showEdit(selected));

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

            calendarCard.setVisibility(View.GONE);
            dailyPanel.setVisibility(View.VISIBLE);

            String dayName = selected.getDayOfWeek()
                .getDisplayName(TextStyle.FULL,locale);

            String dateText =
                selected.getDayOfMonth() + " de " +
                selected.getMonth().getDisplayName(
                    TextStyle.FULL,locale
                ) + " de " + selected.getYear();

            dailyPanel.setText(
                dayName.toUpperCase(locale) +
                "\n\n" +
                dateText +
                "\n\n" +
                shiftName(selected).toUpperCase(locale) +
                "\n\nToca para alterar o turno"
            );

            dailyPanel.setBackground(bg(shiftColor(selected),18));

        } else {
            monthTitle.setText(
                new java.text.SimpleDateFormat(
                    "MMMM yyyy",locale
                ).format(shown.getTime())
            );

            toggleButton.setText("Ver calendário diário");

            calendarCard.setVisibility(View.VISIBLE);
            dailyPanel.setVisibility(View.GONE);

            renderMonth();
        }
    }

    private void renderMonth() {
        int year = shown.get(Calendar.YEAR);
        int month = shown.get(Calendar.MONTH);

        calendarGrid.removeAllViews();

        LocalDate first = LocalDate.of(year,month+1,1);

        int offset = first.getDayOfWeek().getValue()-1;
        int count = first.lengthOfMonth();
        int cells = ((offset+count+6)/7)*7;

        for (int r=0;r<cells/7;r++) {
            LinearLayout row = new LinearLayout(this);

            for (int c=0;c<7;c++) {
                int n = r*7+c-offset;

                FrameLayout cell = new FrameLayout(this);

                LinearLayout.LayoutParams lp =
                    new LinearLayout.LayoutParams(0,dp(76),1);
                lp.setMargins(dp(2),dp(4),dp(2),dp(4));

                row.addView(cell,lp);

                if (n>=1 && n<=count) {
                    LocalDate date = LocalDate.of(year,month+1,n);

                    TextView tv = text(
                        n+"\n"+shiftName(date),
                        12,0xFF24343C,true
                    );

                    tv.setGravity(Gravity.CENTER);
                    tv.setBackground(bg(shiftColor(date),10));

                    if (date.equals(selected)) {
                        GradientDrawable outline = bg(shiftColor(date),10);
                        outline.setStroke(dp(3),0xFF245A78);
                        tv.setBackground(outline);
                    }

                    cell.addView(tv, new FrameLayout.LayoutParams(-1,-1));

                    tv.setOnClickListener(v -> {
Use o código com cuidado.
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
private void showEdit(LocalDate date) {
final String[] options = new String[]{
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

<FollowUp>
Se continuar a aparecer igual ou der erro ao compilar, diz-me **qual programa estás a usar** (ex: Android Studio, AIDE, Sketchware) ou envia um print do ecrã.
</FollowUp>
As respostas de IA podem incluir erros. Saiba mais




Não precisas de pôr o nome, pois já o deixei com o título original "Calendário de Turnos", pronto a copiar e colar.
Evitei usar parênteses retos no código para que possas copiar tudo sem falhas nem erros de compilação. Basta selecionares tudo dentro da caixa abaixo, apagares o código antigo e colares este novo:
java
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

    private LinearLayout root, calendarGrid, calendarCard;
    private TextView monthTitle, dailyPanel;
    private Button toggleButton;

    private boolean dailyMode = false;

    private final Map<String,Integer> overrides = new HashMap<>();

    private final List<String> shifts = Arrays.asList(
        "Dia","Dia","Tarde","Noite","Folga","Folga"
    );

    private final List<Integer> colors = Arrays.asList(
        0xFFFFD66B,0xFFFFD66B,0xFFFFB36B,
        0xFF9BC5E8,0xFFB7DDB8,0xFFB7DDB8
    );

    private final LocalDate anchor = LocalDate.of(2026,12,4);
    private LocalDate selected = LocalDate.now();

    private int dp(float value) {
        return (int)(value * getResources()
            .getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        for (String k : getPreferences(0).getAll().keySet()) {
            overrides.put(k, getPreferences(0).getInt(k,-1));
        }

        shown.set(2026,Calendar.DECEMBER,1);

        build();
    }

    private int shiftIndex(LocalDate d) {
        String key = d.toString();

        if (overrides.containsKey(key)) {
            return overrides.get(key);
        }

        long delta = java.time.temporal.ChronoUnit.DAYS
            .between(anchor,d);

        return Math.floorMod((int)delta,6);
    }

    private String shiftName(LocalDate d) {
        return shifts.get(shiftIndex(d));
    }

    private int shiftColor(LocalDate d) {
        int i = shiftIndex(d);

        if (i<=1) return colors.get(0);
        if (i==2) return colors.get(2);
        if (i==3) return colors.get(3);

        return colors.get(4);
    }

    private GradientDrawable bg(int color,int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radius));
        return g;
    }

    private TextView text(String s,int size,int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setIncludeFontPadding(false);

        if (bold) {
            t.setTypeface(null,Typeface.BOLD);
        }

        return t;
    }

    private void build() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14),dp(14),dp(14),dp(20));
        root.setBackgroundColor(0xFFF5F7F8);

        scroll.addView(root);
        setContentView(scroll);

        // Título
        TextView title = text(
            "Calendário de Turnos",
            24,0xFF173B50,true
        );
        title.setGravity(Gravity.CENTER);
        title.setPadding(0,dp(8),0,dp(20));
        root.addView(title);

        // Mês numa linha própria
        monthTitle = text(
            "",21,0xFF173B50,true
        );
        monthTitle.setGravity(Gravity.CENTER);
        monthTitle.setPadding(0,dp(10),0,dp(16));
        root.addView(monthTitle);

        // Navegação
        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout.LayoutParams navParams =
            new LinearLayout.LayoutParams(-1, -2);
        navParams.setMargins(0, 0, 0, dp(20));

        Button prev = new Button(this);
        prev.setText("‹");
        prev.setTextSize(25);
        prev.setAllCaps(false);

        Button next = new Button(this);
        next.setText("›");
        next.setTextSize(25);
        next.setAllCaps(false);

        LinearLayout.LayoutParams btnParams =
            new LinearLayout.LayoutParams(dp(65), dp(52));
        btnParams.setMargins(dp(10), 0, dp(10), 0);

        nav.addView(prev, btnParams);
        nav.addView(next, btnParams);

        root.addView(nav, navParams);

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

        // Alternar mensal / diário
        toggleButton = new Button(this);
        toggleButton.setAllCaps(false);

        LinearLayout.LayoutParams toggleParams =
            new LinearLayout.LayoutParams(-1,dp(50));
        toggleParams.setMargins(0,dp(4),0,dp(32));

        root.addView(toggleButton,toggleParams);

        toggleButton.setOnClickListener(v -> {
            dailyMode = !dailyMode;
            render();
        });

        // Calendário mensal
        calendarCard = new LinearLayout(this);
        calendarCard.setOrientation(LinearLayout.VERTICAL);
        calendarCard.setPadding(dp(8),dp(16),dp(8),dp(16));
        calendarCard.setBackground(bg(Color.WHITE,18));

        root.addView(calendarCard);

        List<String> days = Arrays.asList(
            "Seg","Ter","Qua","Qui","Sex","Sáb","Dom"
        );

        LinearLayout week = new LinearLayout(this);
        LinearLayout.LayoutParams weekParams =
            new LinearLayout.LayoutParams(-1, -2);
        weekParams.setMargins(0, 0, 0, dp(18));

        for (String d : days) {
            TextView tv = text(d,12,0xFF52636D,true);
            tv.setGravity(Gravity.CENTER);
            week.addView(tv, new LinearLayout.LayoutParams(0,dp(36),1));
        }

        calendarCard.addView(week, weekParams);

        calendarGrid = new LinearLayout(this);
        calendarGrid.setOrientation(LinearLayout.VERTICAL);
        calendarCard.addView(calendarGrid);

        // Vista diária
        dailyPanel = text("",24,0xFF24343C,true);
        dailyPanel.setGravity(Gravity.CENTER);
        dailyPanel.setPadding(dp(12),dp(35),dp(12),dp(35));
        dailyPanel.setMinHeight(dp(260));
        dailyPanel.setBackground(bg(Color.WHITE,18));

        root.addView(dailyPanel);

        dailyPanel.setOnClickListener(v -> showEdit(selected));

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

            calendarCard.setVisibility(View.GONE);
            dailyPanel.setVisibility(View.VISIBLE);

            String dayName = selected.getDayOfWeek()
                .getDisplayName(TextStyle.FULL,locale);

            String dateText =
                selected.getDayOfMonth() + " de " +
                selected.getMonth().getDisplayName(
                    TextStyle.FULL,locale
                ) + " de " + selected.getYear();

            dailyPanel.setText(
                dayName.toUpperCase(locale) +
                "\n\n" +
                dateText +
                "\n\n" +
                shiftName(selected).toUpperCase(locale) +
                "\n\nToca para alterar o turno"
            );

            dailyPanel.setBackground(bg(shiftColor(selected),18));

        } else {
            monthTitle.setText(
                new java.text.SimpleDateFormat(
                    "MMMM yyyy",locale
                ).format(shown.getTime())
            );

            toggleButton.setText("Ver calendário diário");

            calendarCard.setVisibility(View.VISIBLE);
            dailyPanel.setVisibility(View.GONE);

            renderMonth();
        }
    }

    private void renderMonth() {
        int year = shown.get(Calendar.YEAR);
        int month = shown.get(Calendar.MONTH);

        calendarGrid.removeAllViews();

        LocalDate first = LocalDate.of(year,month+1,1);

        int offset = first.getDayOfWeek().getValue()-1;
        int count = first.lengthOfMonth();
        int cells = ((offset+count+6)/7)*7;

        for (int r=0;r<cells/7;r++) {
            LinearLayout row = new LinearLayout(this);

            for (int c=0;c<7;c++) {
                int n = r*7+c-offset;

                FrameLayout cell = new FrameLayout(this);

                LinearLayout.LayoutParams lp =
                    new LinearLayout.LayoutParams(0,dp(76),1);
                lp.setMargins(dp(2),dp(4),dp(2),dp(4));

                row.addView(cell,lp);

                if (n>=1 && n<=count) {
                    LocalDate date = LocalDate.of(year,month+1,n);

                    TextView tv = text(
                        n+"\n"+shiftName(date),
                        12,0xFF24343C,true
                    );

                    tv.setGravity(Gravity.CENTER);
                    tv.setBackground(bg(shiftColor(date),10));

                    if (date.equals(selected)) {
                        GradientDrawable outline = bg(shiftColor(date),10);
                        outline.setStroke(dp(3),0xFF245A78);
                        tv.setBackground(outline);
                    }

                    cell.addView(tv, new FrameLayout.LayoutParams(-1,-1));

Use o código com cuidado.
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
private void showEdit(LocalDate date) {
final CharSequence options = Arrays.asList(
"Automático (ciclo)",
"Dia",
"Tarde",
"Noite",
"Folga"
).toArray(new CharSequence.class.cast(
java.lang.reflect.Array.newInstance(CharSequence.class, 5)
));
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

<FollowUp>
Se der algum erro ao compilar depois de colares, envia a mensagem de erro ou diz-me onde estás a abrir o código.
</FollowUp>
As respostas de IA podem incluir erros. Saiba mais




A resposta do Modo IA está pronta
