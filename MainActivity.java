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
    private LinearLayout root, calendarGrid, legend;
    private TextView monthTitle, selectedInfo;
    private final Map<String,Integer> overrides = new HashMap<>();
    private final String[] shifts = {"Dia","Dia","Tarde","Noite","Folga","Folga"};
    private final int[] colors = {0xFFFFD66B,0xFFFFD66B,0xFFFFB36B,0xFF9BC5E8,0xFFB7DDB8,0xFFB7DDB8};
    private final String[] labels = {"Dia","Tarde","Noite","Folga"};
    private final int[] labelColors = {0xFFFFD66B,0xFFFFB36B,0xFF9BC5E8,0xFFB7DDB8};
    private final LocalDate anchor = LocalDate.of(2026,12,4); // primeira Folga após a noite
    private LocalDate selected = LocalDate.now();

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        for (String k : getPreferences(0).getAll().keySet()) overrides.put(k, getPreferences(0).getInt(k, -1));
        shown.set(2026, Calendar.DECEMBER, 1);
        build();
    }
    private int shiftIndex(LocalDate d) {
        String key = d.toString();
        if (overrides.containsKey(key)) return overrides.get(key);
        long delta = java.time.temporal.ChronoUnit.DAYS.between(anchor,d);
        return Math.floorMod((int)delta,6);
    }
    private String shiftName(LocalDate d) { return shifts[shiftIndex(d)]; }
    private int shiftColor(LocalDate d) {
        int i=shiftIndex(d);
        if (i==0 || i==1) return colors[0];
        if (i==2) return colors[2];
        if (i==3) return colors[3];
        return colors[4];
    }
    private GradientDrawable bg(int color, int radius) {
        GradientDrawable g=new GradientDrawable(); g.setColor(color); g.setCornerRadius(radius); return g;
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(null,Typeface.BOLD); return t;
    }
    private void build() {
        ScrollView scroll=new ScrollView(this);
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18,18,18,22); root.setBackgroundColor(0xFFF5F7F8);
        scroll.addView(root); setContentView(scroll);

        TextView title=text("Calendário de Turnos",24,0xFF173B50,true);
        title.setGravity(Gravity.CENTER); root.addView(title);
        TextView subtitle=text("Ciclo: Dia · Dia · Tarde · Noite · Folga · Folga",13,0xFF52636D,false);
        subtitle.setGravity(Gravity.CENTER); subtitle.setPadding(0,6,0,18); root.addView(subtitle);

        LinearLayout nav=new LinearLayout(this); nav.setGravity(Gravity.CENTER); nav.setPadding(0,8,0,12);
        Button prev=new Button(this); prev.setText("‹");
        Button next=new Button(this); next.setText("›");
        monthTitle=text("",19,0xFF173B50,true); monthTitle.setGravity(Gravity.CENTER);
        nav.addView(prev,new LinearLayout.LayoutParams(58,52));
        nav.addView(monthTitle,new LinearLayout.LayoutParams(0,52,1));
        nav.addView(next,new LinearLayout.LayoutParams(58,52));
        root.addView(nav);
        prev.setOnClickListener(v->{shown.add(Calendar.MONTH,-1); render();});
        next.setOnClickListener(v->{shown.add(Calendar.MONTH,1); render();});

        LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(8,10,8,10); card.setBackground(bg(Color.WHITE,22));
        root.addView(card);
        String[] days={"Seg","Ter","Qua","Qui","Sex","Sáb","Dom"};
        LinearLayout week=new LinearLayout(this);
        for(String d:days){TextView tv=text(d,12,0xFF667780,true);tv.setGravity(Gravity.CENTER);week.addView(tv,new LinearLayout.LayoutParams(0,38,1));}
        card.addView(week);
        calendarGrid=new LinearLayout(this); calendarGrid.setOrientation(LinearLayout.VERTICAL); card.addView(calendarGrid);

        selectedInfo=text("",16,0xFF173B50,true); selectedInfo.setPadding(4,18,4,12); root.addView(selectedInfo);
        TextView hint=text("Toca num dia para alterar manualmente o turno. A alteração fica guardada neste telemóvel.",12,0xFF52636D,false);
        hint.setPadding(4,0,4,16); root.addView(hint);
        TextView legendTitle=text("Legenda",15,0xFF173B50,true); root.addView(legendTitle);
        legend=new LinearLayout(this); legend.setOrientation(LinearLayout.VERTICAL); legend.setPadding(0,6,0,0); root.addView(legend);
        render();
    }
    private void render() {
        int year=shown.get(Calendar.YEAR), month=shown.get(Calendar.MONTH);
        monthTitle.setText(new java.text.SimpleDateFormat("MMMM yyyy",new Locale("pt","PT")).format(shown.getTime()));
        calendarGrid.removeAllViews();
        LocalDate first=LocalDate.of(year,month+1,1);
        int offset=first.getDayOfWeek().getValue()-1;
        int count=first.lengthOfMonth();
        int cells=((offset+count+6)/7)*7;
        for(int r=0;r<cells/7;r++){
            LinearLayout row=new LinearLayout(this);
            for(int c=0;c<7;c++){
                int n=r*7+c-offset;
                FrameLayout cell=new FrameLayout(this);
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,62,1);
                lp.setMargins(2,2,2,2); row.addView(cell,lp);
                if(n>=1 && n<=count){
                    LocalDate date=LocalDate.of(year,month+1,n);
                    TextView tv=text(String.valueOf(n)+"\n"+shiftName(date),11,0xFF24343C,true);
                    tv.setGravity(Gravity.CENTER); tv.setBackground(bg(shiftColor(date),12));
                    if(date.equals(selected)){ GradientDrawable outline=bg(shiftColor(date),12); outline.setStroke(4,0xFF245A78); tv.setBackground(outline); }
                    cell.addView(tv,new FrameLayout.LayoutParams(-1,-1));
                    tv.setOnClickListener(v->{selected=date; showEdit(date); render();});
                }
            }
            calendarGrid.addView(row);
        }
        selectedInfo.setText("Dia selecionado: "+selected.toString()+" — "+shiftName(selected));
        legend.removeAllViews();
        String[] names={"Dia","Tarde","Noite","Folga"};
        for(int i=0;i<names.length;i++){
            TextView t=text("   "+names[i],13,0xFF24343C,true);
            t.setPadding(8,6,8,6); t.setBackground(bg(labelColors[i],14));
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2); p.setMargins(0,3,0,3); legend.addView(t,p);
        }
    }
    private void showEdit(LocalDate date) {
        final String[] options={"Automático (ciclo)","Dia","Tarde","Noite","Folga"};
        int current=overrides.containsKey(date.toString()) ? overrides.get(date.toString()) : -1;
        int checked=current<0?0:(current<=1?1:current==2?2:current==3?3:4);
        new AlertDialog.Builder(this).setTitle("Alterar "+date.toString())
          .setSingleChoiceItems(options,checked,(dialog,which)->{
              if(which==0){overrides.remove(date.toString());getPreferences(0).edit().remove(date.toString()).apply();}
              else {
                  int idx=which==1?0:which==2?2:which==3?3:4;
                  overrides.put(date.toString(),idx);
                  getPreferences(0).edit().putInt(date.toString(),idx).apply();
              }
              dialog.dismiss(); render();
          }).setNegativeButton("Cancelar",null).show();
    }
}
